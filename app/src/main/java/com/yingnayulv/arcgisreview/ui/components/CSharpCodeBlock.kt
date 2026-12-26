package com.yingnayulv.arcgisreview.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CodeBg = Color(0xFF171E22)
private val CodeHeaderBg = Color(0xFF1F2930)
private val CodeBorder = Color(0xFF2B3942)
private val CodeDefault = Color(0xFFE2E8F0)
private val CodeKeyword = Color(0xFF7DD3FC)
private val CodeType = Color(0xFF6EE7B7)
private val CodeComment = Color(0xFF7A8B99)
private val CodeString = Color(0xFFFCD34D)
private val CodeNumber = Color(0xFFFDA4AF)
private val CodeMethod = Color(0xFFC4B5FD)

private val CS_KEYWORDS = setOf(
    "public", "private", "protected", "internal", "static", "void",
    "new", "as", "is", "if", "else", "return", "null", "true", "false",
    "bool", "int", "double", "float", "string", "var", "class", "using",
    "namespace", "readonly", "const", "for", "foreach", "in", "try", "catch"
)

@Composable
fun CSharpCodeBlock(
    code: String,
    modifier: Modifier = Modifier,
    title: String = "C# · ArcGIS Engine"
) {
    val context = LocalContext.current
    val highlighted = remember(code) { highlightCSharp(code) }
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CodeBg)
            .border(1.dp, CodeBorder, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CodeHeaderBg)
                .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    color = Color(0xFF9FB0BE),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium
                )
            }
            IconButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("code", code))
                    Toast.makeText(context, "已复制代码", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "复制代码",
                    tint = Color(0xFF9FB0BE),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = highlighted,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                softWrap = false
            )
        }
    }
}

private fun highlightCSharp(code: String): AnnotatedString = buildAnnotatedString {
    append(code)
    addStyle(SpanStyle(color = CodeDefault), 0, code.length)

    var i = 0
    val n = code.length
    while (i < n) {
        val ch = code[i]
        // Single-line comment
        if (ch == '/' && i + 1 < n && code[i + 1] == '/') {
            val end = code.indexOf('\n', i).let { if (it == -1) n else it }
            addStyle(SpanStyle(color = CodeComment), i, end)
            i = end
            continue
        }
        // String literal
        if (ch == '"') {
            var j = i + 1
            while (j < n) {
                if (code[j] == '\\' && j + 1 < n) {
                    j += 2
                    continue
                }
                if (code[j] == '"') {
                    j++
                    break
                }
                j++
            }
            addStyle(SpanStyle(color = CodeString), i, j)
            i = j
            continue
        }
        // Number literal
        if (ch.isDigit() && (i == 0 || (!code[i - 1].isLetterOrDigit() && code[i - 1] != '_'))) {
            var j = i
            while (j < n && (code[j].isDigit() || code[j] == '.')) j++
            addStyle(SpanStyle(color = CodeNumber), i, j)
            i = j
            continue
        }
        // Identifier / keyword / interface / class
        if (ch.isLetter() || ch == '_') {
            var j = i
            while (j < n && (code[j].isLetterOrDigit() || code[j] == '_')) j++
            val token = code.substring(i, j)
            val color = when {
                token in CS_KEYWORDS -> CodeKeyword
                token.length >= 2 && token[0] == 'I' && token[1].isUpperCase() -> CodeType
                token.endsWith("Class") || token.endsWith("Enum") -> CodeType
                token.startsWith("esri") -> CodeNumber
                j < n && code[j] == '(' -> CodeMethod
                else -> null
            }
            if (color != null) {
                addStyle(SpanStyle(color = color), i, j)
            }
            i = j
            continue
        }
        i++
    }
}
