package com.example.submanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.submanager.ui.theme.GenderFemalePink
import com.example.submanager.ui.theme.GenderMaleBlue

@Composable
fun InitialsAvatar(
    name: String,
    gender: String?,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val initials = rememberInitials(name)
    val bgColor = if (gender?.equals("female", ignoreCase = true) == true) {
        GenderFemalePink
    } else {
        GenderMaleBlue
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
    ) {
        Text(
            text = initials,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.4).sp
        )
    }
}

private fun rememberInitials(name: String): String {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return "?"
    val parts = trimmed.split("\\s+".toRegex()).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> (parts[0].take(1) + parts.last().take(1)).uppercase()
    }
}

@Preview
@Composable
fun InitialsAvatarMalePreview() {
    InitialsAvatar(name = "John Doe", gender = "male")
}

@Preview
@Composable
fun InitialsAvatarFemalePreview() {
    InitialsAvatar(name = "Jane Smith", gender = "female")
}
