package com.aeswox.zqon.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.aeswox.zqon.data.ZyqonAppStore
import com.aeswox.zqon.health.ZyqonHealthConnectManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * Non-exported receiver for internal widget actions (e.g. 1-tap water logging),
 * preventing third-party apps from spoofing broadcasts to the exported AppWidgetProvider.
 */
class ZyqonWidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ZyqonHomeWidgetProvider.ACTION_QUICK_ADD_WATER) {
            val amountMl = intent.getIntExtra(ZyqonHomeWidgetProvider.EXTRA_WATER_AMOUNT_ML, 250)
                .coerceIn(25, 3000)
            val prefs = context.getSharedPreferences("zyqon_settings", Context.MODE_PRIVATE)
            ZyqonAppStore.quickAddWaterFromWidget(prefs, amountMl)
            ZyqonHomeWidgetProvider.requestUpdate(context)

            val raw = prefs.getString(ZyqonAppStore.KEY_APP_STATE_JSON, null)
            val shouldWriteHc = raw?.let {
                runCatching {
                    JSONObject(it).optJSONObject("preferences")?.optBoolean("healthConnectWriteEnabled", false)
                }.getOrNull()
            } == true
            if (shouldWriteHc) {
                val appContext = context.applicationContext
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        runCatching {
                            ZyqonHealthConnectManager(appContext).writeHydration(amountMl)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
