package com.dsh.container

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * 开机自启（备用通道）：模块 service.sh 为主，此 receiver 兜底。
 * 开机后若开关打开，则执行 start.sh。
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in listOf(
                Intent.ACTION_BOOT_COMPLETED,
                Intent.ACTION_LOCKED_BOOT_COMPLETED,
                "android.intent.action.QUICKBOOT_POWERON"
            )
        ) return

        if (!Prefs.bootStart(context)) return

        Thread {
            SuExecutor.exec(ModuleScripts.start())
        }.start()
    }
}
