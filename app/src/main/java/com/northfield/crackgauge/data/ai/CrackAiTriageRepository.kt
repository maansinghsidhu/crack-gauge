package com.northfield.crackgauge.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.crackgauge.domain.AiPhotoTriageResult
import com.northfield.crackgauge.domain.CrackMeasurementInput
import com.northfield.crackgauge.domain.StructuralTriageEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.math.max

class CrackAiTriageRepository(
    private val context: Context,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Serializable
    private data class GeminiJsonPayload(
        val observedGeometry: String = "",
        val stainInterpretation: String = "",
        val riskFactors: List<String> = emptyList(),
        val buyerQuestions: List<String> = emptyList(),
        val recommendedNextStep: String = "",
    )

    suspend fun analyzeCrack(
        input: CrackMeasurementInput,
        roomName: String,
        photoPath: String?,
    ): AiPhotoTriageResult = withContext(Dispatchers.IO) {
        val firebaseReady = FirebaseApp.getApps(context).isNotEmpty()
        if (!firebaseReady) {
            return@withContext offlineFallback(
                input = input,
                roomName = roomName,
                reason = "Offline Structural Heuristic (Firebase config unavailable in this build)",
            )
        }

        val bitmap = photoPath?.let { loadScaledBitmap(it) }
        val prompt = buildStructuredPrompt(input, roomName, hasPhoto = bitmap != null)

        val liveResult = runCatching {
            val model = Firebase.ai.generativeModel(
                modelName = MODEL_NAME,
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                },
            )
            val response = if (bitmap != null) {
                model.generateContent(
                    content {
                        image(bitmap)
                        text(prompt)
                    },
                )
            } else {
                model.generateContent(prompt)
            }
            val rawText = response.text?.trim().orEmpty()
            parseGeminiPayload(rawText)
        }.also {
            bitmap?.recycle()
        }

        liveResult.getOrElse { err ->
            offlineFallback(
                input = input,
                roomName = roomName,
                reason = "Offline Heuristic Fallback (${err.javaClass.simpleName})",
            )
        }
    }

    private fun parseGeminiPayload(rawText: String): AiPhotoTriageResult {
        val cleanJson = rawText
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val parsed = json.decodeFromString<GeminiJsonPayload>(cleanJson)
        require(parsed.observedGeometry.isNotBlank() || parsed.recommendedNextStep.isNotBlank()) {
            "Empty AI response"
        }
        return AiPhotoTriageResult(
            observedGeometry = parsed.observedGeometry.ifBlank { "Geometry evaluated from field metrics." },
            stainInterpretation = parsed.stainInterpretation.ifBlank { "No decisive moisture signature." },
            riskFactors = parsed.riskFactors.ifEmpty { listOf("Monitor width stability over 60 days.") },
            buyerQuestions = parsed.buyerQuestions.ifEmpty {
                listOf("Have any foundation or drainage repairs been permitted on this elevation?")
            },
            recommendedNextStep = parsed.recommendedNextStep.ifBlank {
                "Log follow-up crack width and verify exterior grading."
            },
            isLiveGemini = true,
            sourceLabel = "Gemini 2.5 Flash Visual Triage",
        )
    }

    private fun offlineFallback(
        input: CrackMeasurementInput,
        roomName: String,
        reason: String,
    ): AiPhotoTriageResult {
        val assessment = StructuralTriageEngine.assess(input)
        return AiPhotoTriageResult(
            observedGeometry = "$roomName: ${input.widthMm} mm ${input.orientation.label} at " +
                "${input.shearAngleDeg}° on ${input.substrate.label}.",
            stainInterpretation = "${input.stainSignature.label} — ${input.stainSignature.moistureHint}",
            riskFactors = listOf(
                assessment.headline,
                "Calibrated risk index: ${assessment.riskScore}/100 (${assessment.widthBand.rangeLabel}).",
                if (input.activeMoistureBeading) {
                    "Active liquid beading elevates hydrostatic or plumbing intrusion risk."
                } else {
                    "No active liquid beading reported during walkthrough."
                },
            ),
            buyerQuestions = listOf(
                assessment.buyerNegotiationQuestion,
                "Can the seller provide prior home inspection reports or waterproofing warranties?",
            ),
            recommendedNextStep = assessment.recommendedAction,
            isLiveGemini = false,
            sourceLabel = reason,
        )
    }

    private fun buildStructuredPrompt(
        input: CrackMeasurementInput,
        roomName: String,
        hasPhoto: Boolean,
    ): String {
        val photoClause = if (hasPhoto) {
            "Analyze the attached crack/wall photo together with these calibrated field measurements."
        } else {
            "No photo was attached; evaluate these calibrated field measurements and stain notes."
        }
        return """
            You are a building envelope & structural inspection triage assistant.
            $photoClause
            Room: $roomName
            Measured Width: ${input.widthMm} mm
            Shear Angle: ${input.shearAngleDeg} degrees
            Orientation: ${input.orientation.label}
            Substrate: ${input.substrate.label}
            Stain Signature: ${input.stainSignature.label}
            Differential Plane Offset: ${input.differentialOffsetMm} mm
            Active Moisture Beading: ${input.activeMoistureBeading}

            Return strict JSON with keys:
            - observedGeometry (string)
            - stainInterpretation (string: crystalline efflorescence vs plumbing tide-line vs thermal ghosting)
            - riskFactors (array of 2-3 short strings)
            - buyerQuestions (array of 2 concise home-buyer negotiation questions)
            - recommendedNextStep (string, ASHI/ACI-aligned informational guidance, not a PE seal)
        """.trimIndent()
    }

    private fun loadScaledBitmap(path: String): Bitmap? {
        val file = File(path)
        if (!file.exists()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        val maxDim = max(bounds.outWidth, bounds.outHeight)
        val sample = if (maxDim > 1024) maxDim / 1024 else 1
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = max(1, sample) }
        return BitmapFactory.decodeFile(path, decodeOpts)
    }

    companion object {
        const val MODEL_NAME = "gemini-2.5-flash"
    }
}
