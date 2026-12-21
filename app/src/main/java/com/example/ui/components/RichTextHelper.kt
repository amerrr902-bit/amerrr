package com.example.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

/**
 * Parses lightweight **bold** and *italic* markers into Compose AnnotatedString.
 */
fun parseRichText(raw: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    val n = raw.length
    while (i < n) {
        if (i + 1 < n && raw[i] == '*' && raw[i + 1] == '*') {
            val end = raw.indexOf("**", startIndex = i + 2)
            if (end != -1) {
                val startPos = length
                append(raw.substring(i + 2, end))
                addStyle(SpanStyle(fontWeight = FontWeight.ExtraBold), startPos, length)
                i = end + 2
                continue
            }
        }
        if (raw[i] == '*') {
            val end = raw.indexOf('*', startIndex = i + 1)
            if (end != -1) {
                val startPos = length
                append(raw.substring(i + 1, end))
                addStyle(SpanStyle(fontStyle = FontStyle.Italic), startPos, length)
                i = end + 1
                continue
            }
        }
        append(raw[i])
        i++
    }
}
