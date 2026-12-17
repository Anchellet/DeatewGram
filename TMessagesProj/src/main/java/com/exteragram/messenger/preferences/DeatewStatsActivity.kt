package com.exteragram.messenger.preferences

import android.view.View
import com.exteragram.messenger.*
import com.exteragram.messenger.stats.DeatewStats
import java.util.ArrayList
import org.telegram.messenger.LocaleController
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.messenger.UserObject
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter

class DeatewStatsActivity : BasePreferencesActivity() {

    private companion object {
        const val ID_ENABLED = 1
        const val ID_PRIVATE = 2
        const val ID_RESET = 3
        const val ID_ROWS = 100
        const val MAX_ROWS = 50
    }

    private val rows = HashMap<Int, Long>()

    override fun getTitle(): String = getString(R.string.DeatewStats)

    private fun nameOf(dialogId: Long): String {
        val user = messagesController.getUser(dialogId)
        return if (user != null) UserObject.getUserName(user) else dialogId.toString()
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        rows.clear()
        items.add(uCheck(ID_ENABLED, getString(R.string.DeatewStatsEnabled), deatewStatsEnabled))
        items.add(uCheck(ID_PRIVATE, getString(R.string.DeatewStatsPrivate), deatewStatsPrivateOnly))
        items.add(UItem.asShadow(getString(R.string.DeatewStatsInfo)))
        val list = DeatewStats.list(currentAccount).take(MAX_ROWS)
        if (list.isEmpty()) {
            items.add(UItem.asShadow(getString(R.string.DeatewStatsEmpty)))
        } else {
            items.add(UItem.asHeader(getString(R.string.DeatewStatsChats)))
            var id = ID_ROWS
            for (e in list) {
                rows[id] = e.dialogId
                items.add(UItem.asButton(id++, nameOf(e.dialogId), e.total().toString()))
            }
            items.add(UItem.asShadow(getString(R.string.DeatewStatsOpenHint)))
            items.add(uButton(ID_RESET, getString(R.string.DeatewStatsReset), red = true, searchable = false))
            items.add(UItem.asShadow())
        }
    }

    private fun replyTime(seconds: Long): String = when {
        seconds <= 0 -> "—"
        seconds < 60 -> LocaleController.formatPluralString("Seconds", seconds.toInt())
        else -> LocaleController.formatPluralString("Minutes", (seconds / 60).toInt())
    }

    private fun showDetails(dialogId: Long) {
        val activity = parentActivity ?: return
        val s = DeatewStats.get(currentAccount, dialogId)
        val max = (0..23).maxOf { s[it] }.coerceAtLeast(1)
        val bars = "▁▂▃▄▅▆▇█"
        val spark = (0..23).joinToString("") { bars[(s[it] * 7 / max).toInt()].toString() }
        val peak = (0..23).maxByOrNull { s[it] } ?: 0
        val average = if (s[27] > 0) s[26] / s[27] else 0L
        val text = String.format(
            getString(R.string.DeatewStatsDetail),
            s[24], s[25], String.format("%02d:00", peak), replyTime(average), spark
        )
        AlertDialog.Builder(activity)
            .setTitle(nameOf(dialogId))
            .setMessage(text)
            .setPositiveButton(getString(R.string.OK), null)
            .show()
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            ID_ENABLED -> toggleBooleanSettingAndRefresh(item) { deatewStatsEnabled = it }
            ID_PRIVATE -> toggleBooleanSettingAndRefresh(item) { deatewStatsPrivateOnly = it }
            ID_RESET -> {
                val activity = parentActivity ?: return
                AlertDialog.Builder(activity)
                    .setTitle(getString(R.string.DeatewStatsReset))
                    .setMessage(getString(R.string.DeatewStatsResetConfirm))
                    .setPositiveButton(getString(R.string.OK)) { _, _ ->
                        DeatewStats.reset()
                        listView.adapter.update(true)
                    }
                    .setNegativeButton(getString(R.string.Cancel), null)
                    .show()
            }
            else -> rows[item.id]?.let { showDetails(it) }
        }
    }
}
