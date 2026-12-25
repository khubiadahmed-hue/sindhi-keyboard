package com.sindhi.keyboard

import android.content.ClipDescription
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.core.content.FileProvider
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat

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
        val view = SindhiKeyboardView(
            context = this,
            prefs = prefs,
            onKeyAction = { key, overrideText -> handleKeyAction(key, overrideText) },
            onStickerSelected = { sticker -> handleStickerSelected(sticker) },
            onEmojiSelected = { emoji -> currentInputConnection?.commitText(emoji, 1) },
            onBackFromStickers = {
                activePage = KeyboardPage.ALPHA
                renderCurrentLayout()
            }
        )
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
        when (activePage) {
            KeyboardPage.STICKERS -> keyboardView?.showStickersPanel()
            KeyboardPage.SYMBOLS -> keyboardView?.setKeyboard(SindhiLayouts.getSymbolsRows(activeLanguage))
            KeyboardPage.ALPHA -> {
                val rows = when (activeLanguage) {
                    KeyboardLanguage.SINDHI -> SindhiLayouts.getSindhiRows(isShifted)
                    KeyboardLanguage.ENGLISH -> SindhiLayouts.getEnglishRows(isShifted)
                }
                keyboardView?.setKeyboard(rows)
            }
        }
    }

    private fun handleStickerSelected(sticker: SindhiSticker) {
        val ic = currentInputConnection ?: return
        val editorInfo = currentInputEditorInfo

        val mimeTypes = if (editorInfo != null) {
            EditorInfoCompat.getContentMimeTypes(editorInfo)
        } else {
            emptyArray()
        }
        val supportsPng = mimeTypes.any {
            ClipDescription.compareMimeTypes(it, "image/png")
        }

        if (supportsPng && editorInfo != null) {
            try {
                val file = SindhiStickers.getOrCreateStickerPng(this, sticker)
                val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
                val description = ClipDescription(sticker.title, arrayOf("image/png"))
                val inputContent = InputContentInfoCompat(uri, description, null)
                val sent = InputConnectionCompat.commitContent(
                    ic,
                    editorInfo,
                    inputContent,
                    InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
                    null
                )
                if (sent) return
            } catch (_: Exception) {
            }
        }

        ic.commitText(sticker.fallbackText, 1)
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
                if (activePage == KeyboardPage.ALPHA && isShifted) {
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

            KeyType.STICKERS -> {
                activePage = KeyboardPage.STICKERS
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
