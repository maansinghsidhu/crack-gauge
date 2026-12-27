package com.northfield.crackgauge.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.crackgauge.BuildConfig
import com.northfield.crackgauge.R
import com.northfield.crackgauge.data.billing.BillingPlanUi
import com.northfield.crackgauge.ui.CrackGaugeUiState

@Composable
fun ProAndSyncScreen(
    uiState: CrackGaugeUiState,
    onLaunchPurchase: (Activity, String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleDebugProPreview: (Boolean) -> Unit,
    onGoogleSignIn: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleMetricUnits: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        EntitlementStatusCard(uiState = uiState)

        BillingPlansCard(
            plans = uiState.entitlement.plans,
            isPro = uiState.entitlement.isPro,
            isRestoring = uiState.entitlement.isRestoring,
            isDebugPreview = uiState.entitlement.isDebugPreview,
            onSelectPlan = { sku ->
                if (activity != null) {
                    onLaunchPurchase(activity, sku)
                }
            },
            onRestorePurchases = onRestorePurchases,
            onToggleDebugProPreview = onToggleDebugProPreview,
        )

        CloudSyncCard(
            uiState = uiState,
            onGoogleSignIn = onGoogleSignIn,
            onSyncNow = onSyncNow,
            onSignOut = onSignOut,
        )

        PreferencesAndLegalCard(
            useDynamicColor = uiState.preferences.useDynamicColor,
            preferMetric = uiState.preferences.preferMetricUnits,
            onToggleDynamicColor = onToggleDynamicColor,
            onToggleMetricUnits = onToggleMetricUnits,
            onOpenPrivacyPolicy = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL))
                runCatching { context.startActivity(intent) }
            },
        )
    }
}

@Composable
private fun EntitlementStatusCard(uiState: CrackGaugeUiState) {
    val scheme = MaterialTheme.colorScheme
    val isPro = uiState.entitlement.isPro
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isPro) scheme.secondaryContainer else scheme.surfaceContainer,
        ),
        border = BorderStroke(1.dp, if (isPro) scheme.secondary else scheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.pro_membership_title), style = MaterialTheme.typography.titleLarge)
                Surface(
                    color = if (isPro) scheme.secondary else scheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = stringResource(if (isPro) R.string.pro_status_active else R.string.pro_status_free),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isPro) scheme.onSecondary else scheme.onSurface,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("pro_status_badge"),
                    )
                }
            }
            Text(uiState.entitlement.statusMessage, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stringResource(R.string.pro_membership_summary),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun BillingPlansCard(
    plans: List<BillingPlanUi>,
    isPro: Boolean,
    isRestoring: Boolean,
    isDebugPreview: Boolean,
    onSelectPlan: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleDebugProPreview: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.pro_plans_title), style = MaterialTheme.typography.titleMedium)
            plans.forEach { plan ->
                PlanRow(
                    plan = plan,
                    enabled = !isPro || isDebugPreview,
                    onSelect = { onSelectPlan(plan.productId) },
                )
            }

            OutlinedButton(
                onClick = onRestorePurchases,
                enabled = !isRestoring,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("pro_restore_button"),
            ) {
                Icon(Icons.Default.Restore, contentDescription = null)
                val restoreRes = if (isRestoring) R.string.pro_checking_play_store else R.string.pro_restore_purchases
                Text(" " + stringResource(restoreRes))
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.pro_preview_title), style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = stringResource(R.string.pro_preview_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Switch(
                    checked = isDebugPreview,
                    onCheckedChange = onToggleDebugProPreview,
                    modifier = Modifier.testTag("pro_preview_switch"),
                )
            }
        }
    }
}

@Composable
private fun PlanRow(
    plan: BillingPlanUi,
    enabled: Boolean,
    onSelect: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (plan.isBestValue) scheme.primaryContainer else scheme.surface,
        ),
        border = BorderStroke(
            width = if (plan.isBestValue) 1.5.dp else 1.dp,
            color = if (plan.isBestValue) scheme.primary else scheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(plan.title, style = MaterialTheme.typography.titleMedium)
                    if (plan.isBestValue) {
                        Text(
                            text = stringResource(R.string.pro_best_value_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onPrimaryContainer,
                        )
                    }
                }
                Text(plan.subtitle, style = MaterialTheme.typography.bodyMedium)
            }
            Button(
                onClick = onSelect,
                enabled = enabled,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("pro_plan_${plan.productId}"),
            ) {
                Text(plan.formattedPrice)
            }
        }
    }
}

@Composable
private fun CloudSyncCard(
    uiState: CrackGaugeUiState,
    onGoogleSignIn: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.sync_section_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(
                    R.string.sync_tenant_db_meta,
                    BuildConfig.FIREBASE_TENANT_ID,
                    BuildConfig.FIRESTORE_DATABASE_ID,
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
            )

            val session = uiState.cloudSession
            if (session == null) {
                Text(
                    text = stringResource(R.string.sync_offline_notice),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedButton(
                    onClick = onGoogleSignIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sync_google_signin_button"),
                ) {
                    Text(stringResource(R.string.sync_sign_in_google))
                }
            } else {
                SignedInSyncPanel(
                    displayName = session.displayName,
                    email = session.email,
                    lastSyncMessage = uiState.preferences.lastSyncMessage,
                    isSyncRunning = uiState.isSyncRunning,
                    onSyncNow = onSyncNow,
                    onSignOut = onSignOut,
                )
            }
        }
    }
}

@Composable
private fun SignedInSyncPanel(
    displayName: String,
    email: String,
    lastSyncMessage: String,
    isSyncRunning: Boolean,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            Icons.Default.Verified,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
        )
        Text(text = "$displayName ($email)", style = MaterialTheme.typography.bodyMedium)
    }
    Text(text = lastSyncMessage, style = MaterialTheme.typography.labelSmall)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onSyncNow,
            enabled = !isSyncRunning,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("sync_now_button"),
        ) {
            if (isSyncRunning) {
                CircularProgressIndicator(strokeWidth = 2.dp)
            } else {
                Icon(Icons.Default.CloudSync, contentDescription = null)
                Text(" " + stringResource(R.string.sync_now))
            }
        }
        OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("sync_signout_button"),
        ) {
            Text(stringResource(R.string.sync_sign_out))
        }
    }
}

@Composable
private fun PreferencesAndLegalCard(
    useDynamicColor: Boolean,
    preferMetric: Boolean,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleMetricUnits: (Boolean) -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.prefs_section_title), style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.prefs_metric_units),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = preferMetric,
                    onCheckedChange = onToggleMetricUnits,
                    modifier = Modifier.testTag("pref_metric_units_switch"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.prefs_dynamic_color),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = useDynamicColor,
                    onCheckedChange = onToggleDynamicColor,
                    modifier = Modifier.testTag("pref_dynamic_color_switch"),
                )
            }

            TextButton(
                onClick = onOpenPrivacyPolicy,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(Icons.Default.Policy, contentDescription = null)
                Text(" " + stringResource(R.string.prefs_privacy_policy))
            }
        }
    }
}
