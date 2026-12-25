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
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SindhiKeyboardView(
    context: Context,
    private val prefs: KeyboardPrefs,
    private val onKeyAction: (KeySpec, String?) -> Unit,
    private val onStickerSelected: (SindhiSticker) -> Unit,
    private val onEmojiSelected: (String) -> Unit,
    private val onBackFromStickers: () -> Unit
) : LinearLayout(context) {

    private var darkTheme = prefs.isDarkThemeActive(context)
    private var currentRows: List<List<KeySpec>> = emptyList()
    private var showingStickersPanel = false
    private var stickerTabIndex = 0 // 0 = Sindhi Stickers, 1 = Emojis
    private var emojiCategoryIndex = 0
    private var navBarBottomInset = 0
    private val handler = Handler(Looper.getMainLooper())
    private var previewPopup: PopupWindow? = null
    private var longPressPopup: PopupWindow? = null

    init {
        orientation = VERTICAL
        layoutDirection = LAYOUT_DIRECTION_LTR
        applyPadding()
        applyThemeBackground()

        ViewCompat.setOnApplyWindowInsetsListener(this) { _, insets ->
            val navInset = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            if (navInset != navBarBottomInset) {
                navBarBottomInset = navInset
                applyPadding()
            }
            insets
        }
    }

    private fun applyPadding() {
        setPadding(dp(4), dp(6), dp(4), dp(12) + navBarBottomInset)
    }

    fun setKeyboard(rows: List<List<KeySpec>>) {
        showingStickersPanel = false
        darkTheme = prefs.isDarkThemeActive(context)
        currentRows = rows
        applyThemeBackground()
        rebuildKeys()
    }

    fun showStickersPanel() {
        showingStickersPanel = true
        darkTheme = prefs.isDarkThemeActive(context)
        applyThemeBackground()
        rebuildStickersPanel()
    }

    fun refreshTheme() {
        darkTheme = prefs.isDarkThemeActive(context)
        applyThemeBackground()
        if (showingStickersPanel) {
            rebuildStickersPanel()
        } else {
            rebuildKeys()
        }
    }

    private fun applyThemeBackground() {
        val bgColor = if (darkTheme) Color.parseColor("#181A20") else Color.parseColor("#EFF2F7")
        setBackgroundColor(bgColor)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun rebuildKeys() {
        dismissPopups()
        removeAllViews()

        val rowHeight = if (currentRows.size >= 5) dp(44) else dp(49)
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

    private fun rebuildStickersPanel() {
        dismissPopups()
        removeAllViews()

        val tabBg = if (darkTheme) Color.parseColor("#2B303B") else Color.parseColor("#D8E2F3")
        val activeTabBg = if (darkTheme) Color.parseColor("#006D5B") else Color.parseColor("#006D5B")
        val textColor = if (darkTheme) Color.parseColor("#F3F4F6") else Color.parseColor("#111827")

        val topBar = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutDirection = LAYOUT_DIRECTION_LTR
            layoutParams = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)).apply {
                bottomMargin = dp(6)
            }
        }

        val btnBack = TextView(context).apply {
            text = "⌨️"
            gravity = Gravity.CENTER
            textSize = 18f
            setTextColor(textColor)
            background = createKeyDrawable(tabBg, Color.parseColor("#94A3B8"), dp(10).toFloat())
            layoutParams = LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                leftMargin = dp(2)
                rightMargin = dp(2)
            }
            setOnClickListener {
                performHaptic(this)
                onBackFromStickers()
            }
        }
        topBar.addView(btnBack)

        val btnStickersTab = TextView(context).apply {
            text = "اسٽيڪر Stickers"
            gravity = Gravity.CENTER
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (stickerTabIndex == 0) Color.WHITE else textColor)
            background = createKeyDrawable(
                if (stickerTabIndex == 0) activeTabBg else tabBg,
                activeTabBg,
                dp(10).toFloat()
            )
            layoutParams = LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 2.2f).apply {
                leftMargin = dp(2)
                rightMargin = dp(2)
            }
            setOnClickListener {
                performHaptic(this)
                stickerTabIndex = 0
                rebuildStickersPanel()
            }
        }
        topBar.addView(btnStickersTab)

        val btnEmojiTab = TextView(context).apply {
            text = "😊 ايموجي (${SindhiStickers.POPULAR_EMOJIS.size})"
            gravity = Gravity.CENTER
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (stickerTabIndex == 1) Color.WHITE else textColor)
            background = createKeyDrawable(
                if (stickerTabIndex == 1) activeTabBg else tabBg,
                activeTabBg,
                dp(10).toFloat()
            )
            layoutParams = LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 2.1f).apply {
                leftMargin = dp(2)
                rightMargin = dp(2)
            }
            setOnClickListener {
                performHaptic(this)
                stickerTabIndex = 1
                rebuildStickersPanel()
            }
        }
        topBar.addView(btnEmojiTab)

        val btnBackspace = TextView(context).apply {
            text = "⌫"
            gravity = Gravity.CENTER
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(textColor)
            background = createKeyDrawable(tabBg, Color.parseColor("#94A3B8"), dp(10).toFloat())
            layoutParams = LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                leftMargin = dp(2)
                rightMargin = dp(2)
            }
            setOnClickListener {
                performHaptic(this)
                onKeyAction(KeySpec("⌫", "", KeyType.BACKSPACE), null)
            }
        }
        topBar.addView(btnBackspace)

        addView(topBar)

        if (stickerTabIndex == 1) {
            val catBar = LinearLayout(context).apply {
                orientation = HORIZONTAL
                layoutDirection = LAYOUT_DIRECTION_LTR
                layoutParams = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(34)).apply {
                    bottomMargin = dp(4)
                }
            }
            SindhiStickers.EMOJI_CATEGORIES.forEachIndexed { idx, category ->
                val isSelected = idx == emojiCategoryIndex
                val catBtn = TextView(context).apply {
                    text = category.icon
                    gravity = Gravity.CENTER
                    textSize = 17f
                    background = createKeyDrawable(
                        if (isSelected) activeTabBg else tabBg,
                        activeTabBg,
                        dp(8).toFloat()
                    )
                    layoutParams = LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                        leftMargin = dp(2)
                        rightMargin = dp(2)
                    }
                    setOnClickListener {
                        performHaptic(this)
                        emojiCategoryIndex = idx
                        rebuildStickersPanel()
                    }
                }
                catBar.addView(catBtn)
            }
            addView(catBar)
        }

        val scrollHeight = if (stickerTabIndex == 1) dp(165) else dp(200)
        val scrollView = ScrollView(context).apply {
            layoutParams = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, scrollHeight)
            isVerticalScrollBarEnabled = true
        }

        val gridContainer = LinearLayout(context).apply {
            orientation = VERTICAL
            layoutDirection = LAYOUT_DIRECTION_LTR
            layoutParams = LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        if (stickerTabIndex == 0) {
            val cols = 3
            val chunked = SindhiStickers.STICKERS.chunked(cols)
            for (rowItems in chunked) {
                val rowLayout = LinearLayout(context).apply {
                    orientation = HORIZONTAL
                    layoutDirection = LAYOUT_DIRECTION_LTR
                    layoutParams = LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(54)
                    ).apply {
                        topMargin = dp(3)
                        bottomMargin = dp(3)
                    }
                }
                for (sticker in rowItems) {
                    val cardBg = Color.parseColor(sticker.bgColorHex)
                    val card = TextView(context).apply {
                        text = "${sticker.emoji}\n${sticker.title}"
                        gravity = Gravity.CENTER
                        setTextColor(Color.WHITE)
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
                        typeface = Typeface.DEFAULT_BOLD
                        background = createKeyDrawable(cardBg, Color.parseColor("#111827"), dp(10).toFloat())
                        layoutParams = LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                            leftMargin = dp(3)
                            rightMargin = dp(3)
                        }
                        setOnClickListener {
                            performHaptic(this)
                            onStickerSelected(sticker)
                        }
                    }
                    rowLayout.addView(card)
                }
                gridContainer.addView(rowLayout)
            }
        } else {
            val category = SindhiStickers.EMOJI_CATEGORIES.getOrNull(emojiCategoryIndex)
                ?: SindhiStickers.EMOJI_CATEGORIES.first()
            val cols = 8
            val chunked = category.emojis.chunked(cols)
            for (rowItems in chunked) {
                val rowLayout = LinearLayout(context).apply {
                    orientation = HORIZONTAL
                    layoutDirection = LAYOUT_DIRECTION_LTR
                    layoutParams = LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(42)
                    ).apply {
                        topMargin = dp(2)
                        bottomMargin = dp(2)
                    }
                }
                for (i in 0 until cols) {
                    val emoji = rowItems.getOrNull(i)
                    val emojiBtn = TextView(context).apply {
                        text = emoji ?: ""
                        gravity = Gravity.CENTER
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
                        layoutParams = LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
                        if (emoji != null) {
                            setOnClickListener {
                                performHaptic(this)
                                onEmojiSelected(emoji)
                            }
                        }
                    }
                    rowLayout.addView(emojiBtn)
                }
                gridContainer.addView(rowLayout)
            }
        }

        scrollView.addView(gridContainer)
        addView(scrollView)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun createKeyButton(key: KeySpec, marginPx: Int): TextView {
        val isActionKey = key.type != KeyType.CHARACTER && key.type != KeyType.SPACE
        val isPillKey = key.type == KeyType.MODE_SYMBOLS || key.type == KeyType.MODE_ALPHA || key.type == KeyType.ENTER

        val normalBg = when {
            darkTheme && isActionKey -> Color.parseColor("#273244")
            darkTheme -> Color.parseColor("#353B48")
            isActionKey -> Color.parseColor("#D8E2F3")
            else -> Color.parseColor("#FFFFFF")
        }

        val pressedBg = when {
            darkTheme && isActionKey -> Color.parseColor("#3A4861")
            darkTheme -> Color.parseColor("#4B5365")
            isActionKey -> Color.parseColor("#C2D0EA")
            else -> Color.parseColor("#DCE3EA")
        }

        val textColor = when {
            darkTheme -> Color.parseColor("#F3F4F6")
            else -> Color.parseColor("#111827")
        }

        val textSizeSp = when {
            key.type == KeyType.SPACE -> 14f
            key.type == KeyType.MODE_SYMBOLS || key.type == KeyType.MODE_ALPHA -> 13f
            key.type == KeyType.STICKERS || key.type == KeyType.LANG_SWITCH -> 17f
            key.label.length >= 2 && key.type == KeyType.CHARACTER -> 16f
            else -> 18f
        }

        val cornerRadiusPx = if (isPillKey) dp(22).toFloat() else dp(8).toFloat()

        val btn = TextView(context).apply {
            text = key.label
            gravity = Gravity.CENTER
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp)
            typeface = if (key.type == KeyType.SPACE) Typeface.DEFAULT else Typeface.DEFAULT_BOLD
            background = createKeyDrawable(normalBg, pressedBg, cornerRadiusPx)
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
            @Suppress("DEPRECATION")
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

    private fun createKeyDrawable(normalColor: Int, pressedColor: Int, radiusPx: Float): StateListDrawable {
        val normal = GradientDrawable().apply {
            setColor(normalColor)
            cornerRadius = radiusPx
        }
        val pressed = GradientDrawable().apply {
            setColor(pressedColor)
            cornerRadius = radiusPx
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
