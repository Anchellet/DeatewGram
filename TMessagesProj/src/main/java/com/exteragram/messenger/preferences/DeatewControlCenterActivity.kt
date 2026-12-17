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
import com.exteragram.messenger.backup.PreferencesUtils
import com.exteragram.messenger.debug.FreezeMonitor
import com.exteragram.messenger.debug.HeapMonitor
import com.exteragram.messenger.debug.LoadMonitor
import com.exteragram.messenger.debug.freezeMonitorEnabled
import com.exteragram.messenger.debug.heapMonitorEnabled
import com.exteragram.messenger.debug.loadMonitorEnabled
import com.exteragram.messenger.utils.addIf
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.CacheControlActivity
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.io.File
import java.util.ArrayList

class DeatewControlCenterActivity : BasePreferencesActivity() {

    enum class ControlItem {
        PROFILE,
        DATA_SAVER,
        GOOEY_AVATAR,
        HIDE_ARCHIVE,
        ARCHIVE_ON_PULL,
        DISABLE_UNARCHIVE_SWIPE,
        BACKUP_EXPORT,
        HEAP_MONITOR,
        LOAD_MONITOR,
        FREEZE_MONITOR,
        MEMORY,
        CACHE,
        CACHE_CLEAR,
        MEDIA_MANAGER
    }

    private fun profileNames(): Array<CharSequence> = arrayOf(
        getString(R.string.DeatewProfileCustom),
        getString(R.string.DeatewProfileLight),
        getString(R.string.DeatewProfileBalanced),
        getString(R.string.DeatewProfileFull)
    )

    private fun applyProfile(profile: Int) {
        deatewControlProfile = profile.coerceIn(0, 3)
        when (deatewControlProfile) {
            1 -> {
                downloadSpeedBoost = 0
                uploadSpeedBoost = false
                gooeyAvatarAnimation = false
                neonBubbles = false
                neonSwitches = false
                neonSections = false
                newLoadingStyle = false
                newSliderStyle = false
                newSwitchStyle = false
                playerRhythmBackground = false
                playerParticles = false
                playerMotionCovers = false
                transitionAnimation = TransitionAnimation.DEFAULT
            }
            2 -> {
                downloadSpeedBoost = 1
                uploadSpeedBoost = false
                gooeyAvatarAnimation = true
                neonBubbles = true
                neonSwitches = false
                neonSections = true
                newLoadingStyle = true
                newSliderStyle = true
                newSwitchStyle = true
                playerRhythmBackground = true
                playerParticles = false
                playerMotionCovers = true
                transitionAnimation = TransitionAnimation.SPRING
            }
            3 -> {
                downloadSpeedBoost = 2
                uploadSpeedBoost = true
                gooeyAvatarAnimation = true
                neonBubbles = true
                neonSwitches = true
                neonSections = true
                newLoadingStyle = true
                newSliderStyle = true
                newSwitchStyle = true
                playerRhythmBackground = true
                playerParticles = true
                playerMotionCovers = true
                transitionAnimation = TransitionAnimation.SPRING
            }
        }
        Theme.applyCommonTheme()
        parentLayout?.rebuildFragments(0)
        listView.adapter.update(true)
    }

