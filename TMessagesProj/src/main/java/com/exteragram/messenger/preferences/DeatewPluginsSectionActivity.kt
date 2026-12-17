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
import com.exteragram.messenger.plugins.ui.DeatewPluginsActivity
import com.exteragram.messenger.plugins.ui.PluginsActivity
import com.exteragram.messenger.plugins.PluginsController
import java.util.ArrayList
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter

class DeatewPluginsSectionActivity : BasePreferencesActivity() {

    enum class PluginItem {
        PLUGINS_LIST,
        PLUGINS_ENGINE,
        SAFE_MODE,
        STATIC_ANALYSIS,
        UNKNOWN_SOURCES;

        val id: Int = ordinal + 1
    }

    override fun getTitle(): String = getString(R.string.DeatewPlugins)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader(getString(R.string.DeatewPlugins)))
        items.add(uButton(PluginItem.PLUGINS_LIST, getString(R.string.DeatewPlugins), icon = R.drawable.msg_plugins, linkAlias = "deatewPlugins"))
        items.add(uButton(PluginItem.PLUGINS_ENGINE, getString(R.string.DeatewPluginsEngine), icon = R.drawable.msg_settings, linkAlias = "deatewPluginsEngine"))
        items.add(UItem.asHeader(getString(R.string.DeatewPluginSecurity)))
        items.add(uCheck(PluginItem.SAFE_MODE, getString(R.string.DeatewSafeMode), pluginsSafeMode, getString(R.string.DeatewSafeInfo), linkAlias = "pluginsSafeMode"))
        items.add(uCheck(PluginItem.STATIC_ANALYSIS, getString(R.string.DeatewStaticAnalysis), pluginsStaticAnalysis, getString(R.string.DeatewStaticAnalysisInfo), linkAlias = "pluginsStaticAnalysis"))
        items.add(uCheck(PluginItem.UNKNOWN_SOURCES, getString(R.string.DeatewUnknownSources), pluginsUnknownSources, getString(R.string.DeatewUnknownSourcesInfo), linkAlias = "pluginsUnknownSources"))
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > PluginItem.entries.size) return
        when (PluginItem.entries[item.id - 1]) {
            PluginItem.PLUGINS_LIST -> presentFragment(PluginsActivity())
            PluginItem.PLUGINS_ENGINE -> presentFragment(DeatewPluginsActivity())
            PluginItem.SAFE_MODE -> toggleBooleanSettingAndRefresh(item) {
                pluginsSafeMode = it
                PluginsController.getInstance().restart()
            }
            PluginItem.STATIC_ANALYSIS -> toggleBooleanSettingAndRefresh(item) {
                pluginsStaticAnalysis = it
                PluginsController.getInstance().restart()
            }
            PluginItem.UNKNOWN_SOURCES -> toggleBooleanSettingAndRefresh(item) {
                pluginsUnknownSources = it
                PluginsController.getInstance().restart()
            }
        }
    }
}
