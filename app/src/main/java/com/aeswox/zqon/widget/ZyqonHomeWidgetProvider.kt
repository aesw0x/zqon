package com.aeswox.zqon.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.SizeF
import android.widget.RemoteViews
import com.aeswox.zqon.MainActivity
import com.aeswox.zqon.R
import com.aeswox.zqon.data.ZyqonAppStore

/**
 * Home screen widget displaying today's scheduled workout, forgiving weekly streak,
 * calories, water, steps, 1-tap water logging, and deep-link quick actions.
 * Uses Android 12+ responsive layouts (compact 2-row for 4x2, full 3-row for 4x3+).
 */
class ZyqonHomeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        updateAllWidgets(context, appWidgetManager, appWidgetIds)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        updateAllWidgets(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    companion object {
        const val ACTION_QUICK_ADD_WATER = "com.aeswox.zqon.widget.ACTION_QUICK_ADD_WATER"
        const val EXTRA_WATER_AMOUNT_ML = "com.aeswox.zqon.extra.WATER_AMOUNT_ML"
        const val EXTRA_WIDGET_ROUTE = "com.aeswox.zqon.extra.WIDGET_ROUTE"

        const val ROUTE_HOME = "home"
        const val ROUTE_START_WORKOUT = "start_workout"
        const val ROUTE_LOG_FOOD = "log_food"
        const val ROUTE_FOOD_LOG = "food_log"
        const val ROUTE_WATER = "water"
        const val ROUTE_STEPS = "steps"

        fun requestUpdate(context: Context) {
            runCatching {
                val appContext = context.applicationContext
                val manager = AppWidgetManager.getInstance(appContext)
                val component = ComponentName(appContext, ZyqonHomeWidgetProvider::class.java)
                val ids = manager.getAppWidgetIds(component)
                if (ids.isNotEmpty()) {
                    updateAllWidgets(appContext, manager, ids)
                }
            }
        }

        private fun updateAllWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray,
        ) {
            val prefs = context.getSharedPreferences("zyqon_settings", Context.MODE_PRIVATE)
            val existing = decodeWidgetSnapshot(prefs.getString(KEY_WIDGET_SNAPSHOT_JSON, null))
            val rawState = prefs.getString(ZyqonAppStore.KEY_APP_STATE_JSON, null)
            val snapshot = refreshSnapshotForTodayFromRawJson(rawState, existing)
            val display = formatWidgetDisplay(snapshot)

            val compactViews = buildCompactViews(context, display)
            val mediumViews = buildMediumViews(context, display)
            val fullViews = buildFullViews(context, display)
            val responsiveViews = RemoteViews(
                mapOf(
                    SizeF(220f, 120f) to compactViews,
                    SizeF(220f, 178f) to mediumViews,
                    SizeF(220f, 224f) to fullViews,
                ),
            )

            appWidgetIds.forEach { appWidgetId ->
                appWidgetManager.updateAppWidget(appWidgetId, responsiveViews)
            }
        }

        private fun buildCompactViews(
            context: Context,
            display: ZyqonWidgetDisplay,
        ): RemoteViews = RemoteViews(context.packageName, R.layout.widget_zyqon_home_compact).apply {
            setTextViewText(R.id.widget_workout_title, display.workoutTitle)
            setTextViewText(R.id.widget_workout_subtitle, display.workoutSubtitle)
            setTextViewText(R.id.widget_start_button, display.primaryCtaLabel)
            setTextViewText(R.id.widget_quick_water_button, display.quickWaterLabel)

            setContentDescription(R.id.widget_root, "Open zqon home")
            setContentDescription(
                R.id.widget_start_button,
                if (display.primaryCtaLabel == "Start") "Start ${display.workoutTitle}" else "Open workouts",
            )
            setContentDescription(
                R.id.widget_quick_water_button,
                "Log ${display.quickWaterLabel.removePrefix("+")} of water",
            )
            setContentDescription(R.id.widget_log_food_button, "Log food")

            setOnClickPendingIntent(
                R.id.widget_root,
                routePendingIntent(context, ROUTE_HOME, requestCode = 100),
            )
            setOnClickPendingIntent(
                R.id.widget_start_button,
                routePendingIntent(context, ROUTE_START_WORKOUT, requestCode = 102),
            )
            setOnClickPendingIntent(
                R.id.widget_log_food_button,
                routePendingIntent(context, ROUTE_LOG_FOOD, requestCode = 106),
            )
            setOnClickPendingIntent(
                R.id.widget_quick_water_button,
                quickWaterPendingIntent(context, display.quickWaterAmountMl),
            )
        }

        private fun buildMediumViews(
            context: Context,
            display: ZyqonWidgetDisplay,
        ): RemoteViews = RemoteViews(context.packageName, R.layout.widget_zyqon_home_medium).apply {
            setTextViewText(R.id.widget_workout_title, display.workoutTitle)
            setTextViewText(R.id.widget_workout_subtitle, display.workoutSubtitle)
            setTextViewText(R.id.widget_streak_badge, display.streakBadge)
            setTextViewText(R.id.widget_start_button, display.primaryCtaLabel)
            setTextViewText(R.id.widget_calories_value, display.caloriesValue)
            setTextViewText(R.id.widget_water_value, display.waterValue)
            setTextViewText(R.id.widget_steps_value, display.stepsValue)
            setTextViewText(R.id.widget_quick_water_button, display.quickWaterLabel)

            setContentDescription(R.id.widget_root, "Open zqon home")
            setContentDescription(
                R.id.widget_start_button,
                if (display.primaryCtaLabel == "Start") "Start ${display.workoutTitle}" else "Open workouts",
            )
            setContentDescription(
                R.id.widget_tile_calories,
                "Calories ${display.caloriesValue} ${display.caloriesCaption}. Open food log.",
            )
            setContentDescription(
                R.id.widget_tile_water,
                "Water ${display.waterValue} ${display.waterCaption}. Open water log.",
            )
            setContentDescription(
                R.id.widget_tile_steps,
                "Steps ${display.stepsValue} ${display.stepsCaption}. Open steps.",
            )
            setContentDescription(
                R.id.widget_quick_water_button,
                "Log ${display.quickWaterLabel.removePrefix("+")} of water",
            )
            setContentDescription(R.id.widget_log_food_button, "Log food")

            setOnClickPendingIntent(
                R.id.widget_root,
                routePendingIntent(context, ROUTE_HOME, requestCode = 100),
            )
            setOnClickPendingIntent(
                R.id.widget_start_button,
                routePendingIntent(context, ROUTE_START_WORKOUT, requestCode = 102),
            )
            setOnClickPendingIntent(
                R.id.widget_tile_calories,
                routePendingIntent(context, ROUTE_FOOD_LOG, requestCode = 103),
            )
            setOnClickPendingIntent(
                R.id.widget_tile_water,
                routePendingIntent(context, ROUTE_WATER, requestCode = 104),
            )
            setOnClickPendingIntent(
                R.id.widget_tile_steps,
                routePendingIntent(context, ROUTE_STEPS, requestCode = 105),
            )
            setOnClickPendingIntent(
                R.id.widget_log_food_button,
                routePendingIntent(context, ROUTE_LOG_FOOD, requestCode = 106),
            )
            setOnClickPendingIntent(
                R.id.widget_quick_water_button,
                quickWaterPendingIntent(context, display.quickWaterAmountMl),
            )
        }

        private fun buildFullViews(
            context: Context,
            display: ZyqonWidgetDisplay,
        ): RemoteViews = RemoteViews(context.packageName, R.layout.widget_zyqon_home).apply {
            setTextViewText(R.id.widget_workout_title, display.workoutTitle)
            setTextViewText(R.id.widget_workout_subtitle, display.workoutSubtitle)
            setTextViewText(R.id.widget_streak_badge, display.streakBadge)
            setTextViewText(R.id.widget_start_button, display.primaryCtaLabel)
            setTextViewText(R.id.widget_calories_value, display.caloriesValue)
            setTextViewText(R.id.widget_calories_caption, display.caloriesCaption)
            setTextViewText(R.id.widget_water_value, display.waterValue)
            setTextViewText(R.id.widget_water_caption, display.waterCaption)
            setTextViewText(R.id.widget_steps_value, display.stepsValue)
            setTextViewText(R.id.widget_steps_caption, display.stepsCaption)
            setTextViewText(R.id.widget_quick_water_button, display.quickWaterLabel)

            setContentDescription(R.id.widget_root, "Open zqon home")
            setContentDescription(
                R.id.widget_start_button,
                if (display.primaryCtaLabel == "Start") "Start ${display.workoutTitle}" else "Open workouts",
            )
            setContentDescription(
                R.id.widget_tile_calories,
                "Calories ${display.caloriesValue} ${display.caloriesCaption}. Open food log.",
            )
            setContentDescription(
                R.id.widget_tile_water,
                "Water ${display.waterValue} ${display.waterCaption}. Open water log.",
            )
            setContentDescription(
                R.id.widget_tile_steps,
                "Steps ${display.stepsValue} ${display.stepsCaption}. Open steps.",
            )
            setContentDescription(
                R.id.widget_quick_water_button,
                "Log ${display.quickWaterLabel.removePrefix("+")} of water",
            )
            setContentDescription(R.id.widget_log_food_button, "Log food")

            setOnClickPendingIntent(
                R.id.widget_root,
                routePendingIntent(context, ROUTE_HOME, requestCode = 100),
            )
            setOnClickPendingIntent(
                R.id.widget_start_button,
                routePendingIntent(context, ROUTE_START_WORKOUT, requestCode = 102),
            )
            setOnClickPendingIntent(
                R.id.widget_tile_calories,
                routePendingIntent(context, ROUTE_FOOD_LOG, requestCode = 103),
            )
            setOnClickPendingIntent(
                R.id.widget_tile_water,
                routePendingIntent(context, ROUTE_WATER, requestCode = 104),
            )
            setOnClickPendingIntent(
                R.id.widget_tile_steps,
                routePendingIntent(context, ROUTE_STEPS, requestCode = 105),
            )
            setOnClickPendingIntent(
                R.id.widget_log_food_button,
                routePendingIntent(context, ROUTE_LOG_FOOD, requestCode = 106),
            )
            setOnClickPendingIntent(
                R.id.widget_quick_water_button,
                quickWaterPendingIntent(context, display.quickWaterAmountMl),
            )
        }

        private fun routePendingIntent(
            context: Context,
            route: String,
            requestCode: Int,
        ): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_WIDGET_ROUTE, route)
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        private fun quickWaterPendingIntent(
            context: Context,
            amountMl: Int,
        ): PendingIntent {
            val intent = Intent(context, ZyqonWidgetActionReceiver::class.java).apply {
                action = ACTION_QUICK_ADD_WATER
                putExtra(EXTRA_WATER_AMOUNT_ML, amountMl)
            }
            return PendingIntent.getBroadcast(
                context,
                200,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }
    }
}
