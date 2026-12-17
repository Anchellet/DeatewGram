/*

 This is the source code of exteraGram for Android.

 We do not and cannot prevent the use of our code,
 but be respectful and credit the original author.

 Copyright @exteraGram, 2022-2026

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.exteragram.messenger.plugins.ui

import android.view.View
import androidx.core.content.edit
import com.exteragram.messenger.plugins.PluginsController
import com.exteragram.messenger.plugins.PythonPluginsEngine
import com.exteragram.messenger.plugins.ui.components.UnknownSourcesBottomSheet
import com.exteragram.messenger.pluginsCompactView
import com.exteragram.messenger.pluginsDevMode
import com.exteragram.messenger.pluginsDisableArtOpts
import com.exteragram.messenger.pluginsEngine
import com.exteragram.messenger.pluginsSafeMode
import com.exteragram.messenger.pluginsStaticAnalysis
import com.exteragram.messenger.pluginsUnknownSources
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.R
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter

/**
 * DeatewGram "Plugin Engine" screen: the engine switches in one place.
 *
 * Every switch writes the same settings as the stock exteraGram screen, so both stay in sync.
 * "Unsafe mode" is a shortcut for two of those settings (static analysis off, unknown sources on);
 * it deliberately does not touch the sensitive-request confirmations, which keep their own
 * delayed-disable protection.
 */
