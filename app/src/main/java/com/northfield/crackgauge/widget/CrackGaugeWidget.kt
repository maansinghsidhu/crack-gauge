package com.northfield.crackgauge.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.crackgauge.MainActivity
import com.northfield.crackgauge.R
import com.northfield.crackgauge.data.local.CrackGaugeDatabase
import com.northfield.crackgauge.data.local.toDomain
import com.northfield.crackgauge.domain.TriageTier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CrackGaugeWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            runCatching {
                val dao = CrackGaugeDatabase.getInstance(context).crackGaugeDao()
                val props = dao.getAllProperties()
                val activeProp = props.firstOrNull()
                val defects = if (activeProp != null) {
                    dao.getAllDefects()
                        .filter { it.propertyId == activeProp.id }
                        .map { it.toDomain() }
                } else {
                    emptyList()
                }
                val topTier = defects.maxByOrNull { it.riskScore }?.tier
                WidgetSnapshot(
                    propertyName = activeProp?.name ?: context.getString(R.string.widget_empty_property),
                    defectCount = defects.size,
                    peakTierLabel = topTier?.shortCode ?: "CLEAR",
                )
            }.getOrDefault(
                WidgetSnapshot(
                    propertyName = context.getString(R.string.widget_empty_property),
                    defectCount = 0,
                    peakTierLabel = "READY",
                ),
            )
        }

        provideContent {
            GlanceTheme {
                WidgetContent(context = context, snapshot = snapshot)
            }
        }
    }
}

private data class WidgetSnapshot(
    val propertyName: String,
    val defectCount: Int,
    val peakTierLabel: String,
)

@Composable
private fun WidgetContent(
    context: Context,
    snapshot: WidgetSnapshot,
) {
    val launchIntent = Intent(context, MainActivity::class.java).apply {
        action = MainActivity.ACTION_NEW_ROOM_DEFECT
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.surface)
            .padding(12.dp)
            .clickable(actionStartActivity(launchIntent)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.widget_brand_header),
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = snapshot.peakTierLabel,
                style = TextStyle(
                    color = GlanceTheme.colors.secondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = snapshot.propertyName,
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = "${snapshot.defectCount} logged defects · Tap to log room",
            style = TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 12.sp,
            ),
            maxLines = 1,
        )
    }
}

val TriageTier.widgetCode: String
    get() = shortCode
