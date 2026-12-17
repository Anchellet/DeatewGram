/*

 Typing log: who was typing to you and did not send the message.

*/

package com.exteragram.messenger.preferences

import android.os.Bundle
import android.view.View
import com.exteragram.messenger.ghost.GhostStore
import java.util.ArrayList
import java.util.Calendar
import org.telegram.messenger.LocaleController
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.messenger.UserObject
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ChatActivity
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter

class DeatewTypingLogActivity : BasePreferencesActivity() {

    private companion object {
        const val ID_CLEAR = 1
        const val ID_STATS = 10
        const val ID_ROWS = 100
        const val MAX_ROWS = 300
    }

    private val rowDialogs = HashMap<Int, Long>()

    override fun getTitle(): String = getString(R.string.GhostTypingLog)

    private fun duration(ms: Long): String {
        val sec = (ms / 1000).toInt()
        return when {
            sec < 5 -> getString(R.string.GhostTypingShort)
            sec < 60 -> LocaleController.formatPluralString("Seconds", sec)
            else -> LocaleController.formatPluralString("Minutes", sec / 60) + " " + LocaleController.formatPluralString("Seconds", sec % 60)
        }
    }

    private fun nameOf(dialogId: Long): String {
        val user = messagesController.getUser(dialogId)
        return if (user != null) UserObject.getUserName(user) else dialogId.toString()
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        rowDialogs.clear()
        val log = GhostStore.getTypingLog(currentAccount, MAX_ROWS).sortedByDescending { it.time }
        if (log.isEmpty()) {
            items.add(UItem.asShadow(getString(R.string.GhostTypingLogEmpty)))
            items.add(UItem.asShadow(getString(R.string.GhostTypingNote)))
            return
        }

        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val today = log.count { it.time >= startOfToday }
        val top = log.groupingBy { it.dialogId }.eachCount().maxByOrNull { it.value }

        items.add(UItem.asHeader(getString(R.string.DeatewTypingSummary)))
        items.add(UItem.asButton(ID_STATS, getString(R.string.DeatewTypingTotal), log.size.toString()))
        items.add(UItem.asButton(ID_STATS + 1, getString(R.string.DeatewTypingToday), today.toString()))
        if (top != null) {
            items.add(UItem.asButton(ID_STATS + 2, getString(R.string.DeatewTypingTop), "${nameOf(top.key)} (${top.value})"))
        }
        items.add(UItem.asShadow(getString(R.string.GhostTypingNote)))

        var lastDay = ""
        var id = ID_ROWS
        for (e in log) {
            val day = LocaleController.formatDateChat(e.time / 1000, true)
            if (day != lastDay) {
                lastDay = day
                items.add(UItem.asHeader(day))
            }
            val time = LocaleController.getInstance().formatterDay.format(e.time)
            rowDialogs[id] = e.dialogId
            items.add(UItem.asButton(id++, nameOf(e.dialogId), "$time · ${duration(e.duration)}"))
        }
        items.add(UItem.asShadow(getString(R.string.DeatewTypingOpenHint)))
        items.add(uButton(ID_CLEAR, getString(R.string.GhostTypingLogClear), red = true, searchable = false))
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id == ID_CLEAR) {
            val activity = parentActivity ?: return
            AlertDialog.Builder(activity)
                .setTitle(getString(R.string.GhostTypingLogClear))
                .setMessage(getString(R.string.GhostTypingLogClearConfirm))
                .setPositiveButton(getString(R.string.OK)) { _, _ ->
                    GhostStore.clearTypingLog(currentAccount)
                    listView.adapter.update(true)
                }
                .setNegativeButton(getString(R.string.Cancel), null)
                .show()
            return
        }
        val dialogId = rowDialogs[item.id] ?: return
        presentFragment(ChatActivity(Bundle().apply { putLong("user_id", dialogId) }))
    }
}
