package com.pizza.mobileapp.screens.loading.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pizza.mobileapp.R
import com.pizza.mobileapp.ui.navigation.LocalNavigator
import com.pizza.mobileapp.ui.theme.AppTheme
import de.palm.composestateevents.EventEffect
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

@Suppress("MagicNumber", "LongMethod")
@Composable
fun LoadingScreen(viewModel: LoadingScreenViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val navigator = LocalNavigator.current
    val resources = LocalResources.current

    var visibleSlices by remember { mutableIntStateOf(0) }
    var loadingAnimFinished by remember { mutableStateOf(false) }
    val hidePizza = remember(loadingAnimFinished, state.loadingFinished) {
        loadingAnimFinished && state.loadingFinished
    }
    var changeColor by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    val backgroundColor by animateColorAsState(
        targetValue = if (changeColor) AppTheme.colors.highlight else AppTheme.colors.background,
        animationSpec = tween(800),
        finishedListener = { navigator.toMainScreen() }
    )
    val hideAnimScale by animateFloatAsState(
        targetValue = if (hidePizza) 0f else 1f,
        animationSpec = tween(800)
    )
    val hideAnimAlpha by animateFloatAsState(
        targetValue = if (hidePizza) 0f else 1f,
        animationSpec = tween(800)
    )

    LaunchedEffect(hidePizza) {
        if (hidePizza) {
            delay(500.milliseconds)
            changeColor = true
        }
    }

    LaunchedEffect(loadingAnimFinished) {
        if (!loadingAnimFinished) {
            visibleSlices = 0
            repeat(8) {
                delay(300.milliseconds)
                visibleSlices++
            }
            delay(300.milliseconds)
            loadingAnimFinished = true
        }
    }

    EventEffect(
        event = state.errorToastEvent,
        onConsumed = viewModel::errorToastEventConsumed
    ) {
        if (
            snackbarHostState.showSnackbar(
                message = resources.getString(R.string.unknown_error_message),
                actionLabel = resources.getString(R.string.reload),
                duration = SnackbarDuration.Indefinite
            ) == SnackbarResult.ActionPerformed
        ) {
            loadingAnimFinished = false
            viewModel.loadData()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = backgroundColor
    ) { innerPaddings ->
        Box(
            modifier = Modifier
                .padding(innerPaddings)
                .fillMaxSize()
                .padding(horizontal = 52.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(hideAnimScale)
                    .alpha(hideAnimAlpha)
                    .drawWithContent {
                        clipPath(
                            Path().apply {
                                moveTo(center.x, center.y)
                                arcTo(
                                    rect = Rect(Offset.Zero, size),
                                    startAngleDegrees = -315f,
                                    sweepAngleDegrees = visibleSlices * 45f,
                                    forceMoveTo = false
                                )
                                close()
                            }
                        ) { this@drawWithContent.drawContent() }
                    },
                painter = painterResource(R.drawable.splash_logo),
                contentDescription = "pizza_splash_logo",
                contentScale = ContentScale.FillWidth
            )
        }
    }
}
