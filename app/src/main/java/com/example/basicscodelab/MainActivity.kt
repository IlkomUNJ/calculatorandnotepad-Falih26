package com.example.basicscodelab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.lang.Exception
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyAppNavHost()
        }
    }
}

object AppDestinations {
    const val MENU_ROUTE = "menu"
    const val CALCULATOR_ROUTE = "calculator"
    const val NOTEPAD_ROUTE = "notepad"
}

@Composable
fun MyAppNavHost() {
    val navController = rememberNavController()
    var notepadText by remember { mutableStateOf(TextFieldValue("")) }
    var notepadFontSize by remember { mutableStateOf(18.sp) }
    var notepadFontWeight by remember { mutableStateOf(FontWeight.Normal) }
    var notepadFontStyle by remember { mutableStateOf(FontStyle.Normal) }

    NavHost(
        navController = navController,
        startDestination = AppDestinations.MENU_ROUTE
    ) {
        composable(AppDestinations.MENU_ROUTE) {
            MenuScreen(navController)
        }
        composable(AppDestinations.CALCULATOR_ROUTE) {
            CalculatorScreen(navController)
        }
        composable(AppDestinations.NOTEPAD_ROUTE) {
            NotepadScreen(
                navController = navController,
                currentText = notepadText,
                onTextChange = { notepadText = it },
                fontSize = notepadFontSize,
                onFontSizeChange = { notepadFontSize = it },
                fontWeight = notepadFontWeight,
                onFontWeightChange = { notepadFontWeight = it },
                fontStyle = notepadFontStyle,
                onFontStyleChange = { notepadFontStyle = it }
            )
        }
    }
}

@Composable
fun MenuScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Main Menu",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        Button(
            onClick = { navController.navigate(AppDestinations.CALCULATOR_ROUTE) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text("Go to Calculator")
        }
        Button(
            onClick = { navController.navigate(AppDestinations.NOTEPAD_ROUTE) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text("Go to Notepad")
        }
    }
}

@Composable
fun NotepadScreen(
    navController: NavController,
    currentText: TextFieldValue,
    onTextChange: (TextFieldValue) -> Unit,
    fontSize: androidx.compose.ui.unit.TextUnit,
    onFontSizeChange: (androidx.compose.ui.unit.TextUnit) -> Unit,
    fontWeight: FontWeight,
    onFontWeightChange: (FontWeight) -> Unit,
    fontStyle: FontStyle,
    onFontStyleChange: (FontStyle) -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current
    val customTextSelectionColors = TextSelectionColors(
        handleColor = Color(0xFF00897B),
        backgroundColor = Color(0xFF00897B).copy(alpha = 0.4f)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Notepad",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Button(onClick = { navController.popBackStack() }) {
                Text("Back")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EditorButton("B", isSelected = fontWeight == FontWeight.Bold) { onFontWeightChange(FontWeight.Bold) }
                Spacer(modifier = Modifier.width(6.dp))
                EditorButton("I", isSelected = fontStyle == FontStyle.Italic) { onFontStyleChange(FontStyle.Italic) }
                Spacer(modifier = Modifier.width(6.dp))
                EditorButton("N", isSelected = fontWeight == FontWeight.Normal && fontStyle == FontStyle.Normal) {
                    onFontWeightChange(FontWeight.Normal)
                    onFontStyleChange(FontStyle.Normal)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                EditorButton("+") { onFontSizeChange((fontSize.value + 1).sp) }
                Text(text = "${fontSize.value.toInt()}", color = Color.White, modifier = Modifier.padding(horizontal = 12.dp))
                EditorButton("-") { if (fontSize.value > 1) onFontSizeChange((fontSize.value - 1).sp) }
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text("Copy") },
                onClick = {
                    val selection = currentText.selection
                    if (!selection.collapsed) {
                        clipboardManager.setText(AnnotatedString(currentText.text.substring(selection.min, selection.max)))
                    }
                    showMenu = false
                },
                enabled = !currentText.selection.collapsed
            )
            DropdownMenuItem(
                text = { Text("Paste") },
                onClick = {
                    val pastedText = clipboardManager.getText()?.text ?: ""
                    val originalText = currentText.text
                    val selectionStart = currentText.selection.start
                    val newText = originalText.substring(0, selectionStart) + pastedText + originalText.substring(selectionStart)
                    onTextChange(
                        currentText.copy(
                            text = newText,
                            selection = TextRange(selectionStart + pastedText.length)
                        )
                    )
                    showMenu = false
                }
            )
        }

        CompositionLocalProvider(LocalTextSelectionColors provides customTextSelectionColors) {
            BasicTextField(
                value = currentText,
                onValueChange = { onTextChange(it) },
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    fontStyle = fontStyle
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF2C2C2C), RoundedCornerShape(4.dp))
                    .padding(8.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onLongPress = {
                                showMenu = true
                            }
                        )
                    }
            )
        }
    }
}

