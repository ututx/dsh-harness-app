package com.dsh.container

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import android.widget.Toast

/** 设置：webui 地址（默认 http://127.0.0.1:3080/）+ 开机自启开关 */
class SettingsActivity : Activity() {

    private lateinit var etUrl: EditText
    private lateinit var swBoot: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        etUrl = findViewById(R.id.etWebUrl)
        swBoot = findViewById(R.id.swBootStart)

        etUrl.setText(Prefs.webUrl(this))
        swBoot.isChecked = Prefs.bootStart(this)

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val url = etUrl.text.toString().trim()
                .ifEmpty { Prefs.DEFAULT_URL }
                .let { if (it.endsWith("/")) it else "$it/" }
            Prefs.save(this, url, swBoot.isChecked)
            Toast.makeText(this, "已保存", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
