package com.joel.resolutions

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.view.View
import android.widget.RemoteViews
import com.joel.resolutions.data.ResolutionsDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** To-do widget: each task row carries its own tap target, so ticking works straight from the home screen. */
class TodoListWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try { pushUpdate(context.applicationContext) } finally { result.finish() }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_TOGGLE -> {
                val id = intent.getLongExtra(EXTRA_TODO_ID, -1L)
                if (id > 0) {
                    val result = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val dao = ResolutionsDatabase.get(context.applicationContext).todoDao()
                            val todo = dao.getTodo(id)
                            if (todo != null) dao.setDone(id, !todo.done, if (!todo.done) nowKey(context.applicationContext) else null)
                            pushUpdate(context.applicationContext)
                        } finally { result.finish() }
                    }
                }
            }
            ACTION_REFRESH -> {
                val result = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try { pushUpdate(context.applicationContext) } finally { result.finish() }
                }
            }
        }
    }

    companion object {
        const val ACTION_TOGGLE = "com.joel.resolutions.TOGGLE_TODO"
        const val ACTION_REFRESH = "com.joel.resolutions.REFRESH_TODO_WIDGET"
        const val EXTRA_TODO_ID = "com.joel.resolutions.extra.TODO_ID"
        private const val MAX_ROWS = 4

        /** Fire-and-forget refresh for in-app callers that already run on a coroutine. */
        fun refresh(context: Context) {
            val appContext = context.applicationContext
            CoroutineScope(Dispatchers.IO).launch { pushUpdate(appContext) }
        }

        private fun nowKey(context: Context): String {
            val profile = com.joel.resolutions.data.UserPreferences.load(context)
            return com.joel.resolutions.data.ProgressEngine.dayKey(
                java.time.LocalDate.now(com.joel.resolutions.data.AppTimeZone.resolve(profile))
            )
        }

        private suspend fun pushUpdate(appContext: Context) {
            val dao = ResolutionsDatabase.get(appContext).todoDao()
            val todos = dao.getAllTodos()
            val manager = AppWidgetManager.getInstance(appContext)
            val component = ComponentName(appContext, TodoListWidget::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return
            val views = RemoteViews(appContext.packageName, R.layout.widget_todo_list).apply {
                setTextViewText(R.id.widget_todo_title, appContext.getString(R.string.widget_todo_title))
                setTextViewText(
                    R.id.widget_todo_count,
                    appContext.getString(R.string.widget_todo_count, todos.count { it.done }, todos.size)
                )
                setTextViewText(R.id.widget_todo_empty, appContext.getString(R.string.widget_todo_empty))
                setTextViewText(R.id.widget_todo_hint, appContext.getString(R.string.widget_todo_hint))
                setViewVisibility(R.id.widget_todo_empty, if (todos.isEmpty()) View.VISIBLE else View.GONE)

                val openIntent = PendingIntent.getActivity(
                    appContext,
                    4201,
                    Intent(appContext, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_todo_root, openIntent)
                setOnClickPendingIntent(R.id.widget_todo_title, openIntent)
                setOnClickPendingIntent(R.id.widget_todo_hint, openIntent)
                setOnClickPendingIntent(R.id.widget_todo_empty, openIntent)

                for (index in 0 until MAX_ROWS) {
                    val rowId = when (index) {
                        0 -> R.id.widget_todo_row_1
                        1 -> R.id.widget_todo_row_2
                        2 -> R.id.widget_todo_row_3
                        else -> R.id.widget_todo_row_4
                    }
                    val checkId = when (index) {
                        0 -> R.id.widget_todo_check_1
                        1 -> R.id.widget_todo_check_2
                        2 -> R.id.widget_todo_check_3
                        else -> R.id.widget_todo_check_4
                    }
                    val textId = when (index) {
                        0 -> R.id.widget_todo_text_1
                        1 -> R.id.widget_todo_text_2
                        2 -> R.id.widget_todo_text_3
                        else -> R.id.widget_todo_text_4
                    }
                    val todo = todos.getOrNull(index)
                    if (todo == null) {
                        setViewVisibility(rowId, View.GONE)
                    } else {
                        setViewVisibility(rowId, View.VISIBLE)
                        setTextViewText(textId, todo.text)
                        setTextColor(textId, appContext.getColor(if (todo.done) R.color.widget_muted else R.color.widget_text))
                        setInt(
                            textId,
                            "setPaintFlags",
                            if (todo.done) Paint.ANTI_ALIAS_FLAG or Paint.STRIKE_THRU_TEXT_FLAG else Paint.ANTI_ALIAS_FLAG
                        )
                        setImageViewResource(checkId, if (todo.done) R.drawable.widget_todo_check_on else R.drawable.widget_todo_check_off)
                        val toggleIntent = PendingIntent.getBroadcast(
                            appContext,
                            (todo.id % Int.MAX_VALUE).toInt(),
                            Intent(appContext, TodoListWidget::class.java).apply {
                                action = ACTION_TOGGLE
                                putExtra(EXTRA_TODO_ID, todo.id)
                            },
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        setOnClickPendingIntent(rowId, toggleIntent)
                    }
                }
            }
            manager.updateAppWidget(component, views)
        }
    }
}
