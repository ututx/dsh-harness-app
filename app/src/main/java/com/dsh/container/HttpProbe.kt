package com.dsh.container

import java.net.HttpURLConnection
import java.net.URL

/** HttpURLConnection 探测容器 webui 是否在线（2 秒超时） */
object HttpProbe {

    fun probe(url: String): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(url).openConnection() as HttpURLConnection)
            conn.connectTimeout = 2000
            conn.readTimeout = 2000
            conn.requestMethod = "GET"
            conn.connect()
            conn.responseCode in 200..399
        } catch (e: Exception) {
            false
        } finally {
            conn?.disconnect()
        }
    }
}
