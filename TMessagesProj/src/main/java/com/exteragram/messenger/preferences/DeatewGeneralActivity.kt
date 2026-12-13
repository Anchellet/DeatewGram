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
import com.exteragram.messenger.utils.text.ZalgoFilter
import java.util.ArrayList
import org.telegram.messenger.LocaleController
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.messenger.UserConfig
import org.telegram.tgnet.ConnectionsManager
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter

class DeatewGeneralActivity : BasePreferencesActivity() {

    enum class BasicItem {
        DISABLE_NUMBER_ROUNDING,
        FORMAT_TIME_WITH_SECONDS,
        IN_APP_VIBRATION,
        FILTER_ZALGO,
        UPLOAD_SPEED,
        PREFER_IPV6,
        DNS_RESOLVER,
        DOWNLOAD_SPEED;

        val id: Int = ordinal + 1
    }

    override fun getTitle(): String = getString(R.string.General)

    private fun dnsNames(): Array<CharSequence> = arrayOf("Google", "Cloudflare", getString(R.string.DeatewDnsSystem))

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader(getString(R.string.General)))
        items.add(uCheck(BasicItem.DISABLE_NUMBER_ROUNDING, getString(R.string.DisableNumberRounding), disableNumberRounding, "1.23K -> 1,234", linkAlias = "disableNumberRounding", multiline = false))
        items.add(uCheck(BasicItem.FORMAT_TIME_WITH_SECONDS, getString(R.string.FormatTimeWithSeconds), formatTimeWithSeconds, "12:34 -> 12:34:56", linkAlias = "formatTimeWithSeconds", multiline = false))
        items.add(uCheck(BasicItem.IN_APP_VIBRATION, getString(R.string.InAppVibration), inAppVibration, linkAlias = "inAppVibration"))
        items.add(uCheck(BasicItem.FILTER_ZALGO, getString(R.string.FilterZalgo), filterZalgo, linkAlias = "filterZalgo"))
        items.add(UItem.asShadow(LocaleController.formatString(R.string.FilterZalgoInfo, ZalgoFilter.filter("Z̷͍͌ā̸̜l̸̞̂g̷͍̝o̶̩̓"))))
        items.add(UItem.asHeader(getString(R.string.DeatewNetwork)))
        items.add(UItem.asSlideView(
            BasicItem.DOWNLOAD_SPEED.id,
            arrayOf(getString(R.string.BlurOff), getString(R.string.SpeedFast), getString(R.string.Ultra)),
            downloadSpeedBoost
        ) { downloadSpeedBoost = it }.setLinkAlias("downloadSpeedBoost", this))
        items.add(uCheck(BasicItem.UPLOAD_SPEED, getString(R.string.UploadSpeedBoost), uploadSpeedBoost, linkAlias = "uploadSpeedBoost"))
        items.add(uCheck(BasicItem.PREFER_IPV6, getString(R.string.DeatewIpv6), preferIpv6, getString(R.string.DeatewIpv6Info), linkAlias = "preferIpv6"))
        items.add(uButton(BasicItem.DNS_RESOLVER, getString(R.string.DeatewDns), value = dnsNames()[dnsResolver.coerceIn(0, 2)], linkAlias = "dnsResolver"))
        items.add(UItem.asShadow(getString(R.string.SpeedBoostInfo)))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > BasicItem.entries.size) return
        when (BasicItem.entries[item.id - 1]) {
            BasicItem.DISABLE_NUMBER_ROUNDING -> toggleBooleanSettingAndRefresh(item) { disableNumberRounding = it }
            BasicItem.FORMAT_TIME_WITH_SECONDS -> {
                toggleBooleanSettingAndRefresh(item) { formatTimeWithSeconds = it }
                LocaleController.getInstance().recreateFormatters()
                parentLayout.rebuildFragments(0)
            }
            BasicItem.IN_APP_VIBRATION -> toggleBooleanSettingAndRefresh(item) { inAppVibration = it }
            BasicItem.FILTER_ZALGO -> toggleBooleanSettingAndRefresh(item) { filterZalgo = it }
            BasicItem.UPLOAD_SPEED -> toggleBooleanSettingAndRefresh(item) { uploadSpeedBoost = it }
            BasicItem.PREFER_IPV6 -> toggleBooleanSettingAndRefresh(item) {
                preferIpv6 = it
                for (account in 0 until UserConfig.MAX_ACCOUNT_COUNT) {
                    if (UserConfig.getInstance(account).isClientActivated) ConnectionsManager.getInstance(account).checkConnection()
                }
            }
            BasicItem.DNS_RESOLVER -> showListDialog(item, dnsNames(), getString(R.string.DeatewDns), dnsResolver.coerceIn(0, 2)) { dnsResolver = it }
            BasicItem.DOWNLOAD_SPEED -> Unit // handled by the slider itself
        }
    }
}
