package com.example.submanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.submanager.ui.theme.StatusActiveBg
import com.example.submanager.ui.theme.StatusActiveText
import com.example.submanager.ui.theme.StatusCanceledBg
import com.example.submanager.ui.theme.StatusCanceledText
import com.example.submanager.ui.theme.StatusEndedBg
import com.example.submanager.ui.theme.StatusEndedText
import java.util.Locale

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val normalizedStatus = status.trim().lowercase(Locale.ROOT)
    val (bgColor, textColor, displayText) = when (normalizedStatus) {
        "active" -> Triple(StatusActiveBg, StatusActiveText, "Active")
        "canceled", "cancelled" -> Triple(StatusCanceledBg, StatusCanceledText, "Canceled")
        "ended" -> Triple(StatusEndedBg, StatusEndedText, "Ended")
        else -> Triple(StatusEndedBg, StatusEndedText, status.replaceFirstChar { it.uppercase() })
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = displayText,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview
@Composable
fun StatusBadgePreview() {
    StatusBadge(status = "active")
}
