package com.shorts.liquidglasskeyboard

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo

class LiquidGlassIME : InputMethodService(), KeyboardView.Listener {

    private lateinit var keyboardView: KeyboardView

    override fun onCreateInputView(): View {
        keyboardView = KeyboardView(this)
        keyboardView.listener = this
        return keyboardView
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        keyboardView.refreshLayout(false)
    }

    override fun onChar(ch: String) {
        currentInputConnection?.commitText(ch, 1)
    }

    override fun onBackspace() {
        currentInputConnection?.deleteSurroundingText(1, 0)
    }

    override fun onSpace() {
        currentInputConnection?.commitText(" ", 1)
        keyboardView.resetShift()
    }

    override fun onEnter() {
        currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
        currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
    }

    override fun onSymbolsToggle() {
        // layout swap is handled inside KeyboardView
    }

    override fun onEmoji() {
        currentInputConnection?.commitText("\uD83D\uDE42", 1)
    }
}
