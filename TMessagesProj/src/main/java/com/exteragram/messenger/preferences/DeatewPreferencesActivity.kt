/*

 This is the source code of exteraGram for Android.

 We do not and cannot prevent the use of our code,
 but be respectful and credit the original author.

 Copyright @exteraGram, 2022-2026

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.exteragram.messenger.preferences

import android.content.Context
import android.view.View
import com.exteragram.messenger.ghostMode
import com.exteragram.messenger.plugins.PluginsController
import com.exteragram.messenger.preferences.chats.ChatsPreferencesActivity
import com.exteragram.messenger.plugins.ui.DeatewPluginsActivity
import com.exteragram.messenger.preferences.components.DeatewHeaderCell
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.messenger.browser.Browser
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class DeatewPreferencesActivity : BasePreferencesActivity() {

    /** A new section is its own screen plus one entry here. */
    enum class Section(val title: Int, val icon: Int, val alias: String, val screen: () -> BasePreferencesActivity) {
        AYU(R.string.DeatewAyu, R.drawable.ic_ghost, "deatewAyu", ::DeatewAyuActivity),
        MENU(R.string.DeatewMenuSection, R.drawable.msg_list, "deatewMenu", ::DeatewMenuActivity),
        STATS(R.string.DeatewStats, R.drawable.msg_stats, "deatewStats", ::DeatewStatsActivity),
        CHATS(R.string.SearchAllChatsShort, R.drawable.msg_discussion, "deatewChats", ::ChatsPreferencesActivity),
        LOOK(R.string.DeatewLook, R.drawable.msg_theme, "deatewLook", ::DeatewLookActivity),
        GENERAL(R.string.General, R.drawable.msg_media, "deatewGeneral", ::DeatewGeneralActivity),
        CONTROL(R.string.DeatewControlCenter, R.drawable.msg_settings, "deatewControlCenter", ::DeatewControlCenterActivity),
        APP(R.string.DeatewAppSection, R.drawable.msg_settings, "deatewApp", ::GeneralPreferencesActivity),
        OTHER(R.string.LocalOther, R.drawable.msg_fave, "deatewOther", ::OtherPreferencesActivity),
        PLUGINS(R.string.DeatewPlugins, R.drawable.msg_plugins, "deatewPlugins", ::DeatewPluginsSectionActivity);

        val id: Int = ordinal + 1
    }

    private var header: DeatewHeaderCell? = null
    private val basedOnId = Section.entries.size + 1
    private val channelId = basedOnId + 1

    override fun getTitle(): String = "DeatewGram"

    override fun createView(context: Context): View {
        header = DeatewHeaderCell(context)
        val view = super.createView(context)
        if (PluginsController.isPluginEngineSupported()) {
            // top-right shortcut to the plugin engine settings
            actionBar.createMenu().addItem(0, R.drawable.msg_plugins).apply {
                contentDescription = getString(R.string.DeatewPluginsEngine)
                setOnClickListener { presentFragment(DeatewPluginsActivity()) }
            }
        }
        return view
    }

    override fun onResume() {
        super.onResume()
        listView?.adapter?.update(false) // the ghost status may have changed on a sub-screen
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        header?.let {
            it.setActive(ghostMode)
            items.add(UItem.asCustomShadow(it, DeatewHeaderCell.HEIGHT_DP))
        }
        Section.entries.forEach {
            if (it != Section.PLUGINS || PluginsController.isPluginEngineSupported()) {
                items.add(uButton(it.id, getString(it.title), it.icon, linkAlias = it.alias))
            }
        }
        items.add(UItem.asShadow())
        items.add(uButton(channelId, getString(R.string.DeatewChannel), R.drawable.msg_channel, value = "@DeatewGram"))
        items.add(uButton(basedOnId, getString(R.string.DeatewBasedOn), value = "GitHub"))
        items.add(UItem.asShadow("${getString(R.string.DeatewVersion)}: ${org.telegram.messenger.BuildConfig.DEATEW_BUILD}"))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id == channelId) {
            messagesController.openByUserName("DeatewGram", this, 1)
            return
        }
        if (item.id == basedOnId) {
            Browser.openUrl(parentActivity, "https://github.com/exteraSquad/exteraGram")
            return
        }
        Section.entries.getOrNull(item.id - 1)?.let { presentFragment(it.screen()) }
    }
}
