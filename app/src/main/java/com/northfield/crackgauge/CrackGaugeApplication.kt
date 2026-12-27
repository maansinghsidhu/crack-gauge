package com.northfield.crackgauge

import android.app.Application
import com.northfield.crackgauge.data.ai.CrackAiTriageRepository
import com.northfield.crackgauge.data.billing.EntitlementRepository
import com.northfield.crackgauge.data.billing.PlayBillingEntitlementRepository
import com.northfield.crackgauge.data.cloud.CloudSyncRepository
import com.northfield.crackgauge.data.export.PdfFieldReportGenerator
import com.northfield.crackgauge.data.local.CrackGaugeDatabase
import com.northfield.crackgauge.data.preferences.AppPreferencesRepository

class CrackGaugeApplication : Application() {
    val database: CrackGaugeDatabase by lazy { CrackGaugeDatabase.getInstance(this) }
    val preferencesRepository: AppPreferencesRepository by lazy { AppPreferencesRepository(this) }
    val entitlementRepository: EntitlementRepository by lazy {
        PlayBillingEntitlementRepository(this, preferencesRepository)
    }
    val aiTriageRepository: CrackAiTriageRepository by lazy { CrackAiTriageRepository(this) }
    val cloudSyncRepository: CloudSyncRepository by lazy { CloudSyncRepository(this) }
    val pdfReportGenerator: PdfFieldReportGenerator by lazy { PdfFieldReportGenerator(this) }

    override fun onCreate() {
        super.onCreate()
        entitlementRepository.start()
        cloudSyncRepository.refreshSession()
    }
}
