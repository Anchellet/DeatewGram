package com.exteragram.messenger.preferences

import android.view.View
import com.exteragram.messenger.*
import com.exteragram.messenger.menu.DeatewMenu
import java.util.ArrayList
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ChatActivity
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter

class DeatewMenuActivity : BasePreferencesActivity() {

    private class Toggle(val title: Int, val get: () -> Boolean, val set: (Boolean) -> Unit)

    private fun own(title: Int, key: String) =
        Toggle(title, { DeatewMenu.isEnabled(key) }, { DeatewMenu.setEnabled(key, it) })

    private fun option(title: Int, vararg ids: Int) = Toggle(
        title,
        { DeatewMenu.isEnabled(DeatewMenu.optionKey(ids[0])) },
        { value -> ids.forEach { DeatewMenu.setEnabled(DeatewMenu.optionKey(it), value) } },
    )

    private val groups: List<Pair<Int, List<Toggle>>> by lazy {
        listOf(
            R.string.DeatewGroupNew to listOf(
                own(R.string.DeatewForwardNoQuote, DeatewMenu.FORWARD_NOQUOTE),
                own(R.string.DeatewHide, DeatewMenu.HIDE),
                own(R.string.DeatewFromAuthor, DeatewMenu.FROM_AUTHOR),
                own(R.string.DeatewRemind, DeatewMenu.REMIND),
                own(R.string.DeatewReplyPrivate, DeatewMenu.REPLY_PRIVATE),
            ),
            R.string.DeatewGroupStandard to listOf(
                option(R.string.Reply, ChatActivity.OPTION_REPLY),
                option(R.string.Copy, ChatActivity.OPTION_COPY),
                option(R.string.Forward, ChatActivity.OPTION_FORWARD),
                option(R.string.Edit, ChatActivity.OPTION_EDIT),
                option(R.string.Delete, ChatActivity.OPTION_DELETE),
                option(R.string.PinMessage, ChatActivity.OPTION_PIN, ChatActivity.OPTION_UNPIN),
                option(R.string.TranslateMessage, ChatActivity.OPTION_TRANSLATE),
                option(R.string.CopyLink, ChatActivity.OPTION_COPY_LINK),
            ),
            R.string.DeatewGroupExtra to listOf(
                Toggle(R.string.DeatewSaveButton, { showSaveMessageButton }, { showSaveMessageButton = it }),
                Toggle(R.string.Repeat, { showRepeatMessageButton }, { showRepeatMessageButton = it }),
                Toggle(R.string.DeatewDetailsButton, { showDetailsButton }, { showDetailsButton = it }),
                option(R.string.GhostReadMessage, ChatActivity.OPTION_GHOST_READ),
                option(R.string.GhostEditHistory, ChatActivity.OPTION_GHOST_EDITS),
            ),
        )
    }

    private val resetId = 100
    private val restoreId = 101

    override fun getTitle(): String = getString(R.string.DeatewMenuSection)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        var id = 1
        groups.forEach { (header, toggles) ->
            items.add(UItem.asHeader(getString(header)))
            toggles.forEach { items.add(uCheck(id++, getString(it.title), it.get())) }
            items.add(UItem.asShadow())
        }
        items.add(uButton(resetId, getString(R.string.DeatewResetMenu), R.drawable.msg_reset))
        items.add(uButton(restoreId, getString(R.string.DeatewRestoreHidden), R.drawable.msg_message))
        items.add(UItem.asShadow(getString(R.string.DeatewRestoreHiddenInfo)))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id == resetId) {
            DeatewMenu.resetButtons()
            listView.adapter.update(true)
            return
        }
        if (item.id == restoreId) {
            DeatewMenu.restoreAll()
            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(R.string.DeatewRestored)).show()
            return
        }
        val toggle = groups.flatMap { it.second }.getOrNull(item.id - 1) ?: return
        toggleBooleanSettingAndRefresh(item) { toggle.set(it) }
    }
}
