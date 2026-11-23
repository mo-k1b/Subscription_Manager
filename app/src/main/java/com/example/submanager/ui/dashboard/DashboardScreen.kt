package com.example.submanager.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.submanager.data.entity.SubscriptionEntity
import com.example.submanager.ui.components.AlertBanner
import com.example.submanager.ui.components.AlertBannerType
import com.example.submanager.ui.components.InitialsAvatar
import com.example.submanager.ui.components.StatCard
import com.example.submanager.ui.theme.DeleteLogoutRed
import com.example.submanager.ui.theme.EditBlue
import com.example.submanager.ui.theme.PrimaryGreen
import com.example.submanager.ui.theme.SecondaryText
import com.example.submanager.ui.theme.SubscriptionManagerTheme

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToAddSubscription: () -> Unit,
    onNavigateToEditSubscription: (Long) -> Unit,
    onNavigateToStats: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    DashboardContent(
        state = state,
        onNavigateToAddSubscription = onNavigateToAddSubscription,
        onNavigateToEditSubscription = onNavigateToEditSubscription,
        onNavigateToStats = onNavigateToStats,
        onLogout = { viewModel.logout(onLoggedOut) },
        onToggleExcludeFromStats = viewModel::toggleExcludeFromStats,
        onToggleEmailNotifications = viewModel::toggleEmailNotifications,
        onPromptDeleteSubscription = viewModel::promptDeleteSubscription,
        onDismissDeleteConfirmation = viewModel::dismissDeleteConfirmation,
        onConfirmDeleteSubscription = viewModel::confirmDeleteSubscription,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(
    state: DashboardUiState,
    onNavigateToAddSubscription: () -> Unit,
    onNavigateToEditSubscription: (Long) -> Unit,
    onNavigateToStats: () -> Unit,
    onLogout: () -> Unit,
    onToggleExcludeFromStats: (SubscriptionEntity) -> Unit,
    onToggleEmailNotifications: (SubscriptionEntity) -> Unit,
    onPromptDeleteSubscription: (Long) -> Unit,
    onDismissDeleteConfirmation: () -> Unit,
    onConfirmDeleteSubscription: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InitialsAvatar(
                            name = state.currentUser?.name ?: "User",
                            gender = state.currentUser?.gender,
                            size = 36.dp
                        )
                        Column {
                            Text(
                                text = "Subscription Manager",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Welcome, ${state.currentUser?.name ?: "User"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                            contentDescription = "Logout",
                            tint = DeleteLogoutRed
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddSubscription,
                containerColor = PrimaryGreen,
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add Subscription"
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Alert Banners List
            if (state.alertBanners.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.alertBanners.forEach { banner ->
                            AlertBanner(
                                type = banner.type,
                                message = banner.message
                            )
                        }
                    }
                }
            }

            // Stat Cards Row (3 Stat Cards)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        title = "Total Spent",
                        value = state.totalSpentFormatted,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Active",
                        value = state.activeCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Nearest Ending",
                        value = state.nearestEndingText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Nearest Ending Gradient Card (if active subscription with nearest non-negative days remaining exists)
            state.nearestEndingSub?.let { nearest ->
                item {
                    val gradientBrush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF667EEA), Color(0xFF764BA2))
                    )
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(gradientBrush)
                                .padding(16.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Nearest Ending Subscription",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = nearest.name,
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = nearest.endDateFormatted,
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            // Section Header & Navigation Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Active Subscriptions",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(onClick = onNavigateToStats) {
                        Text(
                            text = "View Full Statistics",
                            color = EditBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = EditBlue
                        )
                    }
                }
            }

            // Active Subscriptions List or Empty State
            if (state.activeSubscriptions.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No active subscriptions. Tap \"Add Subscription\" to add your first one.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = SecondaryText,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onNavigateToAddSubscription,
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Add Subscription")
                            }
                        }
                    }
                }
            } else {
                items(state.activeSubscriptions, key = { it.subscription.id }) { itemState ->
                    SubscriptionRowCard(
                        itemState = itemState,
                        onRowClick = { onNavigateToEditSubscription(itemState.subscription.id) },
                        onEditClick = { onNavigateToEditSubscription(itemState.subscription.id) },
                        onDeleteClick = { onPromptDeleteSubscription(itemState.subscription.id) },
                        onToggleExcludeFromStats = { onToggleExcludeFromStats(itemState.subscription) },
                        onToggleEmailNotifications = { onToggleEmailNotifications(itemState.subscription) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    // Delete Confirmation Dialog
    if (state.deleteConfirmationSubId != null) {
        AlertDialog(
            onDismissRequest = onDismissDeleteConfirmation,
            title = { Text("Delete Subscription") },
            text = { Text("Are you sure you want to delete this subscription?") },
            confirmButton = {
                TextButton(onClick = onConfirmDeleteSubscription) {
                    Text("Delete", color = DeleteLogoutRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteConfirmation) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SubscriptionRowCard(
    itemState: SubscriptionItemUiState,
    onRowClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onToggleExcludeFromStats: () -> Unit,
    onToggleEmailNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sub = itemState.subscription
    val cardBg = if (itemState.isExpired) Color(0xFFFFF5F5) else MaterialTheme.colorScheme.surface
    val cardBorderColor = if (itemState.isExpired) DeleteLogoutRed.copy(alpha = 0.5f) else Color.Transparent

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = if (itemState.isExpired) androidx.compose.foundation.BorderStroke(1.dp, cardBorderColor) else null,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onRowClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Row 1: Bold Name & Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sub.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = itemState.formattedPrice,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Row 2: Category, Account, Duration, End date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sub.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = EditBlue,
                    fontWeight = FontWeight.SemiBold
                )
                Text(text = "•", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                Text(
                    text = sub.account?.ifEmpty { "-" } ?: "-",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
                Text(text = "•", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                Text(
                    text = "${sub.duration_value} ${sub.duration_unit}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // End Date & Expiry Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Ends: ${itemState.endDateFormatted}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (itemState.isExpired) DeleteLogoutRed else SecondaryText,
                    fontWeight = if (itemState.isExpired) FontWeight.Bold else FontWeight.Normal
                )
                if (itemState.isExpired) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(DeleteLogoutRed)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "EXPIRED",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Description if available
            if (!sub.description.isNull_or_empty_trimmed()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = sub.description ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Toggles & Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Toggles Chips
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !sub.exclude_from_stats,
                        onClick = onToggleExcludeFromStats,
                        label = {
                            Text(
                                if (sub.exclude_from_stats) "Excluded from Stats" else "In Stats",
                                fontSize = 11.sp
                            )
                        },
                        leadingIcon = if (!sub.exclude_from_stats) {
                            { Icon(imageVector = Icons.Rounded.Check, contentDescription = null, modifier = Modifier.height(14.dp)) }
                        } else null
                    )

                    FilterChip(
                        selected = sub.email_notifications,
                        onClick = onToggleEmailNotifications,
                        label = {
                            Text(
                                if (sub.email_notifications) "Notifs On" else "Notifs Off",
                                fontSize = 11.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (sub.email_notifications) Icons.Rounded.Notifications else Icons.Rounded.NotificationsOff,
                                contentDescription = null,
                                modifier = Modifier.height(14.dp)
                            )
                        }
                    )
                }

                // Edit & Delete Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onEditClick) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit Subscription",
                            tint = EditBlue
                        )
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Delete Subscription",
                            tint = DeleteLogoutRed
                        )
                    }
                }
            }
        }
    }
}

private fun String?.isNull_or_empty_trimmed(): Boolean {
    return this == null || this.trim().isEmpty()
}

@Preview(showBackground = true)
@Composable
fun DashboardContentPreview() {
    SubscriptionManagerTheme {
        DashboardContent(
            state = DashboardUiState(
                totalSpentFormatted = "$45.98",
                activeCount = 3,
                nearestEndingText = "5 days",
                nearestEndingSub = NearestEndingSubInfo(
                    name = "Netflix",
                    endDateFormatted = "Ends on March 15, 2025 (5 days left)",
                    daysRemaining = 5
                ),
                alertBanners = listOf(
                    AlertBannerItem(1, AlertBannerType.WARNING, "Subscription 'Netflix' expires in 5 days!", 5)
                ),
                activeSubscriptions = emptyList()
            ),
            onNavigateToAddSubscription = {},
            onNavigateToEditSubscription = {},
            onNavigateToStats = {},
            onLogout = {},
            onToggleExcludeFromStats = {},
            onToggleEmailNotifications = {},
            onPromptDeleteSubscription = {},
            onDismissDeleteConfirmation = {},
            onConfirmDeleteSubscription = {}
        )
    }
}
