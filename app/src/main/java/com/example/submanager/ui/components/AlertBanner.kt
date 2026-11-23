package com.example.submanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.submanager.ui.theme.BannerCriticalBar
import com.example.submanager.ui.theme.BannerCriticalBg
import com.example.submanager.ui.theme.BannerCriticalText
import com.example.submanager.ui.theme.BannerErrorBar
import com.example.submanager.ui.theme.BannerErrorBg
import com.example.submanager.ui.theme.BannerErrorText
import com.example.submanager.ui.theme.BannerSuccessBar
import com.example.submanager.ui.theme.BannerSuccessBg
import com.example.submanager.ui.theme.BannerSuccessText
import com.example.submanager.ui.theme.BannerUrgentBar
import com.example.submanager.ui.theme.BannerUrgentBg
import com.example.submanager.ui.theme.BannerUrgentText
import com.example.submanager.ui.theme.BannerWarningBar
import com.example.submanager.ui.theme.BannerWarningBg
import com.example.submanager.ui.theme.BannerWarningText

enum class AlertBannerType {
    WARNING,
    URGENT,
    CRITICAL,
    SUCCESS,
    ERROR
}

@Composable
fun AlertBanner(
    type: AlertBannerType,
    message: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, barColor) = when (type) {
        AlertBannerType.WARNING -> Triple(BannerWarningBg, BannerWarningText, BannerWarningBar)
        AlertBannerType.URGENT -> Triple(BannerUrgentBg, BannerUrgentText, BannerUrgentBar)
        AlertBannerType.CRITICAL -> Triple(BannerCriticalBg, BannerCriticalText, BannerCriticalBar)
        AlertBannerType.SUCCESS -> Triple(BannerSuccessBg, BannerSuccessText, BannerSuccessBar)
        AlertBannerType.ERROR -> Triple(BannerErrorBg, BannerErrorText, BannerErrorBar)
    }

    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(barColor)
            )
            Text(
                text = message,
                color = textColor,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview
@Composable
fun AlertBannerPreview() {
    AlertBanner(type = AlertBannerType.CRITICAL, message = "Subscription Netflix expires today!")
}
