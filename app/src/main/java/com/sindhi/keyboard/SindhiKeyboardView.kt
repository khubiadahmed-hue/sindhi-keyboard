package com.sindhi.keyboard

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView

class SindhiKeyboardView(
    context: Context,
    private val prefs: KeyboardPrefs,
    private val onKeyAction: (KeySpec, String?) -> Unit
) : LinearLayout(context) {

    private var darkTheme = prefs.isDarkThemeActive(context)
    private var currentRows: List<List<KeySpec>> = emptyList()
    private val handler = Handler(Looper.getMainLooper())
    private var previewPopup: PopupWindow? = null
    private var longPressPopup: PopupWindow? = null

    init {
        orientation = VERTICAL
        val padH = dp(4)
        val padV = dp(6)
        setPadding(padH, padV, padH, dp(8))
        layoutDirection = LAYOUT_DIRECTION_LTR
        applyThemeBackground()
    }

    fun setKeyboard(rows: List<List<KeySpec>>) {
        darkTheme = prefs.isDarkThemeActive(context)
        currentRows = rows
        applyThemeBackground()
        rebuildKeys()
    }

    fun refreshTheme() {
        darkTheme = prefs.isDarkThemeActive(context)
        applyThemeBackground()
        rebuildKeys()
    }

    private fun applyThemeBackground() {
        val bgColor = if (darkTheme) Color.parseColor("#181A20") else Color.parseColor("#E8ECEF")
        setBackgroundColor(bgColor)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun rebuildKeys() {
        dismissPopups()
        removeAllViews()

        val rowHeight = if (currentRows.size >= 6) dp(42) else dp(48)
        val keyMargin = dp(2)
        val rowMarginV = dp(3)

        for (row in currentRows) {
            val rowLayout = LinearLayout(context).apply {
                orientation = HORIZONTAL
                layoutDirection = LAYOUT_DIRECTION_LTR
                layoutParams = LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    rowHeight
                ).apply {
                    topMargin = rowMarginV
                    bottomMargin = rowMarginV
                }
            }

            for (key in row) {
                val keyView = createKeyButton(key, keyMargin)
                rowLayout.addView(keyView)
            }
            addView(rowLayout)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun createKeyButton(key: KeySpec, marginPx: Int): TextView {
        val isActionKey = key.type != KeyType.CHARACTER && key.type != KeyType.SPACE
        val isEnterKey = key.type == KeyType.ENTER

        val normalBg = when {
            isEnterKey -> Color.parseColor("#006D5B")
            darkTheme && isActionKey -> Color.parseColor("#2B303B")
            darkTheme -> Color.parseColor("#383E4C")
            isActionKey -> Color.parseColor("#CFD6DE")
            else -> Color.parseColor("#FFFFFF")
        }

        val pressedBg = when {
            isEnterKey -> Color.parseColor("#005244")
            darkTheme && isActionKey -> Color.parseColor("#3D4454")
            darkTheme -> Color.parseColor("#4F5769")
            isActionKey -> Color.parseColor("#B8C2CC")
            else -> Color.parseColor("#DCE3EA")
        }

        val textColor = when {
            isEnterKey -> Color.WHITE
            darkTheme -> Color.parseColor("#F3F4F6")
            else -> Color.parseColor("#111827")
        }

        val textSizeSp = when {
            key.type == KeyType.SPACE -> 14f
            key.type == KeyType.MODE_SYMBOLS || key.type == KeyType.MODE_ALPHA || key.type == KeyType.LANG_SWITCH -> 13f
            key.label.length >= 2 && key.type == KeyType.CHARACTER -> 16f
            else -> 18f
        }

        val btn = TextView(context).apply {
            text = if (key.longPressOptions.isNotEmpty() && key.type == KeyType.CHARACTER) {
                key.label
            } else {
                key.label
            }
            gravity = Gravity.CENTER
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp)
            typeface = Typeface.DEFAULT_BOLD
            background = createKeyDrawable(normalBg, pressedBg)
            isAllCaps = false
            includeFontPadding = false
            layoutParams = LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, key.weight).apply {
                leftMargin = marginPx
                rightMargin = marginPx
            }
        }

        var longPressTriggered = false
        val backspaceRunnable = object : Runnable {
            override fun run() {
                performHaptic(btn)
                onKeyAction(key, null)
                handler.postDelayed(this, 65L)
            }
        }

        val longPressRunnable = Runnable {
            longPressTriggered = true
            if (key.type == KeyType.BACKSPACE) {
                performHaptic(btn)
                onKeyAction(key, null)
                handler.postDelayed(backspaceRunnable, 65L)
            } else if (key.longPressOptions.isNotEmpty()) {
                dismissPreview()
                performHaptic(btn)
                showLongPressOptions(btn, key)
            }
        }

        btn.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    v.isPressed = true
                    longPressTriggered = false
                    performHaptic(v)
                    if (key.type == KeyType.CHARACTER && prefs.popupEnabled) {
                        showKeyPreview(v, key.label)
                    }
                    if (key.type == KeyType.BACKSPACE || key.longPressOptions.isNotEmpty()) {
                        handler.postDelayed(longPressRunnable, 380L)
                    }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    v.isPressed = false
                    handler.removeCallbacks(longPressRunnable)
                    handler.removeCallbacks(backspaceRunnable)
                    dismissPreview()
                    if (!longPressTriggered) {
                        onKeyAction(key, null)
                    }
                    true
                }

                MotionEvent.ACTION_CANCEL -> {
                    v.isPressed = false
                    handler.removeCallbacks(longPressRunnable)
                    handler.removeCallbacks(backspaceRunnable)
                    dismissPreview()
                    true
                }

                else -> false
            }
        }

        return btn
    }

    private fun performHaptic(view: View) {
        if (prefs.vibrateEnabled) {
            view.performHapticFeedback(
                HapticFeedbackConstants.KEYBOARD_TAP,
                HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
            )
        }
    }

    private fun showKeyPreview(anchor: View, label: String) {
        dismissPreview()
        val bgColor = if (darkTheme) Color.parseColor("#4B5563") else Color.parseColor("#FFFFFF")
        val txtColor = if (darkTheme) Color.WHITE else Color.parseColor("#111827")
        val strokeColor = if (darkTheme) Color.parseColor("#6B7280") else Color.parseColor("#CBD5E1")

        val previewView = TextView(context).apply {
            text = label
            gravity = Gravity.CENTER
            setTextColor(txtColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                setColor(bgColor)
                cornerRadius = dp(10).toFloat()
                setStroke(dp(1), strokeColor)
            }
        }

        val width = dp(48)
        val height = dp(52)
        val popup = PopupWindow(previewView, width, height, false).apply {
            isTouchable = false
            elevation = dp(6).toFloat()
        }
        val xOff = (anchor.width - width) / 2
        val yOff = -(anchor.height + height + dp(6))
        try {
            popup.showAsDropDown(anchor, xOff, yOff)
            previewPopup = popup
        } catch (_: Exception) {
        }
    }

    private fun showLongPressOptions(anchor: View, key: KeySpec) {
        dismissLongPressPopup()
        val options = listOf(key.label) + key.longPressOptions
        val bgColor = if (darkTheme) Color.parseColor("#1F2937") else Color.parseColor("#FFFFFF")
        val txtColor = if (darkTheme) Color.WHITE else Color.parseColor("#111827")
        val strokeColor = if (darkTheme) Color.parseColor("#4B5563") else Color.parseColor("#CBD5E1")

        val container = LinearLayout(context).apply {
            orientation = HORIZONTAL
            setPadding(dp(4), dp(4), dp(4), dp(4))
            background = GradientDrawable().apply {
                setColor(bgColor)
                cornerRadius = dp(10).toFloat()
                setStroke(dp(1), strokeColor)
            }
        }

        val itemWidth = dp(40)
        val itemHeight = dp(44)
        for (opt in options) {
            val tv = TextView(context).apply {
                text = opt
                gravity = Gravity.CENTER
                setTextColor(txtColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
                typeface = Typeface.DEFAULT_BOLD
                layoutParams = LayoutParams(itemWidth, itemHeight)
                setOnClickListener {
                    dismissLongPressPopup()
                    onKeyAction(key, opt)
                }
            }
            container.addView(tv)
        }

        val popupWidth = itemWidth * options.size + dp(8)
        val popupHeight = itemHeight + dp(8)
        val popup = PopupWindow(container, popupWidth, popupHeight, true).apply {
            isOutsideTouchable = true
            elevation = dp(8).toFloat()
        }
        val xOff = (anchor.width - popupWidth) / 2
        val yOff = -(anchor.height + popupHeight + dp(6))
        try {
            popup.showAsDropDown(anchor, xOff, yOff)
            longPressPopup = popup
        } catch (_: Exception) {
        }
    }

    private fun dismissPreview() {
        previewPopup?.dismiss()
        previewPopup = null
    }

    private fun dismissLongPressPopup() {
        longPressPopup?.dismiss()
        longPressPopup = null
    }

    fun dismissPopups() {
        dismissPreview()
        dismissLongPressPopup()
    }

    private fun createKeyDrawable(normalColor: Int, pressedColor: Int): StateListDrawable {
        val radius = dp(7).toFloat()
        val normal = GradientDrawable().apply {
            setColor(normalColor)
            cornerRadius = radius
        }
        val pressed = GradientDrawable().apply {
            setColor(pressedColor)
            cornerRadius = radius
        }
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressed)
            addState(intArrayOf(), normal)
        }
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
}
