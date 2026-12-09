package com.dsh.container

/** KernelSU 模块目录：/data/adb/modules/dsh-container/，脚本均为绝对路径 */
object ModuleScripts {

    private const val START = "sh /data/adb/modules/dsh-container/bin/start.sh"
    private const val STOP = "sh /data/adb/modules/dsh-container/bin/stop.sh"

    fun start() = START
    fun stop() = STOP
    fun restart() = "$STOP && $START"
}
