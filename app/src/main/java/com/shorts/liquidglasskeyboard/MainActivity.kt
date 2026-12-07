package com.shorts.liquidglasskeyboard

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val themeList = findViewById<ListView>(R.id.themeList)
        val modeList = findViewById<ListView>(R.id.modeList)
        val enableBtn = findViewById<Button>(R.id.enableButton)
        val switchBtn = findViewById<Button>(R.id.switchButton)

        val themes = KeyboardTheme.values()
        themeList.adapter = ArrayAdapter(
            this, android.R.layout.simple_list_item_single_choice,
            themes.map { it.label })
        themeList.choiceMode = ListView.CHOICE_MODE_SINGLE
        themeList.setItemChecked(themes.indexOf(ThemeManager.getTheme(this)), true)
        themeList.setOnItemClickListener { _, _, position, _ ->
            ThemeManager.setTheme(this, themes[position])
        }

        val modes = AppearanceMode.values()
        modeList.adapter = ArrayAdapter(
            this, android.R.layout.simple_list_item_single_choice,
            modes.map { it.label })
        modeList.choiceMode = ListView.CHOICE_MODE_SINGLE
        modeList.setItemChecked(modes.indexOf(ThemeManager.getMode(this)), true)
        modeList.setOnItemClickListener { _, _, position, _ ->
            ThemeManager.setMode(this, modes[position])
        }

        enableBtn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        switchBtn.setOnClickListener {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }
    }
}
