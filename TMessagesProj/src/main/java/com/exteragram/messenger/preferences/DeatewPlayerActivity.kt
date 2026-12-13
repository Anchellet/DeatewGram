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
import com.exteragram.messenger.*
import com.exteragram.messenger.preferences.components.DeatewPlayerPreview
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class DeatewPlayerActivity : BasePreferencesActivity() {

    enum class PlayerItem {
        PRESET, COVER, RING, CENTER, AUTHOR, REPEAT, GLOW, MINI;

        val id: Int = ordinal + 1
    }

    private var preview: DeatewPlayerPreview? = null

    override fun getTitle(): String = getString(R.string.DeatewPlayerView)

    override fun createView(context: Context): View {
        preview = DeatewPlayerPreview(context)
        return super.createView(context)
    }

    private fun covers(): Array<CharSequence> = arrayOf(
        getString(R.string.DeatewCoverSquare), getString(R.string.DeatewCoverCircle), getString(R.string.DeatewCoverVinyl)
    )

    private fun presets(): Array<CharSequence> = arrayOf(
        getString(R.string.DeatewPresetClassic), getString(R.string.DeatewPresetVinyl), getString(R.string.DeatewPresetMax)
    )

    private fun applyPreset(index: Int) {
        playerCover = if (index == 0) 0 else 2
        playerRing = index == 2
        playerCenterTitle = index == 2
        playerShowAuthor = true
        playerShowRepeat = true
        neonPlayer = index != 0
        miniPlayerNeon = index == 2
    }

    private fun redraw() {
        preview?.invalidate()
        listView.adapter.update(true)
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        preview?.let { items.add(UItem.asCustomShadow(it, DeatewPlayerPreview.HEIGHT_DP)) }
        items.add(uButton(PlayerItem.PRESET, getString(R.string.DeatewPreset)))
        items.add(uButton(PlayerItem.COVER, getString(R.string.DeatewCover), value = covers()[playerCover.coerceIn(0, 2)]))
        items.add(uCheck(PlayerItem.RING, getString(R.string.DeatewRing), playerRing))
        items.add(uCheck(PlayerItem.CENTER, getString(R.string.DeatewCenterTitle), playerCenterTitle))
        items.add(uCheck(PlayerItem.AUTHOR, getString(R.string.DeatewShowAuthor), playerShowAuthor))
        items.add(uCheck(PlayerItem.REPEAT, getString(R.string.DeatewShowRepeat), playerShowRepeat))
        items.add(uCheck(PlayerItem.GLOW, getString(R.string.DeatewNeonPlayer), neonPlayer))
        items.add(uCheck(PlayerItem.MINI, getString(R.string.DeatewMiniNeon), miniPlayerNeon))
        items.add(UItem.asShadow(getString(R.string.DeatewPlayerInfo)))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > PlayerItem.entries.size) return
        when (PlayerItem.entries[item.id - 1]) {
            PlayerItem.PRESET -> showListDialog(item, presets(), getString(R.string.DeatewPreset), -1) {
                applyPreset(it)
                redraw()
            }
            PlayerItem.COVER -> showListDialog(item, covers(), getString(R.string.DeatewCover), playerCover.coerceIn(0, 2)) {
                playerCover = it
                redraw()
            }
            PlayerItem.RING -> {
                toggleBooleanSettingAndRefresh(item) { playerRing = it }
                preview?.invalidate()
            }
            PlayerItem.CENTER -> {
                toggleBooleanSettingAndRefresh(item) { playerCenterTitle = it }
                preview?.invalidate()
            }
            PlayerItem.AUTHOR -> {
                toggleBooleanSettingAndRefresh(item) { playerShowAuthor = it }
                preview?.invalidate()
            }
            PlayerItem.REPEAT -> {
                toggleBooleanSettingAndRefresh(item) { playerShowRepeat = it }
                preview?.invalidate()
            }
            PlayerItem.GLOW -> {
                toggleBooleanSettingAndRefresh(item) { neonPlayer = it }
                preview?.invalidate()
            }
            PlayerItem.MINI -> {
                toggleBooleanSettingAndRefresh(item) { miniPlayerNeon = it }
                preview?.invalidate()
            }
        }
    }
}
