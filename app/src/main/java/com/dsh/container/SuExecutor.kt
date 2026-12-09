package com.dsh.container

import java.io.BufferedReader
import java.io.InputStreamReader

/** KernelSU 的 su 执行器：Runtime.exec("su", "-c", cmd)，su 二进制在 PATH */
object SuExecutor {

    /**
     * 执行 su -c <cmd>，合并 stdout+stderr 输出。
     * 调用方应在后台线程调用。
     */
    fun exec(cmd: String): String {
        return try {
            val pb = ProcessBuilder(arrayOf("su", "-c", cmd))
            pb.redirectErrorStream(true) // stderr 并入 stdout，避免阻塞
            val proc = pb.start()
            val reader = BufferedReader(InputStreamReader(proc.inputStream))
            val sb = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                sb.append(line).append('\n')
            }
            // 等待执行结束（最长 15 秒）
            proc.waitFor(15, java.util.concurrent.TimeUnit.SECONDS)
            sb.toString().trim()
        } catch (e: Exception) {
            "su 执行失败: ${e.message}"
        }
    }
}