class DeatewPluginsActivity : BasePreferencesActivity(),
    NotificationCenter.NotificationCenterDelegate {

    enum class Item {
        DEV_MODE,
        COMPACT_VIEW,
        COMPAT_MODE,
        SAFE_MODE,
        UNSAFE_MODE,
        SDK,
        JOURNAL;

        val id: Int = ordinal + 1
    }

    override fun getTitle(): String = getString(R.string.DeatewPluginsEngine)

    private fun isUnsafeMode(): Boolean = !pluginsStaticAnalysis && pluginsUnknownSources

    override fun onFragmentCreate(): Boolean {
        super.onFragmentCreate()
        NotificationCenter.getGlobalInstance()
            .addObserver(this, NotificationCenter.pluginsPySdkInfoChanged)
        PythonPluginsEngine.Updater.notifyWhenChangeStatus = true
        return true
    }

    override fun onFragmentDestroy() {
        super.onFragmentDestroy()
        NotificationCenter.getGlobalInstance()
            .removeObserver(this, NotificationCenter.pluginsPySdkInfoChanged)
        PythonPluginsEngine.Updater.notifyWhenChangeStatus = false
        if (PythonPluginsEngine.Updater.status == 2 || PythonPluginsEngine.Updater.status == 5) {
            PythonPluginsEngine.Updater.status = 0
        }
    }

    override fun didReceivedNotification(id: Int, account: Int, vararg args: Any?) {
        if (fragmentView == null || finishing) return
        if (id == NotificationCenter.pluginsPySdkInfoChanged) listView.adapter.update(true)
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader(getString(R.string.Settings)))
        items.add(
            uCheck(Item.DEV_MODE, getString(R.string.PluginsDevMode), pluginsDevMode, searchable = false, icon = R.drawable.msg_settings)
                .setEnabled(pluginsEngine && !pluginsSafeMode)
        )
        items.add(
            uCheck(Item.COMPACT_VIEW, getString(R.string.DeatewCompactView), pluginsCompactView, searchable = false, icon = R.drawable.msg_topics)
                .setEnabled(pluginsEngine)
        )
        items.add(
            uCheck(
                Item.COMPAT_MODE, getString(R.string.PluginsDisableArt), pluginsDisableArtOpts,
                subtext = getString(R.string.DeatewCompatInfo), searchable = false, icon = R.drawable.msg_link2
            ).setEnabled(pluginsEngine)
        )
        items.add(
            uCheck(Item.SAFE_MODE, getString(R.string.PluginsSafeMode), pluginsSafeMode, searchable = false, icon = R.drawable.msg_secret)
        )
        items.add(UItem.asShadow(getString(R.string.DeatewSafeInfo)))

        items.add(
            uCheck(
                Item.UNSAFE_MODE, getString(R.string.DeatewUnsafeMode), isUnsafeMode(),
                subtext = getString(R.string.DeatewUnsafeModeSub), searchable = false, icon = R.drawable.msg_warning
            ).setEnabled(pluginsEngine)
        )
        items.add(UItem.asShadow(getString(R.string.DeatewUnsafeInfo)))

        items.add(UItem.asHeader("Python SDK"))
        val sdkStatus = PythonPluginsEngine.Updater.status
        items.add(
            uButton(
                Item.SDK, "Python SDK", icon = R.drawable.msg_plugins,
                subtext = PythonPluginsEngine.Updater.getStateString(), searchable = false
            ).setEnabled(sdkStatus == 0 || sdkStatus == 2 || sdkStatus == 5)
        )
        items.add(UItem.asShadow(getString(R.string.DeatewSdkInfo)))

        items.add(UItem.asHeader(getString(R.string.DeatewPluginJournal)))
        val plugins = PluginsController.getInstance().plugins.values.sortedBy { it.getName().lowercase() }
        if (plugins.isEmpty()) {
            items.add(uButton(Item.JOURNAL, getString(R.string.DeatewPluginJournalEmpty), icon = R.drawable.msg_schedule, searchable = false))
        } else {
            plugins.forEachIndexed { index, plugin ->
                val status = when {
                    plugin.hasError() -> getString(R.string.DeatewPluginStatusError)
                    plugin.isNotResponding -> getString(R.string.DeatewPluginStatusFrozen)
                    plugin.isEnabled() -> getString(R.string.DeatewPluginStatusActive)
                    else -> getString(R.string.DeatewPluginStatusDisabled)
                }
                items.add(uButton(1000 + index, plugin.getName(), R.drawable.msg_plugins, value = status, searchable = false))
            }
        }
        items.add(UItem.asShadow(getString(R.string.DeatewPluginJournalInfo)))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (!item.enabled || item.id <= 0 || item.id > Item.entries.size) return
        when (Item.entries[item.id - 1]) {
            Item.DEV_MODE -> toggleBooleanSettingAndRefresh(item) { value ->
                pluginsDevMode = value
                PluginsController.getInstance().checkDevServers()
                BulletinFactory.of(this@DeatewPluginsActivity)
                    .createSimpleBulletin(
                        if (value) R.raw.contact_check else R.raw.error,
                        getString(if (value) R.string.PluginsDevServerLaunched else R.string.PluginsDevServerStopped),
                    )
                    .show()
            }

            Item.COMPACT_VIEW -> toggleBooleanSettingAndRefresh(item) { value ->
                pluginsCompactView = value
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.reloadInterface)
            }

            Item.COMPAT_MODE -> toggleBooleanSettingAndRefresh(item) { value ->
                pluginsDisableArtOpts = value
                PluginsController.applyArtOpts()
                showRestartBulletin()
            }

            Item.SAFE_MODE -> {
                val prefs = PluginsController.getInstance().preferences
                toggleBooleanSettingAndRefresh(item) { value ->
                    pluginsSafeMode = value
                    prefs.edit {
                        if (value) putString("crashed_plugin_id", "manual!") else remove("crashed_plugin_id")
                    }
                    PluginsController.getInstance().restart(value)
                }
            }

            Item.UNSAFE_MODE -> {
                if (isUnsafeMode()) {
                    pluginsStaticAnalysis = true
                    pluginsUnknownSources = false
                    listView.adapter.update(true)
                } else {
                    // same warning sheet the stock screen shows before unknown sources are allowed
                    UnknownSourcesBottomSheet(this) {
                        pluginsStaticAnalysis = false
                        pluginsUnknownSources = true
                        listView.adapter.update(true)
                    }.show()
                }
            }

            Item.SDK -> PythonPluginsEngine.Updater.checkUpdates(true, this)
        }
    }
}
