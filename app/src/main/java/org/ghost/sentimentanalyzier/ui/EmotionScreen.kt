package org.ghost.sentimentanalyzier.ui


import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.Scroll
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
//import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import org.ghost.sentimentanalyzier.R

@Composable
fun EmotionScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val viewModel = remember { EmotionViewModel(context) }
    val state by viewModel.uiState

    // Permission Launcher
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) viewModel.toggleRecording()
        }
    )

    // Dynamic Color based on Emotion
    val emotionColor by animateColorAsState(
        targetValue = when (state.currentEmotion) {
            "Happy" -> Color(0xFFFFD700) // Gold
            "Angry" -> Color(0xFFFF4444) // Red
            "Sad" -> Color(0xFF4287f5)   // Blue
            "Fear" -> Color(0xFF9C27B0)  // Purple
            "Neutral" -> Color(0xFF888888)
            else -> MaterialTheme.colorScheme.primary
        }, label = "color"
    )

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // Header
            Text(
                text = "Voice Sentiment",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Main Emotion Card
            EmotionDisplayCard(state.currentEmotion, emotionColor, state.isRecording)

            // Chart Section
            ChartSection(viewModel.modelProducer, emotionColor)

            Spacer(modifier = Modifier.weight(1f))

            // Recording Button
            RecordButton(
                isRecording = state.isRecording,
                onClick = {
                    launcher.launch(Manifest.permission.RECORD_AUDIO)
                }
            )
        }
    }
}

@Composable
fun EmotionDisplayCard(emotion: String, color: Color, isRecording: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f))
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (isRecording) {
                    PulsingIndicator(color)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Text(
                    text = emotion,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
                Text(
                    text = if (isRecording) "Analyzing Live..." else "Tap Mic to Start",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ChartSection(modelProducer: CartesianChartModelProducer, lineColor: Color) {
    // Custom Formatter to turn 0, 1, 2... into "Neutral", "Happy", etc.
    val emotionFormatter = remember {
        CartesianValueFormatter { _, value, _ ->
            EmotionViewModel.getLabelForLevel(value.toFloat())
        }
    }

    val scrollState = rememberVicoScrollState(
        initialScroll = Scroll.Absolute.End
    )
    LaunchedEffect(modelProducer) {
        scrollState.scroll(Scroll.Absolute.End)
    }


    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Emotion Timeline",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp), // Slightly taller for labels
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.5f))
        ) {
            CartesianChartHost(
                chart = rememberCartesianChart(
                    rememberLineCartesianLayer(),
                    startAxis = VerticalAxis.rememberStart(
                        valueFormatter = emotionFormatter,
                        itemPlacer = VerticalAxis.ItemPlacer.step(step = { 1.0 }) // Ensure we step by 1 to hit our integer keys
                    ),
                    bottomAxis = HorizontalAxis.rememberBottom(),
                ),
                modelProducer = modelProducer,
                scrollState = scrollState,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
fun RecordButton(isRecording: Boolean, onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRecording) 1.2f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ), label = "scale"
    )

    Box(
        modifier = Modifier
            .size(80.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = if (isRecording)
                        listOf(Color(0xFFFF5252), Color(0xFFC90000))
                    else
                        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                )
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = if (isRecording) painterResource(R.drawable.stop_circle) else painterResource(R.drawable.mic),
            contentDescription = "Record",
            tint = Color.White,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
fun PulsingIndicator(color: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "alpha"
    )

    Icon(
        painter = painterResource(id = R.drawable.pulse),
        contentDescription = null,
        tint = color.copy(alpha = alpha),
        modifier = Modifier.size(48.dp)
    )
}
