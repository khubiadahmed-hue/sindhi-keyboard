package com.sindhi.keyboard

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.materialswitch.MaterialSwitch

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: KeyboardPrefs
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        prefs = KeyboardPrefs(this)
        applyAppNightMode(prefs.themeMode)
        super.onCreate(savedInstanceState)

        val dp = { v: Int -> (v * resources.displayMetrics.density).toInt() }

        val rootScroll = ScrollView(this).apply {
            isFillViewport = true
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(24))
        }

        val title = TextView(this).apply {
            text = "سنڌي ڪيبورڊ — Sindhi Keyboard"
            textSize = 22f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        container.addView(title)

        val subtitle = TextView(this).apply {
            text = "All 52 Sindhi alphabets on one screen • English & Sindhi/English numerals"
            textSize = 14f
            setPadding(0, dp(4), 0, dp(16))
        }
        container.addView(subtitle)

        statusText = TextView(this).apply {
            textSize = 14f
            setPadding(0, 0, 0, dp(12))
        }
        container.addView(statusText)

        // Setup Card
        val setupCard = MaterialCardView(this).apply {
            radius = dp(14).toFloat()
            cardElevation = dp(2).toFloat()
            setContentPadding(dp(16), dp(16), dp(16), dp(16))
        }
        val setupLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val btnEnable = MaterialButton(this).apply {
            text = "1. Enable Sindhi Keyboard (Settings)"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        }
        setupLayout.addView(btnEnable)

        val btnSelect = MaterialButton(this).apply {
            text = "2. Select Sindhi Keyboard"
            setOnClickListener {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        }
        val selectParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(8) }
        setupLayout.addView(btnSelect, selectParams)

        val testInput = EditText(this).apply {
            hint = "هتي لکي چيڪ ڪريو / Type here to test..."
            minLines = 2
        }
        val testParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(12) }
        setupLayout.addView(testInput, testParams)

        setupCard.addView(setupLayout)
        container.addView(setupCard)

        // Theme & Preferences Card
        val prefsCard = MaterialCardView(this).apply {
            radius = dp(14).toFloat()
            cardElevation = dp(2).toFloat()
            setContentPadding(dp(16), dp(16), dp(16), dp(16))
        }
        val prefsCardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(16) }

        val prefsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val themeLabel = TextView(this).apply {
            text = "Keyboard Theme"
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        prefsLayout.addView(themeLabel)

        val radioGroup = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
        }
        val rbSystem = RadioButton(this).apply { text = "Follow System"; id = 1001 }
        val rbLight = RadioButton(this).apply { text = "Light Theme"; id = 1002 }
        val rbDark = RadioButton(this).apply { text = "Dark Theme"; id = 1003 }
        radioGroup.addView(rbSystem)
        radioGroup.addView(rbLight)
        radioGroup.addView(rbDark)

        when (prefs.themeMode) {
            ThemeMode.SYSTEM -> radioGroup.check(rbSystem.id)
            ThemeMode.LIGHT -> radioGroup.check(rbLight.id)
            ThemeMode.DARK -> radioGroup.check(rbDark.id)
        }

        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            val mode = when (checkedId) {
                rbLight.id -> ThemeMode.LIGHT
                rbDark.id -> ThemeMode.DARK
                else -> ThemeMode.SYSTEM
            }
            prefs.themeMode = mode
            applyAppNightMode(mode)
        }
        prefsLayout.addView(radioGroup)

        val vibrateSwitch = MaterialSwitch(this).apply {
            text = "Vibration on keypress"
            isChecked = prefs.vibrateEnabled
            setOnCheckedChangeListener { _, isChecked ->
                prefs.vibrateEnabled = isChecked
            }
        }
        prefsLayout.addView(vibrateSwitch)

        val popupSwitch = MaterialSwitch(this).apply {
            text = "Key press popup preview"
            isChecked = prefs.popupEnabled
            setOnCheckedChangeListener { _, isChecked ->
                prefs.popupEnabled = isChecked
            }
        }
        prefsLayout.addView(popupSwitch)

        prefsCard.addView(prefsLayout)
        container.addView(prefsCard, prefsCardParams)

        // 52 Alphabets Reference
        val alphaInfo = TextView(this).apply {
            text = "52 Sindhi Alphabets Included:\n" + SindhiLayouts.SINDHI_52_ALPHABETS.joinToString("  ")
            textSize = 15f
            setPadding(0, dp(16), 0, 0)
        }
        container.addView(alphaInfo)

        rootScroll.addView(container)
        setContentView(rootScroll)
        updateKeyboardStatus()
    }

    override fun onResume() {
        super.onResume()
        updateKeyboardStatus()
    }

    private fun updateKeyboardStatus() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        val isEnabled = imm.enabledInputMethodList.any { it.packageName == packageName }
        statusText.text = if (isEnabled) {
            "Status: Enabled ✓ (Tap 'Select Sindhi Keyboard' to activate)"
        } else {
            "Status: Not enabled yet — Tap step 1 below to enable"
        }
    }

    private fun applyAppNightMode(mode: ThemeMode) {
        val nightMode = when (mode) {
            ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }
}
