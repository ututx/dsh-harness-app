package com.dsh.container

import android.content.Context
import android.content.SharedPreferences

/** SharedPreferences 封装：webui 地址 + 开机自启开关 */
object Prefs {

    private const val NAME = "dsh_prefs"
    const val KEY_URL = "webui_url"
    const val KEY_BOOT = "boot_autostart"

    const val DEFAULT_URL = "http://127.0.0.1:3080/"

    fun get(context: Context): SharedPreferences =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun webUrl(context: Context): String =
        get(context).getString(KEY_URL, DEFAULT_URL) ?: DEFAULT_URL

    fun bootStart(context: Context): Boolean =
        get(context).getBoolean(KEY_BOOT, false)

    fun save(context: Context, url: String, boot: Boolean) {
        get(context).edit()
            .putString(KEY_URL, url)
            .putBoolean(KEY_BOOT, boot)
            .apply()
    }
}
