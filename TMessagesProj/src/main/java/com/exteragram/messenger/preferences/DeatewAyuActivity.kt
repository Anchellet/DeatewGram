/*

 This is the source code of exteraGram for Android.

 We do not and cannot prevent the use of our code,
 but be respectful and credit the original author.

 Copyright @exteraGram, 2022-2026

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.exteragram.messenger.preferences

import android.view.View
import com.exteragram.messenger.*
import java.util.ArrayList
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter

class DeatewAyuActivity : BasePreferencesActivity() {

    enum class AyuItem {
        GHOST_MODE,
        HIDE_ONLINE,
        NO_READ,
        NO_TYPING,
        NO_STORY,
        NO_CONTENT,
        SEND_QUIET,
        OFFLINE,
        PEEK,
        INDICATOR,
        SAVE_DELETED,
        SAVE_EDITS,
        SAVE_ONE_TIME,
        SAVE_TYPING,
        TYPING_LOG;

        val id: Int = ordinal + 1
    }

    override fun getTitle(): String = getString(R.string.DeatewAyu)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(uCheck(AyuItem.GHOST_MODE, getString(R.string.GhostMode), ghostMode, linkAlias = "ghostMode"))
        items.add(UItem.asShadow(getString(R.string.GhostModeInfo)))
        if (ghostMode) {
            items.add(UItem.asHeader(getString(R.string.DeatewHideSection)))
            items.add(uCheck(AyuItem.HIDE_ONLINE, getString(R.string.GhostHideOnline), ghostHideOnline, linkAlias = "ghostHideOnline"))
            items.add(uCheck(AyuItem.NO_READ, getString(R.string.GhostNoReadReceipts), ghostNoReadReceipts, linkAlias = "ghostNoReadReceipts"))
            items.add(uCheck(AyuItem.NO_TYPING, getString(R.string.GhostNoTyping), ghostNoTyping, linkAlias = "ghostNoTyping"))
            items.add(uCheck(AyuItem.NO_STORY, getString(R.string.GhostNoStoryViews), ghostNoStoryViews, linkAlias = "ghostNoStoryViews"))
            items.add(uCheck(AyuItem.NO_CONTENT, getString(R.string.GhostNoContentRead), ghostNoContentRead, linkAlias = "ghostNoContentRead"))
            items.add(UItem.asShadow())
            items.add(UItem.asHeader(getString(R.string.DeatewMoreSection)))
            items.add(uCheck(AyuItem.SEND_QUIET, getString(R.string.GhostSendQuiet), ghostSendQuiet, linkAlias = "ghostSendQuiet"))
            items.add(uCheck(AyuItem.OFFLINE, getString(R.string.GhostAlwaysOffline), ghostAlwaysOffline, linkAlias = "ghostAlwaysOffline"))
            items.add(uCheck(AyuItem.PEEK, getString(R.string.GhostPeek), ghostPeek, linkAlias = "ghostPeek"))
            items.add(uCheck(AyuItem.INDICATOR, getString(R.string.GhostShowIndicator), ghostShowIndicator, linkAlias = "ghostShowIndicator"))
            items.add(UItem.asShadow())
        }
        items.add(UItem.asHeader(getString(R.string.GhostSaveSection)))
        items.add(uCheck(AyuItem.SAVE_DELETED, getString(R.string.GhostSaveDeleted), ghostSaveDeleted, linkAlias = "ghostSaveDeleted"))
        items.add(uCheck(AyuItem.SAVE_EDITS, getString(R.string.GhostSaveEdits), ghostSaveEdits, linkAlias = "ghostSaveEdits"))
        items.add(uCheck(AyuItem.SAVE_ONE_TIME, getString(R.string.GhostSaveOneTime), ghostSaveOneTime, linkAlias = "ghostSaveOneTime"))
        items.add(uCheck(AyuItem.SAVE_TYPING, getString(R.string.GhostSaveTyping), ghostSaveTyping, linkAlias = "ghostSaveTyping"))
        items.add(uButton(AyuItem.TYPING_LOG, getString(R.string.GhostTypingLog), linkAlias = "ghostTypingLog"))
        items.add(UItem.asShadow(getString(R.string.GhostSaveInfo) + " " + getString(R.string.GhostTypingInfo)))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > AyuItem.entries.size) return
        when (AyuItem.entries[item.id - 1]) {
            AyuItem.GHOST_MODE -> toggleBooleanSettingAndRefresh(item) { ghostMode = it }
            AyuItem.HIDE_ONLINE -> toggleBooleanSettingAndRefresh(item) { ghostHideOnline = it }
            AyuItem.NO_READ -> toggleBooleanSettingAndRefresh(item) { ghostNoReadReceipts = it }
            AyuItem.NO_TYPING -> toggleBooleanSettingAndRefresh(item) { ghostNoTyping = it }
            AyuItem.NO_STORY -> toggleBooleanSettingAndRefresh(item) { ghostNoStoryViews = it }
            AyuItem.NO_CONTENT -> toggleBooleanSettingAndRefresh(item) { ghostNoContentRead = it }
            AyuItem.SEND_QUIET -> toggleBooleanSettingAndRefresh(item) { ghostSendQuiet = it }
            AyuItem.OFFLINE -> toggleBooleanSettingAndRefresh(item) { ghostAlwaysOffline = it }
            AyuItem.PEEK -> toggleBooleanSettingAndRefresh(item) { ghostPeek = it }
            AyuItem.INDICATOR -> toggleBooleanSettingAndRefresh(item) { ghostShowIndicator = it }
            AyuItem.SAVE_DELETED -> toggleBooleanSettingAndRefresh(item) { ghostSaveDeleted = it }
            AyuItem.SAVE_EDITS -> toggleBooleanSettingAndRefresh(item) { ghostSaveEdits = it }
            AyuItem.SAVE_ONE_TIME -> toggleBooleanSettingAndRefresh(item) { ghostSaveOneTime = it }
            AyuItem.SAVE_TYPING -> toggleBooleanSettingAndRefresh(item) { ghostSaveTyping = it }
            AyuItem.TYPING_LOG -> presentFragment(DeatewTypingLogActivity())
        }
    }
}
