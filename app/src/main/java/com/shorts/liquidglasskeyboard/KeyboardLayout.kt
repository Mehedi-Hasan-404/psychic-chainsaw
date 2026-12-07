package com.shorts.liquidglasskeyboard

sealed class KeyAction {
    data class Char(val lower: String, val upper: String) : KeyAction()
    object Shift : KeyAction()
    object Backspace : KeyAction()
    object Space : KeyAction()
    object Enter : KeyAction()
    object SymbolsToggle : KeyAction()
    object Emoji : KeyAction()
}

data class KeyDef(val action: KeyAction, val flex: Float = 1f)

object KeyboardLayout {

    private fun letterKeys(s: String) = s.map { c ->
        KeyDef(KeyAction.Char(c.toString(), c.uppercaseChar().toString()))
    }

    val lettersRows: List<List<KeyDef>> = listOf(
        letterKeys("qwertyuiop"),
        letterKeys("asdfghjkl"),
        listOf(KeyDef(KeyAction.Shift, 1.5f)) +
            letterKeys("zxcvbnm") +
            listOf(KeyDef(KeyAction.Backspace, 1.5f)),
        listOf(
            KeyDef(KeyAction.SymbolsToggle, 1.3f),
            KeyDef(KeyAction.Emoji, 1f),
            KeyDef(KeyAction.Space, 4f),
            KeyDef(KeyAction.Char(".", ".")),
            KeyDef(KeyAction.Enter, 1.5f)
        )
    )

    private fun symbolKeys(s: String) = s.map { c -> KeyDef(KeyAction.Char(c.toString(), c.toString())) }

    val symbolsRows: List<List<KeyDef>> = listOf(
        symbolKeys("1234567890"),
        symbolKeys("@#\$_&-+()"),
        listOf(KeyDef(KeyAction.SymbolsToggle, 1.5f)) +
            symbolKeys("*\"':;!?") +
            listOf(KeyDef(KeyAction.Backspace, 1.5f)),
        listOf(
            KeyDef(KeyAction.SymbolsToggle, 1.3f),
            KeyDef(KeyAction.Emoji, 1f),
            KeyDef(KeyAction.Space, 4f),
            KeyDef(KeyAction.Char(",", ",")),
            KeyDef(KeyAction.Enter, 1.5f)
        )
    )
}
