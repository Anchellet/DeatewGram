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
import com.exteragram.messenger.preferences.appearance.AppearancePreferencesActivity
import com.exteragram.messenger.preferences.components.NeonPreviewView
import com.exteragram.messenger.preferences.appearance.components.FabShapeCell
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.INavigationLayout.REBUILD_FLAG_REBUILD_LAST
import org.telegram.messenger.NotificationCenter
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class DeatewLookActivity : BasePreferencesActivity() {

    enum class LookItem {
        USE_SYSTEM_FONTS,
        MD3_STYLES,
        NEW_LOADING_STYLE,
        NEW_SLIDER_STYLE,
        NEW_SWITCH_STYLE,
        NEW_CHAT_HEADER_STYLE,
        NEW_NAVIGATION_BAR_STYLE,
        NEW_FAB_STYLE,
        NEW_PROFILE_ACTIONS_STYLE,
        NEW_PLAYER_STYLE,
        NEON_DESIGN,
        NEON_BUBBLES,
        NEON_SWITCHES,
        NEON_SECTIONS,
        PLAYER_VIEW,
        NEON_COLOR,
        NEON_SPLASH,
        FULL_PLAYER,
        NEON_ICONS,
        GOOEY_AVATAR,
        CUSTOM_THEMES,
        SECTION_RADIUS,
        SEPARATED_HEADERS,
        APP_THEME,
        LIVE_TYPING,
        LIVE_SEND,
        LIVE_BREATH,
        AVATAR_RING,
        NEON_TABS,
        NEON_WAVE,
        HOLO,
        APPEARANCE,
        NEON_GLOW,
        NEON_WIDTH,
        NEON_SWAP,
        THEME_SCHEDULE;

        val id: Int = ordinal + 1
    }

    private var fabShapeCell: FabShapeCell? = null

    private val md3Styles =
        SwitchGroup(this, LookItem.MD3_STYLES, R.string.MaterialDesign3).apply {
            onChanged { parentLayout.rebuildFragments(0) }
            add(LookItem.NEW_LOADING_STYLE, R.string.NewLoadingStyle, ::newLoadingStyle)
            add(LookItem.NEW_SLIDER_STYLE, R.string.NewSliderStyle, ::newSliderStyle)
            add(LookItem.NEW_SWITCH_STYLE, R.string.NewSwitchStyle, ::newSwitchStyle)
            add(LookItem.NEW_CHAT_HEADER_STYLE, R.string.ChatHeader, ::newChatHeaderStyle)
            add(LookItem.NEW_NAVIGATION_BAR_STYLE, R.string.BottomNavigationBarMode, ::newNavigationBarStyle)
            add(LookItem.NEW_FAB_STYLE, R.string.NewFabStyle, ::newFabStyle)
            add(LookItem.NEW_PROFILE_ACTIONS_STYLE, R.string.NewProfileActionsStyle, ::newProfileActionsStyle)
            add(LookItem.NEW_PLAYER_STYLE, R.string.NewPlayerStyle, ::newPlayerStyle)
        }

    private val neonDesign =
        SwitchGroup(this, LookItem.NEON_DESIGN, R.string.DeatewNeonDesign, linkAlias = "neonDesign").apply {
            onChanged(this@DeatewLookActivity::redraw)
            add(LookItem.NEON_BUBBLES, R.string.DeatewNeonBubbles, ::neonBubbles)
            add(LookItem.NEON_SWITCHES, R.string.DeatewNeonSwitches, ::neonSwitches)
            add(LookItem.NEON_SECTIONS, R.string.DeatewNeonSections, ::neonSections)
        }

    private fun themeList(): List<Theme.ThemeInfo> = Theme.themes.filter { it.assetName != null || it.pathToFile == null }

    private var neonPreview: NeonPreviewView? = null

    private fun redraw() {
        Theme.applyCommonTheme()
        listView.invalidateViews()
        listView.invalidate()
        parentLayout.rebuildFragments(0)
    }

    private fun colorNames(): Array<CharSequence> = arrayOf(
        getString(R.string.DeatewColorViolet),
        getString(R.string.DeatewColorPink),
        getString(R.string.DeatewColorGreen),
        getString(R.string.DeatewColorBlue),
        getString(R.string.DeatewColorRed),
        getString(R.string.DeatewColorGold),
        getString(R.string.DeatewColorWhite)
    )

    private fun glowNames(): Array<CharSequence> = arrayOf(
        getString(R.string.DeatewGlowOff),
        getString(R.string.DeatewGlowSoft),
        getString(R.string.DeatewGlowNormal),
        getString(R.string.DeatewGlowStrong)
    )

    private fun widthNames(): Array<CharSequence> = arrayOf(
        getString(R.string.DeatewWidthThin),
        getString(R.string.DeatewWidthMedium),
        getString(R.string.DeatewWidthThick)
    )

    private fun scheduleNames(): Array<CharSequence> = arrayOf(
        getString(R.string.DeatewScheduleOff),
        getString(R.string.DeatewScheduleEvening),
        getString(R.string.DeatewScheduleLate)
    )

    override fun createView(context: Context): View {
        neonPreview = NeonPreviewView(context)
        fabShapeCell = object : FabShapeCell(context) {
            override fun rebuildFragments() = parentLayout.rebuildFragments(0)
        }
        return super.createView(context)
    }

    override fun getTitle(): String = getString(R.string.DeatewLook)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader(getString(R.string.DeatewAppTheme)))
        items.add(uButton(LookItem.APP_THEME, getString(R.string.DeatewAppTheme), value = Theme.getActiveTheme().name, linkAlias = "deatewAppTheme"))
        items.add(uButton(LookItem.THEME_SCHEDULE, getString(R.string.DeatewThemeSchedule), value = scheduleNames()[themeSchedule.coerceIn(0, 2)], subtext = getString(R.string.DeatewThemeScheduleInfo), linkAlias = "deatewThemeSchedule"))
        items.add(UItem.asShadow(getString(R.string.DeatewAppThemeInfo)))
        items.add(uButton(LookItem.APPEARANCE, getString(R.string.DeatewMoreLook), linkAlias = "deatewAppearance"))
        items.add(UItem.asShadow())
        items.add(UItem.asHeader(getString(R.string.Appearance)))
        fabShapeCell?.let { items.add(UItem.asCustom(it)) }
        items.add(uCheck(LookItem.USE_SYSTEM_FONTS, getString(R.string.UseSystemFonts), useSystemFonts))
        md3Styles.fill(items)
        neonPreview?.let { items.add(UItem.asCustom(it)) }
        neonDesign.fill(items)
        items.add(uButton(LookItem.PLAYER_VIEW, getString(R.string.DeatewPlayerView), linkAlias = "playerView"))
        items.add(uButton(LookItem.NEON_COLOR, getString(R.string.DeatewNeonColor), value = colorNames()[neonColor.coerceIn(0, 6)], linkAlias = "neonColor"))
        items.add(uButton(LookItem.NEON_GLOW, getString(R.string.DeatewNeonGlow), value = glowNames()[neonGlowLevel.coerceIn(0, 3)], linkAlias = "neonGlow"))
        items.add(uButton(LookItem.NEON_WIDTH, getString(R.string.DeatewNeonWidth), value = widthNames()[neonLineWidth.coerceIn(0, 2)], linkAlias = "neonWidth"))
        items.add(uCheck(LookItem.NEON_SWAP, getString(R.string.DeatewNeonSwap), neonSwapColors, linkAlias = "neonSwap"))
        items.add(UItem.asShadow())
        items.add(UItem.asHeader(getString(R.string.DeatewLiveNeon)))
        items.add(uCheck(LookItem.LIVE_TYPING, getString(R.string.DeatewLiveTyping), neonPulseOnTyping, linkAlias = "neonLiveTyping"))
        items.add(uCheck(LookItem.LIVE_SEND, getString(R.string.DeatewLiveSend), neonFlashOnSend, linkAlias = "neonLiveSend"))
        items.add(uCheck(LookItem.LIVE_BREATH, getString(R.string.DeatewLiveBreath), neonBreathing, linkAlias = "neonBreathing"))
        items.add(uCheck(LookItem.AVATAR_RING, getString(R.string.DeatewAvatarRing), neonAvatarRing, linkAlias = "neonAvatarRing"))
        items.add(uCheck(LookItem.NEON_TABS, getString(R.string.DeatewNeonTabs), neonTabs, linkAlias = "neonTabs"))
        items.add(uCheck(LookItem.NEON_WAVE, getString(R.string.DeatewNeonWave), neonWaveform, linkAlias = "neonWaveform"))
        items.add(uCheck(LookItem.HOLO, getString(R.string.DeatewHolo), holographicMessages, linkAlias = "holographicMessages"))
        items.add(UItem.asShadow(getString(R.string.DeatewLiveNeonInfo)))
        items.add(uCheck(LookItem.NEON_SPLASH, getString(R.string.DeatewSplash), neonSplash, linkAlias = "neonSplash"))
        items.add(uCheck(LookItem.FULL_PLAYER, getString(R.string.DeatewFullPlayer), fullPlayer, linkAlias = "fullPlayer"))
        items.add(uCheck(LookItem.NEON_ICONS, getString(R.string.DeatewNeonIcons), neonIcons, linkAlias = "neonIcons"))
        items.add(uCheck(LookItem.GOOEY_AVATAR, getString(R.string.GooeyAvatarAnimation), gooeyAvatarAnimation))
        items.add(uCheck(LookItem.CUSTOM_THEMES, getString(R.string.CustomChatThemes), customThemes))
        items.add(UItem.asShadow(getString(R.string.CustomChatThemesInfo)))

        items.add(UItem.asHeader(getString(R.string.Sections)))
        val radius = UItem.asIntSlideView(1, 0, getSectionRadiusDp(), SECTION_RADIUS_MAX_DP, { value ->
            when (value) {
                0 -> getString(R.string.BlurOff)
                SECTION_RADIUS_MAX_DP -> getString(R.string.PredictiveBackMax)
                else -> "$value dp"
            }
        }) { value ->
            sectionRadius = value.toFloat()
            listView.setSections()
            redraw()
        }
        radius.id = LookItem.SECTION_RADIUS.id
        radius.text = getString(R.string.Sections)
        items.add(radius)
        val headers = uCheck(LookItem.SEPARATED_HEADERS, getString(R.string.SeparateHeaders), sectionsSeparatedHeaders)
        headers.setEnabled(dividerStyle != DividerStyle.SEGMENTS)
        items.add(headers)
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > LookItem.entries.size) return
        when (LookItem.entries[item.id - 1]) {
            LookItem.MD3_STYLES, LookItem.NEW_LOADING_STYLE, LookItem.NEW_SLIDER_STYLE, LookItem.NEW_SWITCH_STYLE, LookItem.NEW_CHAT_HEADER_STYLE, LookItem.NEW_NAVIGATION_BAR_STYLE, LookItem.NEW_FAB_STYLE, LookItem.NEW_PROFILE_ACTIONS_STYLE, LookItem.NEW_PLAYER_STYLE -> md3Styles.onClick(item)
            LookItem.NEON_DESIGN, LookItem.NEON_BUBBLES, LookItem.NEON_SWITCHES, LookItem.NEON_SECTIONS -> neonDesign.onClick(item)
            LookItem.USE_SYSTEM_FONTS -> {
                toggleBooleanSettingAndRefresh(item) { useSystemFonts = it }
                AndroidUtilities.clearTypefaceCache()
                parentLayout.rebuildFragments(REBUILD_FLAG_REBUILD_LAST)
            }
            LookItem.PLAYER_VIEW -> presentFragment(DeatewPlayerActivity())
            LookItem.NEON_COLOR -> showListDialog(item, colorNames(), getString(R.string.DeatewNeonColor), neonColor.coerceIn(0, 6)) {
                neonColor = it
                redraw()
            }
            LookItem.LIVE_TYPING -> toggleBooleanSettingAndRefresh(item) { neonPulseOnTyping = it }
            LookItem.LIVE_SEND -> toggleBooleanSettingAndRefresh(item) { neonFlashOnSend = it }
            LookItem.LIVE_BREATH -> toggleBooleanSettingAndRefresh(item) { neonBreathing = it }
            LookItem.AVATAR_RING -> toggleBooleanSettingAndRefresh(item) { neonAvatarRing = it }
            LookItem.NEON_TABS -> toggleBooleanSettingAndRefresh(item) { neonTabs = it }
            LookItem.NEON_WAVE -> toggleBooleanSettingAndRefresh(item) { neonWaveform = it }
            LookItem.HOLO -> toggleBooleanSettingAndRefresh(item) { holographicMessages = it }
            LookItem.APP_THEME -> {
                val themes = themeList()
                val current = themes.indexOf(Theme.getActiveTheme()).coerceAtLeast(0)
                showListDialog(item, themes.map { it.name as CharSequence }.toTypedArray(), getString(R.string.DeatewAppTheme), current) {
                    NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.needSetDayNightTheme, themes[it], false, null, -1)
                    listView.adapter.update(true)
                }
            }
            LookItem.THEME_SCHEDULE -> showListDialog(item, scheduleNames(), getString(R.string.DeatewThemeSchedule), themeSchedule.coerceIn(0, 2)) {
                themeSchedule = it
                val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                val night = when (it) {
                    1 -> hour >= 20 || hour < 7
                    2 -> hour >= 22 || hour < 8
                    else -> Theme.isCurrentThemeNight()
                }
                if (it != 0) Theme.applyDayNightThemeMaybe(night)
                listView.adapter.update(true)
            }
            LookItem.APPEARANCE -> presentFragment(AppearancePreferencesActivity())
            LookItem.NEON_GLOW -> showListDialog(item, glowNames(), getString(R.string.DeatewNeonGlow), neonGlowLevel.coerceIn(0, 3)) {
                neonGlowLevel = it
                redraw()
            }
            LookItem.NEON_WIDTH -> showListDialog(item, widthNames(), getString(R.string.DeatewNeonWidth), neonLineWidth.coerceIn(0, 2)) {
                neonLineWidth = it
                redraw()
            }
            LookItem.NEON_SWAP -> {
                toggleBooleanSettingAndRefresh(item) { neonSwapColors = it }
                redraw()
            }
            LookItem.FULL_PLAYER -> toggleBooleanSettingAndRefresh(item) { fullPlayer = it }
            LookItem.NEON_ICONS -> toggleBooleanSettingAndRefresh(item) { neonIcons = it }
            LookItem.NEON_SPLASH -> toggleBooleanSettingAndRefresh(item) { neonSplash = it }
            LookItem.GOOEY_AVATAR -> toggleBooleanSettingAndRefresh(item) { gooeyAvatarAnimation = it }
            LookItem.CUSTOM_THEMES -> toggleBooleanSettingAndRefresh(item) { customThemes = it }
            LookItem.SEPARATED_HEADERS -> {
                if (dividerStyle == DividerStyle.SEGMENTS) return
                toggleBooleanSettingAndRefresh(item) { sectionsSeparatedHeaders = it }
                listView.invalidateItemDecorations()
            }
            LookItem.SECTION_RADIUS -> Unit // handled by the slider
        }
    }
}
