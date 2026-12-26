package com.joel.resolutions

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.joel.resolutions.data.AppTimeZone
import com.joel.resolutions.data.ProgressEngine
import com.joel.resolutions.data.ResolutionsDatabase
import com.joel.resolutions.data.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Lightweight classic widget: no extra UI runtime and safe for lower-end devices. */
class ResolutionProgressWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        // goAsync keeps the process alive until the database read and push finish.
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try { pushUpdate(context.applicationContext) } finally { result.finish() }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val result = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try { pushUpdate(context.applicationContext) } finally { result.finish() }
            }
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.joel.resolutions.REFRESH_WIDGET"

        /** Fire-and-forget refresh for in-app callers that already run on a coroutine. */
        fun refresh(context: Context) {
            val appContext = context.applicationContext
            CoroutineScope(Dispatchers.IO).launch { pushUpdate(appContext) }
        }

        private suspend fun pushUpdate(appContext: Context) {
                val profile = UserPreferences.load(appContext)
                val zone = AppTimeZone.resolve(profile)
                val today = LocalDate.now(zone)
                val dao = ResolutionsDatabase.get(appContext).resolutionDao()
                val progress = ProgressEngine.dailyProgress(
                    dao.getAllResolutions(),
                    dao.getAllCheckIns(),
                    today,
                    zone
                )
                val manager = AppWidgetManager.getInstance(appContext)
                val component = ComponentName(appContext, ResolutionProgressWidget::class.java)
                val ids = manager.getAppWidgetIds(component)
                if (ids.isEmpty()) return
                val views = RemoteViews(appContext.packageName, R.layout.widget_resolution_progress).apply {
                    setTextViewText(R.id.widget_title, appContext.getString(R.string.widget_title))
                    setTextViewText(
                        R.id.widget_progress,
                        appContext.getString(R.string.widget_progress, progress.completed, progress.total)
                    )
                    setTextViewText(R.id.widget_percent, "${progress.percent}%")
                    setProgressBar(R.id.widget_progress_bar, 100, progress.percent, false)
                    val openIntent = PendingIntent.getActivity(
                        appContext,
                        4101,
                        Intent(appContext, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        },
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    setOnClickPendingIntent(R.id.widget_root, openIntent)
                    setOnClickPendingIntent(R.id.widget_open_button, openIntent)
                }
                manager.updateAppWidget(component, views)
        }
    }
}
