package com.northfield.crackgauge.data.cloud

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.crackgauge.BuildConfig
import com.northfield.crackgauge.data.preferences.AppPreferences
import com.northfield.crackgauge.domain.AiPhotoTriageResult
import com.northfield.crackgauge.domain.DefectRecord
import com.northfield.crackgauge.domain.PropertyRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudUserSession(
    val uid: String,
    val displayName: String,
    val email: String,
)

class CloudSyncRepository(
    private val context: Context,
) {
    private val mutableSession = MutableStateFlow<CloudUserSession?>(null)
    val session: StateFlow<CloudUserSession?> = mutableSession.asStateFlow()

    fun refreshSession() {
        val auth = getTenantAuth()
        val user = auth?.currentUser
        mutableSession.value = user?.let {
            CloudUserSession(
                uid = it.uid,
                displayName = it.displayName ?: "Inspector",
                email = it.email.orEmpty(),
            )
        }
    }

    fun isFirebaseConfigured(): Boolean = FirebaseApp.getApps(context).isNotEmpty()

    suspend fun signInWithGoogle(activityContext: Context): Result<CloudUserSession> =
        withContext(Dispatchers.IO) {
            runCatching {
                val auth = getTenantAuth()
                    ?: error("Firebase is not configured in this build.")
                val webClientId = resolveWebClientId()
                    ?: error("Google OAuth Web Client ID is not configured in google-services.json yet.")

                val credentialManager = CredentialManager.create(activityContext)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val response = credentialManager.getCredential(
                    request = request,
                    context = activityContext,
                )
                val credential = response.credential
                require(
                    credential is CustomCredential &&
                        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
                ) {
                    "Unsupported credential type returned."
                }
                val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleToken.idToken, null)
                val authResult = auth.signInWithCredential(firebaseCred).await()
                val user = authResult.user ?: error("Sign-in succeeded without user profile.")
                CloudUserSession(
                    uid = user.uid,
                    displayName = user.displayName ?: "Inspector",
                    email = user.email.orEmpty(),
                ).also { mutableSession.value = it }
            }
        }

    fun signOut() {
        getTenantAuth()?.signOut()
        mutableSession.value = null
    }

    suspend fun syncToCloud(
        properties: List<PropertyRecord>,
        defects: List<DefectRecord>,
        preferences: AppPreferences,
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val auth = getTenantAuth() ?: error("Firebase not initialized.")
            val uid = auth.currentUser?.uid ?: error("Sign in with Google first to sync.")
            val db = getNamedFirestore() ?: error("Firestore unavailable.")

            val batch = db.batch()
            val userRoot = db.collection("users").document(uid)

            properties.take(100).forEach { prop ->
                val ref = userRoot
                    .collection("records")
                    .document("properties")
                    .collection("items")
                    .document(prop.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to prop.id,
                        "name" to prop.name,
                        "addressNote" to prop.addressNote,
                        "createdAtEpochMs" to prop.createdAtEpochMs,
                        "updatedAtEpochMs" to prop.updatedAtEpochMs,
                    ),
                    SetOptions.merge(),
                )
            }

            defects.take(300).forEach { defect ->
                val ref = userRoot
                    .collection("records")
                    .document("defects")
                    .collection("items")
                    .document(defect.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to defect.id,
                        "propertyId" to defect.propertyId,
                        "roomName" to defect.roomName,
                        "widthMm" to defect.widthMm,
                        "shearAngleDeg" to defect.shearAngleDeg,
                        "orientation" to defect.orientation.name,
                        "substrate" to defect.substrate.name,
                        "stainSignature" to defect.stainSignature.name,
                        "differentialOffsetMm" to defect.differentialOffsetMm,
                        "activeMoistureBeading" to defect.activeMoistureBeading,
                        "tier" to defect.tier.name,
                        "riskScore" to defect.riskScore,
                        "notes" to defect.notes,
                        "aiSummary" to defect.aiSummary,
                        "updatedAtEpochMs" to defect.updatedAtEpochMs,
                    ),
                    SetOptions.merge(),
                )
            }

            val prefsRef = userRoot.collection("preferences").document("app")
            batch.set(
                prefsRef,
                mapOf(
                    "preferMetricUnits" to preferences.preferMetricUnits,
                    "useDynamicColor" to preferences.useDynamicColor,
                    "activePropertyId" to preferences.activePropertyId,
                ),
                SetOptions.merge(),
            )

            batch.commit().await()
            properties.size + defects.size
        }
    }

    suspend fun recordAiHistory(
        defectId: String,
        result: AiPhotoTriageResult,
    ) = withContext(Dispatchers.IO) {
        val auth = getTenantAuth() ?: return@withContext
        val uid = auth.currentUser?.uid ?: return@withContext
        val db = getNamedFirestore() ?: return@withContext
        runCatching {
            db.collection("users")
                .document(uid)
                .collection("ai_history")
                .document(defectId)
                .set(
                    mapOf(
                        "defectId" to defectId,
                        "observedGeometry" to result.observedGeometry,
                        "stainInterpretation" to result.stainInterpretation,
                        "recommendedNextStep" to result.recommendedNextStep,
                        "isLiveGemini" to result.isLiveGemini,
                        "recordedAtEpochMs" to System.currentTimeMillis(),
                    ),
                    SetOptions.merge(),
                )
                .await()
        }
    }

    private fun getTenantAuth(): FirebaseAuth? {
        if (!isFirebaseConfigured()) return null
        return FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }

    private fun getNamedFirestore(): FirebaseFirestore? {
        if (!isFirebaseConfigured()) return null
        return FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            BuildConfig.FIRESTORE_DATABASE_ID,
        )
    }

    private fun resolveWebClientId(): String? {
        val id = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (id == 0) return null
        return context.getString(id).takeIf { it.isNotBlank() }
    }
}