    override fun getTitle(): String = getString(R.string.DeatewControlCenter)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        val profiles = profileNames()
        items.add(UItem.asHeader(getString(R.string.DeatewProfiles)))
        items.add(uButton(
            ControlItem.PROFILE,
            getString(R.string.DeatewActiveProfile),
            R.drawable.msg_settings,
            value = profiles[deatewControlProfile.coerceIn(0, 3)],
            subtext = getString(R.string.DeatewProfilesInfo),
            linkAlias = "deatewControlProfile"
        ))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader(getString(R.string.DeatewPerformance)))
        items.add(uCheck(ControlItem.DATA_SAVER, getString(R.string.DeatewDataSaver), downloadSpeedBoost == 0 && !uploadSpeedBoost, getString(R.string.DeatewDataSaverInfo), linkAlias = "deatewDataSaver"))
        items.add(uCheck(ControlItem.GOOEY_AVATAR, getString(R.string.GooeyAvatarAnimation), gooeyAvatarAnimation, linkAlias = "gooeyAvatarAnimation"))
        items.add(uCheck(ControlItem.HEAP_MONITOR, getString(R.string.DeatewHeapMonitor), heapMonitorEnabled, getString(R.string.DeatewHeapMonitorInfo), linkAlias = "heapMonitorEnabled"))
        items.add(uCheck(ControlItem.LOAD_MONITOR, getString(R.string.DeatewLoadMonitor), loadMonitorEnabled, getString(R.string.DeatewLoadMonitorInfo), linkAlias = "loadMonitorEnabled"))
        items.add(uCheck(ControlItem.FREEZE_MONITOR, getString(R.string.DeatewFreezeMonitor), freezeMonitorEnabled, getString(R.string.DeatewFreezeMonitorInfo), linkAlias = "freezeMonitorEnabled"))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader(getString(R.string.MainTabsChats)))
        items.add(uCheck(ControlItem.HIDE_ARCHIVE, getString(R.string.HideArchiveFolder), hideArchiveFolder, linkAlias = "hideArchiveFolder"))
        items.addIf(!hideArchiveFolder, uCheck(ControlItem.ARCHIVE_ON_PULL, getString(R.string.ArchiveOnPull), archiveOnPull, linkAlias = "archiveOnPull"))
        items.add(uCheck(ControlItem.DISABLE_UNARCHIVE_SWIPE, getString(R.string.DisableUnarchiveSwipe), disableUnarchiveSwipe, getString(R.string.DisableUnarchiveSwipeInfo), linkAlias = "disableUnarchiveSwipe"))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader(getString(R.string.DeatewBackupAndDiagnostics)))
        items.add(uButton(ControlItem.BACKUP_EXPORT, getString(R.string.ExportSettings), R.drawable.msg_share, subtext = getString(R.string.DeatewBackupExportInfo), linkAlias = "exportSettings"))
        items.add(uButton(ControlItem.MEDIA_MANAGER, getString(R.string.DeatewMediaManager), R.drawable.msg_media, subtext = getString(R.string.DeatewMediaManagerInfo), linkAlias = "deatewMediaManager"))
        items.add(uButton(ControlItem.MEMORY, getString(R.string.DeatewMemoryUsage), value = memoryUsage(), linkAlias = "deatewMemoryUsage"))
        items.add(uButton(ControlItem.CACHE, getString(R.string.DeatewCacheSize), value = AndroidUtilities.formatFileSize(cacheSize()), linkAlias = "deatewCacheSize"))
        items.add(uButton(ControlItem.CACHE_CLEAR, getString(R.string.DeatewClearCache), R.drawable.msg_delete, red = true, linkAlias = "deatewClearCache"))
        items.add(UItem.asShadow(getString(R.string.DeatewDiagnosticsInfo)))
    }

    private fun memoryUsage(): String {
        val runtime = Runtime.getRuntime()
        val used = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
        val max = runtime.maxMemory() / (1024 * 1024)
        return "$used / $max MB"
    }

    private fun cacheSize(): Long {
        return listOfNotNull(parentActivity?.cacheDir, parentActivity?.externalCacheDir).fold(0L) { total, dir ->
            total + directorySize(dir)
        }
    }

    private fun directorySize(file: File): Long {
        if (!file.exists()) return 0
        if (file.isFile) return file.length()
        var size = 0L
        file.listFiles()?.forEach { size += directorySize(it) }
        return size
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > ControlItem.entries.size) return
        when (ControlItem.entries[item.id - 1]) {
            ControlItem.PROFILE -> showListDialog(item, profileNames(), getString(R.string.DeatewActiveProfile), deatewControlProfile.coerceIn(0, 3)) { applyProfile(it) }
            ControlItem.DATA_SAVER -> toggleBooleanSettingAndRefresh(item) { enabled ->
                downloadSpeedBoost = if (enabled) 0 else 1
                uploadSpeedBoost = !enabled
                deatewControlProfile = 0
                parentLayout?.rebuildFragments(0)
            }
            ControlItem.GOOEY_AVATAR -> toggleBooleanSettingAndRefresh(item) {
                gooeyAvatarAnimation = it
                deatewControlProfile = 0
                parentLayout?.rebuildFragments(0)
            }
            ControlItem.HIDE_ARCHIVE -> toggleBooleanSettingAndRefresh(item) {
                hideArchiveFolder = it
                org.telegram.messenger.MessagesController.getInstance(currentAccount).checkArchiveFolder()
            }
            ControlItem.ARCHIVE_ON_PULL -> toggleBooleanSettingAndRefresh(item) { archiveOnPull = it }
            ControlItem.DISABLE_UNARCHIVE_SWIPE -> toggleBooleanSettingAndRefresh(item) { disableUnarchiveSwipe = it }
            ControlItem.BACKUP_EXPORT -> PreferencesUtils.getInstance().exportSettings(this)
            ControlItem.MEDIA_MANAGER -> presentFragment(CacheControlActivity())
            ControlItem.HEAP_MONITOR -> toggleBooleanSettingAndRefresh(item) { HeapMonitor.setEnabled(it) }
            ControlItem.LOAD_MONITOR -> toggleBooleanSettingAndRefresh(item) { LoadMonitor.setEnabled(it) }
            ControlItem.FREEZE_MONITOR -> toggleBooleanSettingAndRefresh(item) { FreezeMonitor.setEnabled(it) }
            ControlItem.MEMORY, ControlItem.CACHE -> listView.adapter.update(true)
            ControlItem.CACHE_CLEAR -> clearCache()
        }
    }

    private fun clearCache() {
        val dir = parentActivity?.cacheDir ?: return
        dir.listFiles()?.forEach { file ->
            if (file.isDirectory) file.deleteRecursively() else file.delete()
        }
        listView.adapter.update(true)
    }
}
