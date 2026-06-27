package com.strangerhelp.app.ui.screens.feed

import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.strangerhelp.app.data.model.Task
import com.strangerhelp.app.data.model.User
import com.strangerhelp.app.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun FeedScreen(navController: NavController, user: User, viewModel: FeedViewModel = viewModel()) {
    val tasks by viewModel.tasks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadTasks() }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Text(
            "Discover Tasks",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            "Swipe right to claim • Left to skip",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(24.dp))

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(48.dp))
        } else if (tasks.isEmpty()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(48.dp)) {
                Icon(Icons.Filled.CheckCircle, null, Modifier.size(64.dp), tint = CyanDeep)
                Spacer(Modifier.height(16.dp))
                Text("No tasks nearby", style = MaterialTheme.typography.titleMedium)
                Text("Check back later or post one!", color = Muted)
            }
        } else {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                // Show top 2 cards (stack effect)
                tasks.take(2).reversed().forEachIndexed { index, task ->
                    if (index == 0) {
                        // Back card (static)
                        TaskCard(task = task, scale = 0.95f, alpha = 0.6f)
                    } else {
                        // Front card (swipeable)
                        SwipeableCard(
                            task = task,
                            onSwipeRight = { viewModel.claimTask(task) },
                            onSwipeLeft = { viewModel.skipTask() },
                            onTap = { /* navigate to detail */ }
                        )
                    }
                }
                if (tasks.size == 1) {
                    SwipeableCard(
                        task = tasks[0],
                        onSwipeRight = { viewModel.claimTask(tasks[0]) },
                        onSwipeLeft = { viewModel.skipTask() },
                        onTap = {}
                    )
                }
            }
        }

        // Action buttons
        if (tasks.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(onClick = { viewModel.skipTask() }, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Filled.Close, "Skip", tint = Error)
                }
                FilledIconButton(
                    onClick = { viewModel.claimTask(tasks.firstOrNull() ?: return@FilledIconButton) },
                    modifier = Modifier.size(72.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = CyanDeep)
                ) {
                    Icon(Icons.Filled.Check, "Claim", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                FilledTonalIconButton(onClick = { /* share */ }, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Filled.Share, "Share", tint = Link)
                }
            }
        }
    }
}

@Composable
fun SwipeableCard(task: Task, onSwipeRight: () -> Unit, onSwipeLeft: () -> Unit, onTap: () -> Unit) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    val animatedOffset by animateFloatAsState(offsetX, spring(dampingRatio = 0.8f))
    val rotation = animatedOffset / 40f

    Card(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .fillMaxHeight(0.85f)
            .offset { IntOffset(animatedOffset.roundToInt(), 0) }
            .graphicsLayer { rotationZ = rotation }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        when {
                            offsetX > 200f -> { onSwipeRight(); offsetX = 0f }
                            offsetX < -200f -> { onSwipeLeft(); offsetX = 0f }
                            else -> offsetX = 0f
                        }
                    },
                    onHorizontalDrag = { _, dragAmount -> offsetX += dragAmount }
                )
            },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        TaskCardContent(task)
    }
}

@Composable
fun TaskCard(task: Task, scale: Float = 1f, alpha: Float = 1f) {
    Card(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .fillMaxHeight(0.85f)
            .graphicsLayer { scaleX = scale; scaleY = scale; this.alpha = alpha },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) { TaskCardContent(task) }
}

@Composable
fun TaskCardContent(task: Task) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        // Category + Urgent badge
        Row(verticalAlignment = Alignment.CenterVertically) {
            AssistChip(
                onClick = {},
                label = { Text(task.category, fontSize = 12.sp) },
                shape = RoundedCornerShape(8.dp),
            )
            if (task.urgent == 1) {
                Spacer(Modifier.width(8.dp))
                AssistChip(
                    onClick = {},
                    label = { Text("⚡ Urgent", fontSize = 12.sp) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFFFFF0F0)),
                    shape = RoundedCornerShape(8.dp),
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Title
        Text(
            task.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )

        if (task.description.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(
                task.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.weight(1f))

        // Budget
        Text(
            "₹${task.budget}${if (task.maxClaimers > 1) "/person" else ""}",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = CyanDeep,
        )

        Spacer(Modifier.height(16.dp))

        // Info row
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.LocationOn, null, Modifier.size(16.dp), tint = Muted)
            Spacer(Modifier.width(4.dp))
            Text(task.location, style = MaterialTheme.typography.bodySmall, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (task.distance != null) {
                Spacer(Modifier.width(8.dp))
                Text("${if (task.distance < 1) "${(task.distance * 1000).toInt()} m" else "%.1f km".format(task.distance)}", style = MaterialTheme.typography.labelMedium, color = Link, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Schedule, null, Modifier.size(16.dp), tint = Muted)
            Spacer(Modifier.width(4.dp))
            Text(task.deadline, style = MaterialTheme.typography.bodySmall, color = Muted)
            Spacer(Modifier.weight(1f))
            if (task.posterVerified) {
                Text("✓ Verified", style = MaterialTheme.typography.labelSmall, color = Link)
            }
        }
    }
}