@Composable
fun EditorButton(
    symbol: String,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    val buttonColor = if (isSelected) Color(0xFF00897B) else Color.Gray
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(40.dp)
            .background(buttonColor, shape = CircleShape)
            .clickable { onClick() }
    ) {
        Text(
            text = symbol,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun CalculatorScreen(navController: NavController) {
    var input by remember { mutableStateOf(TextFieldValue("")) }
    var output by remember { mutableStateOf("") }
    var basicMode by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2C2C2C))
            .padding(12.dp)
            .padding(top = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = { navController.popBackStack() }) {
                Text("Back to Menu")
            }
            Spacer(modifier = Modifier.weight(1f))
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = input.text,
                style = TextStyle(
                    fontSize = 32.sp,
                    color = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )
            Text(
                text = output,
                fontSize = 40.sp,
                color = Color.White,
                modifier = Modifier.padding(4.dp)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CalculatorButton("C", Color(0xFFFF6B6B)) {
                    if (input.text.isNotEmpty() && input.selection.start > 0) {
                        val pos = input.selection.start
                        val newT = input.text.removeRange(pos - 1, pos)
                        input = TextFieldValue(newT, TextRange(pos - 1))
                    }
                }
                CalculatorButton("( )", Color.Gray) {
                    val pos = input.selection.start
                    val newT = input.text.substring(0, pos) + "()" + input.text.substring(pos)
                    input = TextFieldValue(newT, TextRange(pos + 1))
                }
                CalculatorButton(if (basicMode) "Func" else "123", Color.Gray) {
                    basicMode = !basicMode
                }
                CalculatorButton("/", Color(0xFFFF9800)) {
                    val pos = input.selection.start
                    val newT = input.text.substring(0, pos) + "/" + input.text.substring(pos)
                    input = input.copy(text = newT, selection = TextRange(pos + 1))
                }
            }

            if (basicMode) {
                val basicButtons = listOf(
                    listOf("7", "8", "9", "*"),
                    listOf("4", "5", "6", "+"),
                    listOf("1", "2", "3", "-"),
                    listOf("AC", "0", ".", "=")
                )
                for (row in basicButtons) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (btn in row) {
                            val buttonColor = when (btn) {
                                "AC" -> Color(0xFFFF6B6B)
                                "=", "*", "+", "-" -> Color(0xFFFF9800)
                                else -> Color(0xFF00897B)
                            }
                            CalculatorButton(btn, buttonColor) {
                                when (btn) {
                                    "AC" -> {
                                        input = TextFieldValue("")
                                        output = ""
                                    }
                                    "=" -> {
                                        try {
                                            val result = calculateExpression(input.text)
                                            output = if (result.isNaN()) {
                                                "Error"
                                            } else if (result == result.toLong().toDouble()) {
                                                result.toLong().toString()
                                            } else {
                                                result.toString()
                                            }
                                        } catch (e: Exception) {
                                            output = "Error"
                                        }
                                    }
                                    else -> {
                                        val pos = input.selection.start
                                        val newT = input.text.substring(0, pos) + btn + input.text.substring(pos)
                                        input = input.copy(text = newT, selection = TextRange(pos + btn.length))
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val sciButtons = listOf(
                    listOf("1/x", "x!", "x^y", "√"),
                    listOf("sin", "cos", "tan", ""),
                    listOf("asin", "acos", "atan", ""),
                    listOf("AC", "log", "ln", "=")
                )
                for (row in sciButtons) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (btn in row) {
                            if (btn.isNotEmpty()) {
                                val buttonColor = when (btn) {
                                    "AC" -> Color(0xFFFF6B6B)
                                    "=" -> Color(0xFFFF9800)
                                    else -> Color(0xFF00897B)
                                }
                                CalculatorButton(btn, buttonColor) {
                                    when (btn) {
                                        "AC" -> {
                                            input = TextFieldValue("")
                                            output = ""
                                        }
                                        "=" -> {
                                            try {
                                                val result = calculateExpression(input.text)
                                                output = if (result.isNaN()) {
                                                    "Error"
                                                } else if (result == result.toLong().toDouble()) {
                                                    result.toLong().toString()
                                                } else {
                                                    result.toString()
                                                }
                                            } catch (e: Exception) {
                                                output = "Error"
                                            }
                                        }
                                        else -> {
                                            val addText = when (btn) {
                                                "√" -> "sqrt()"
                                                "x^y" -> "^"
                                                "1/x" -> "1/()"
                                                "x!" -> "!"
                                                "ln" -> "ln()"
                                                "log" -> "log()"
                                                "sin" -> "sin()"
                                                "cos" -> "cos()"
                                                "tan" -> "tan()"
                                                "asin" -> "asin()"
                                                "acos" -> "acos()"
                                                "atan" -> "atan()"
                                                else -> btn
                                            }
                                            val pos = input.selection.start
                                            val newT = input.text.substring(0, pos) + addText + input.text.substring(pos)
                                            val newPos = pos + addText.length
                                            val newInput = input.copy(text = newT, selection = TextRange(newPos))
                                            if (addText.endsWith("()")) {
                                                input = newInput.copy(selection = TextRange(newPos - 1))
                                            } else {
                                                input = newInput
                                            }
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.size(80.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(symbol: String, color: Color? = null, onClick: () -> Unit) {
    val buttonColor = color ?: Color(0xFF626262)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(80.dp)
            .background(buttonColor, shape = CircleShape)
            .clickable { onClick() }
    ) {
        Text(
            text = symbol,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

fun calculateExpression(expr: String): Double {
    var e = expr.replace(" ", "")

    if (e.contains("!")) {
        val num = e.replace("!", "").toInt()
        var res = 1
        for (i in 1..num) res *= i
        return res.toDouble()
    }
    if (e.startsWith("sqrt(")) {
        val inside = e.removePrefix("sqrt(").removeSuffix(")")
        return sqrt(calculateExpression(inside))
    }
    if (e.contains("^")) {
        val parts = e.split("^", limit = 2)
        return calculateExpression(parts[0]).pow(calculateExpression(parts[1]))
    }
    if (e.contains("*")) {
        val parts = e.split("*", limit = 2)
        return calculateExpression(parts[0]) * calculateExpression(parts[1])
    }
    if (e.contains("/")) {
        val parts = e.split("/", limit = 2)
        return calculateExpression(parts[0]) / calculateExpression(parts[1])
    }
    if (e.contains("+")) {
        val parts = e.split("+", limit = 2)
        return calculateExpression(parts[0]) + calculateExpression(parts[1])
    }
    if (e.contains("-")) {
        val parts = e.split("-", limit = 2)
        if (parts[0].isEmpty()) return -calculateExpression(parts[1])
        return calculateExpression(parts[0]) - calculateExpression(parts[1])
    }
    if (e.startsWith("log(")) {
        val inside = e.removePrefix("log(").removeSuffix(")")
        return ln(calculateExpression(inside)) / ln(10.0)
    }
    if (e.startsWith("ln(")) {
        val inside = e.removePrefix("ln(").removeSuffix(")")
        return ln(calculateExpression(inside))
    }
    if (e.startsWith("sin(")) {
        val inside = e.removePrefix("sin(").removeSuffix(")")
        return sin(calculateExpression(inside))
    }
    if (e.startsWith("cos(")) {
        val inside = e.removePrefix("cos(").removeSuffix(")")
        return cos(calculateExpression(inside))
    }
    if (e.startsWith("tan(")) {
        val inside = e.removePrefix("tan(").removeSuffix(")")
        return tan(calculateExpression(inside))
    }
    if (e.startsWith("asin(")) {
        val inside = e.removePrefix("asin(").removeSuffix(")")
        return asin(calculateExpression(inside))
    }
    if (e.startsWith("acos(")) {
        val inside = e.removePrefix("acos(").removeSuffix(")")
        return acos(calculateExpression(inside))
    }
    if (e.startsWith("atan(")) {
        val inside = e.removePrefix("atan(").removeSuffix(")")
        return atan(calculateExpression(inside))
    }

    return e.toDoubleOrNull() ?: 0.0
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DefaultPreview() {
    MyAppNavHost()
}
