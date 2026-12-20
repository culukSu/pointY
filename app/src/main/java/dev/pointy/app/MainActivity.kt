package dev.pointy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF7CC7FF))) {
                Surface(
                    modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                    color = Color(0xFF101418)
                ) {
                    var showExperimental by remember { mutableStateOf(false) }
                    if (showExperimental) {
                        ExperimentalOverlayScreen(onBack = { showExperimental = false })
                    } else {
                        PointerScreen(onExperimentalClick = { showExperimental = true })
                    }
                }
            }
        }
    }
}

@Composable
fun PointerScreen(onExperimentalClick: () -> Unit) {
    val context = LocalContext.current
    var pointerColor by remember {
        mutableStateOf(Color(PointerSettingsStore.pointerColor(context)))
    }
    var pointerRadius by remember {
        mutableFloatStateOf(PointerSettingsStore.pointerRadiusDp(context))
    }
    var trailDurationMillis by remember {
        mutableLongStateOf(PointerSettingsStore.trailDurationMillis(context))
    }
    var trailEnabled by remember {
        mutableStateOf(PointerSettingsStore.isTrailEnabled(context))
    }
    var pressureRingEnabled by remember {
        mutableStateOf(PointerSettingsStore.isPressureRingEnabled(context))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.input_hint),
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1B232B))
                .padding(16.dp),
            color = Color(0xFFD7E3ED)
        )
        AndroidView(
            factory = { context -> PointerInputView(context) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
        PointerSettingsPanel(
            pointerColor = pointerColor,
            onColorChange = { color ->
                pointerColor = color
                PointerSettingsStore.setPointerColor(
                    context,
                    color.toArgb().toLong() and 0xFFFFFFFFL
                )
            },
            pointerRadius = pointerRadius,
            onRadiusChange = { radius ->
                pointerRadius = radius
                PointerSettingsStore.setPointerRadiusDp(context, radius)
            },
            trailDurationMillis = trailDurationMillis,
            onTrailDurationChange = { duration ->
                trailDurationMillis = duration
                PointerSettingsStore.setTrailDurationMillis(context, duration)
            },
            trailEnabled = trailEnabled,
            onTrailEnabledChange = { enabled ->
                trailEnabled = enabled
                PointerSettingsStore.setTrailEnabled(context, enabled)
            },
            pressureRingEnabled = pressureRingEnabled,
            onPressureRingEnabledChange = { enabled ->
                pressureRingEnabled = enabled
                PointerSettingsStore.setPressureRingEnabled(context, enabled)
            },
            onExperimentalClick = onExperimentalClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PointerSettingsPanel(
    pointerColor: Color,
    onColorChange: (Color) -> Unit,
    pointerRadius: Float,
    onRadiusChange: (Float) -> Unit,
    trailDurationMillis: Long,
    onTrailDurationChange: (Long) -> Unit,
    trailEnabled: Boolean,
    onTrailEnabledChange: (Boolean) -> Unit,
    pressureRingEnabled: Boolean,
    onPressureRingEnabledChange: (Boolean) -> Unit,
    onExperimentalClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xFF1B232B))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.pointer_settings),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
        Text(
            text = stringResource(R.string.pointer_color),
            color = Color(0xFFD7E3ED)
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ColorChoice(
                color = Color(0xFF7CC7FF),
                label = stringResource(R.string.color_blue),
                selected = pointerColor == Color(0xFF7CC7FF),
                onClick = { onColorChange(Color(0xFF7CC7FF)) }
            )
            ColorChoice(
                color = Color(0xFF80E1A1),
                label = stringResource(R.string.color_green),
                selected = pointerColor == Color(0xFF80E1A1),
                onClick = { onColorChange(Color(0xFF80E1A1)) }
            )
            ColorChoice(
                color = Color(0xFFFFB36B),
                label = stringResource(R.string.color_orange),
                selected = pointerColor == Color(0xFFFFB36B),
                onClick = { onColorChange(Color(0xFFFFB36B)) }
            )
            ColorChoice(
                color = Color(0xFFD3A4FF),
                label = stringResource(R.string.color_purple),
                selected = pointerColor == Color(0xFFD3A4FF),
                onClick = { onColorChange(Color(0xFFD3A4FF)) }
            )
        }
        Text(
            text = stringResource(R.string.pointer_size),
            color = Color(0xFFD7E3ED)
        )
        Slider(
            value = pointerRadius,
            onValueChange = onRadiusChange,
            valueRange = PointerSettingsStore.MIN_POINTER_RADIUS_DP..
                PointerSettingsStore.MAX_POINTER_RADIUS_DP,
            steps = 5
        )
        Text(
            text = stringResource(R.string.trail_duration_format, trailDurationMillis),
            color = Color(0xFFD7E3ED)
        )
        Slider(
            value = trailDurationMillis.toFloat(),
            onValueChange = { duration -> onTrailDurationChange(duration.toLong()) },
            valueRange = PointerSettingsStore.MIN_TRAIL_DURATION_MS.toFloat()..
                PointerSettingsStore.MAX_TRAIL_DURATION_MS.toFloat()
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.movement_trail),
                modifier = Modifier.weight(1f),
                color = Color(0xFFD7E3ED)
            )
            Switch(
                checked = trailEnabled,
                onCheckedChange = onTrailEnabledChange
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.pressure_ring),
                modifier = Modifier.weight(1f),
                color = Color(0xFFD7E3ED)
            )
            Switch(
                checked = pressureRingEnabled,
                onCheckedChange = onPressureRingEnabledChange
            )
        }
        TextButton(
            onClick = onExperimentalClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.experimental_open))
        }
    }
}

@Composable
private fun ColorChoice(
    color: Color,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .background(color, CircleShape)
            )
        }
    )
}
