package features.todo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A modern rating dialog with animated star selection and feedback text field.
 * Mirrors the Flutter RatingDialog but written natively in Compose Multiplatform.
 *
 * @param onDismiss Called when the user taps Skip or submits.
 */
@Composable
fun RatingDialog(onDismiss: () -> Unit) {
    var selectedRating by remember { mutableStateOf(0) }
    var feedback by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = { /* not dismissable by tapping outside */ },
        properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (showSuccess) {
                    // Success state
                    AnimatedVisibility(
                        visible = showSuccess,
                        enter = fadeIn() + scaleIn(animationSpec = tween(300))
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🎉", fontSize = 56.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Thank you!",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Your feedback helps us improve DoneFlow.",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    // Gradient top accent bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF5B86E5), Color(0xFF36D1DC)))
                            )
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    Text("⭐ How's Your Experience?", fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "We'd love to hear what you think about DoneFlow!",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    // Star Rating Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 1..5) {
                            val scale by animateFloatAsState(
                                targetValue = if (selectedRating >= i) 1.25f else 1f,
                                animationSpec = tween(150),
                                label = "star_scale_$i"
                            )
                            val color = if (selectedRating >= i) Color(0xFFFFC107) else Color(0xFFCBCBCB)
                            Icon(
                                imageVector = if (selectedRating >= i) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = "$i stars",
                                tint = color,
                                modifier = Modifier
                                    .size((32 * scale).dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { selectedRating = i }
                            )
                        }
                    }

                    // Rating label
                    Spacer(modifier = Modifier.height(10.dp))
                    val ratingLabel = when (selectedRating) {
                        1 -> "😞 Terrible"
                        2 -> "😕 Poor"
                        3 -> "😐 Okay"
                        4 -> "😊 Good"
                        5 -> "🤩 Excellent!"
                        else -> "Tap a star to rate"
                    }
                    Text(
                        text = ratingLabel,
                        fontSize = 13.sp,
                        color = if (selectedRating > 0) Color(0xFF5B86E5) else Color.Gray,
                        fontWeight = if (selectedRating > 0) FontWeight.SemiBold else FontWeight.Normal
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Feedback field
                    OutlinedTextField(
                        value = feedback,
                        onValueChange = { feedback = it },
                        placeholder = { Text("Share your feedback (optional)", fontSize = 13.sp, color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 3,
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Skip
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isSubmitting
                        ) {
                            Text("Skip")
                        }

                        // Submit
                        Button(
                            onClick = {
                                if (selectedRating == 0) return@Button
                                coroutineScope.launch {
                                    isSubmitting = true
                                    delay(600) // Simulate network call
                                    // TODO: send selectedRating and feedback to backend
                                    isSubmitting = false
                                    showSuccess = true
                                    delay(1800)
                                    onDismiss()
                                }
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF263238),
                                contentColor = Color(0xFFFFC107)
                            ),
                            enabled = !isSubmitting && selectedRating > 0
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFFFFC107)
                                )
                            } else {
                                Text("Submit", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
