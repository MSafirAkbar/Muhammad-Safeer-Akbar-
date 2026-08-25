package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun CalculatorKeypad(
    onKeyPress: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current

    fun handlePress(key: String) {
        try {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        } catch (_: Exception) {}
        onKeyPress(key)
    }

    val rows = listOf(
        listOf(
            KeyItem("C", KeyType.ACTION),
            KeyItem("%", KeyType.OPERATOR),
            KeyItem("÷", KeyType.OPERATOR),
            KeyItem("⌫", KeyType.ACTION, isDelete = true)
        ),
        listOf(
            KeyItem("7", KeyType.NUMBER),
            KeyItem("8", KeyType.NUMBER),
            KeyItem("9", KeyType.NUMBER),
            KeyItem("×", KeyType.OPERATOR)
        ),
        listOf(
            KeyItem("4", KeyType.NUMBER),
            KeyItem("5", KeyType.NUMBER),
            KeyItem("6", KeyType.NUMBER),
            KeyItem("-", KeyType.OPERATOR)
        ),
        listOf(
            KeyItem("1", KeyType.NUMBER),
            KeyItem("2", KeyType.NUMBER),
            KeyItem("3", KeyType.NUMBER),
            KeyItem("+", KeyType.OPERATOR)
        ),
        listOf(
            KeyItem("00", KeyType.NUMBER),
            KeyItem("0", KeyType.NUMBER),
            KeyItem(".", KeyType.NUMBER),
            KeyItem("=", KeyType.EQUAL)
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { item ->
                    KeypadButton(
                        item = item,
                        onClick = { handlePress(item.text) },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    )
                }
            }
        }
    }
}

enum class KeyType {
    NUMBER,
    OPERATOR,
    ACTION,
    EQUAL
}

data class KeyItem(
    val text: String,
    val type: KeyType,
    val isDelete: Boolean = false
)

@Composable
fun KeypadButton(
    item: KeyItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (bg, textColor) = when (item.type) {
        KeyType.NUMBER -> ElegantDarkSurface to ElegantDarkOnSurface
        KeyType.OPERATOR -> PurpleContainer to PurpleOnContainer
        KeyType.ACTION -> ElegantDarkSurfaceElevated to LavenderPrimary
        KeyType.EQUAL -> LavenderPrimary to LavenderOnPrimary
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = textColor.copy(alpha = 0.25f)),
                onClick = onClick
            )
            .testTag("keypad_btn_${item.text}"),
        shape = RoundedCornerShape(16.dp),
        color = bg,
        shadowElevation = if (item.type == KeyType.EQUAL) 4.dp else 1.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (item.isDelete) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = "Backspace",
                    tint = textColor,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(
                    text = item.text,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = if (item.type == KeyType.NUMBER) FontWeight.SemiBold else FontWeight.Bold,
                        fontSize = if (item.text.length > 1) 20.sp else 22.sp
                    ),
                    color = textColor
                )
            }
        }
    }
}
