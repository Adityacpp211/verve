package com.example.ui.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.FocusGuardApplication
import com.example.MainActivity
import com.example.R

/**
 * Verve home-screen widget.
 *
 * Every value comes from the shared repository, so the widget never shows a figure the
 * app would disagree with. Before the repository has hydrated the score reads "—"
 * rather than a placeholder percentage.
 */
class VerveWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val repository = FocusGuardApplication.container()?.repository
            val stats = repository?.dailyStats?.value
            val session = repository?.activeSession?.value
            val shieldOn = repository?.shortsAndReelsMasterShield?.value ?: false

            val views = RemoteViews(context.packageName, R.layout.widget_verve_focus).apply {
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                setOnClickPendingIntent(R.id.widget_action_btn, pendingIntent)

                setTextViewText(
                    R.id.widget_focus_score,
                    stats?.let { "${it.focusScorePercent}%" } ?: "—"
                )
                setTextViewText(
                    R.id.widget_subtext,
                    when {
                        session != null ->
                            "Focus • ${session.remainingSeconds / 60}m left"
                        stats != null ->
                            "Daily focus score • ${stats.focusedTodayMinutes}m focused"
                        else -> "Daily focus score"
                    }
                )
                setTextViewText(
                    R.id.widget_status_pill,
                    if (shieldOn) "● SHIELD ON" else "● SHIELD OFF"
                )
                setTextColor(
                    R.id.widget_status_pill,
                    context.getColor(
                        if (shieldOn) R.color.verve_violet else R.color.verve_text_muted
                    )
                )
                setTextViewText(
                    R.id.widget_action_btn,
                    if (session != null) "Return to focus" else "Open Verve"
                )
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        /** Pushes the current repository values to every placed widget. */
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(
                android.content.ComponentName(context, VerveWidgetProvider::class.java)
            )
            ids.forEach { updateAppWidget(context, manager, it) }
        }
    }
}
