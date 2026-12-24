package com.sindhi.keyboard

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo

class SindhiImeService : InputMethodService() {

    private lateinit var prefs: KeyboardPrefs
    private var keyboardView: SindhiKeyboardView? = null

    private var activeLanguage: KeyboardLanguage = KeyboardLanguage.SINDHI
    private var activePage: KeyboardPage = KeyboardPage.ALPHA
    private var isShifted: Boolean = false

    override fun onCreate() {
        super.onCreate()
        prefs = KeyboardPrefs(this)
    }

    override fun onCreateInputView(): View {
        val view = SindhiKeyboardView(this, prefs) { key, overrideText ->
            handleKeyAction(key, overrideText)
        }
        keyboardView = view
        renderCurrentLayout()
        return view
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        keyboardView?.refreshTheme()
        renderCurrentLayout()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        keyboardView?.dismissPopups()
    }

    private fun renderCurrentLayout() {
        val rows = when (activePage) {
            KeyboardPage.SYMBOLS -> SindhiLayouts.getSymbolsRows(activeLanguage)
            KeyboardPage.ALPHA -> when (activeLanguage) {
                KeyboardLanguage.SINDHI -> SindhiLayouts.getSindhiRows()
                KeyboardLanguage.ENGLISH -> SindhiLayouts.getEnglishRows(isShifted)
            }
        }
        keyboardView?.setKeyboard(rows)
    }

    private fun handleKeyAction(key: KeySpec, overrideText: String?) {
        val ic = currentInputConnection ?: return

        if (overrideText != null) {
            ic.commitText(overrideText, 1)
            return
        }

        when (key.type) {
            KeyType.CHARACTER -> {
                ic.commitText(key.commitText, 1)
                if (activeLanguage == KeyboardLanguage.ENGLISH && activePage == KeyboardPage.ALPHA && isShifted) {
                    isShifted = false
                    renderCurrentLayout()
                }
            }

            KeyType.SPACE -> {
                ic.commitText(" ", 1)
            }

            KeyType.BACKSPACE -> {
                val selected = ic.getSelectedText(0)
                if (selected.isNullOrEmpty()) {
                    ic.deleteSurroundingText(1, 0)
                } else {
                    ic.commitText("", 1)
                }
            }

            KeyType.ENTER -> {
                val editorInfo = currentInputEditorInfo
                val actionId = editorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
                    ?: EditorInfo.IME_ACTION_NONE
                if (actionId != EditorInfo.IME_ACTION_NONE &&
                    actionId != EditorInfo.IME_ACTION_UNSPECIFIED &&
                    (editorInfo?.imeOptions?.and(EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0)
                ) {
                    ic.performEditorAction(actionId)
                } else {
                    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
                }
            }

            KeyType.SHIFT -> {
                isShifted = !isShifted
                renderCurrentLayout()
            }

            KeyType.MODE_SYMBOLS -> {
                activePage = KeyboardPage.SYMBOLS
                renderCurrentLayout()
            }

            KeyType.MODE_ALPHA -> {
                activePage = KeyboardPage.ALPHA
                renderCurrentLayout()
            }

            KeyType.LANG_SWITCH -> {
                activeLanguage = if (activeLanguage == KeyboardLanguage.SINDHI) {
                    KeyboardLanguage.ENGLISH
                } else {
                    KeyboardLanguage.SINDHI
                }
                activePage = KeyboardPage.ALPHA
                isShifted = false
                renderCurrentLayout()
            }
        }
    }
}
