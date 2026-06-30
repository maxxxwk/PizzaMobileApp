package com.pizza.mobileapp.screens.main.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.size.Size
import com.pizza.mobileapp.R
import com.pizza.mobileapp.data.api.models.Pizza
import com.pizza.mobileapp.ui.theme.AppTheme
import kotlin.math.absoluteValue
import kotlin.math.sqrt
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Suppress("MagicNumber", "LongMethod")
@Composable
fun MainScreen(viewModel: MainScreenViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(initialPage = state.currentPizzaIndex) {
        state.pizzas.size
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect(viewModel::selectPizza)
    }

    var isZoomed by remember { mutableStateOf(false) }
    var isDescriptionExpanded by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
    ) {
        val density = LocalDensity.current

        val screenHeight = maxHeight
        val screenWidth = maxWidth

        val circleDiameter = screenWidth * 1.62f
        val circleRadius = circleDiameter / 2f
        val circleRadiusPx = with(density) { circleRadius.toPx() }
        val dxPx = with(density) { 94.dp.toPx() }
        val dyPx = sqrt((circleRadiusPx * circleRadiusPx - dxPx * dxPx).coerceAtLeast(0f))
        val deltaY = with(density) { (circleRadiusPx - dyPx).toDp() }

        val bgCircleOffset = screenHeight * 0.64f - circleDiameter
        val topBarHeight = 84.dp
        val gapAfterTopBar = 36.dp
        val pagerRestingHeight = 274.dp
        val sizeRowBoxHeight = 64.dp + deltaY

        val pagerToSizeRowSpacer = (
                (bgCircleOffset + circleDiameter) -
                        topBarHeight - gapAfterTopBar - pagerRestingHeight - sizeRowBoxHeight
                ).coerceAtLeast(0.dp)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = bgCircleOffset)
                .requiredSize(circleDiameter)
                .background(color = AppTheme.colors.highlight, CircleShape)
        )

        Column(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = !isZoomed
            ) {
                Column {
                    MainScreenTopBar(
                        pizzaName = state.pizzas.getOrNull(state.currentPizzaIndex)?.name.orEmpty()
                    )
                    Spacer(modifier = Modifier.height(gapAfterTopBar))
                }
            }
            PizzasPager(
                pagerState = pagerState,
                pizzas = state.pizzas,
                currentPizzaSize = state.currentPizzaSize,
                isZoomed = isZoomed,
                onZoomChanged = { isZoomed = it },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(pagerToSizeRowSpacer))
            Box(
                modifier = Modifier
                    .fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter
            ) {
                Image(
                    painter = painterResource(R.drawable.banana),
                    contentDescription = "banana",
                    modifier = Modifier
                        .height(97.dp)
                        .width(63.dp)
                        .align(Alignment.BottomCenter)
                        .offset(y = (-24).dp)
                )

                SizeButton(
                    isSelected = state.currentPizzaSize == "S",
                    size = "S",
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.BottomCenter)
                        .offset(x = (-94).dp, y = -deltaY),
                    onClick = { viewModel.selectSize("S") }
                )
                SizeButton(
                    isSelected = state.currentPizzaSize == "M",
                    size = "M",
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.BottomCenter),
                    onClick = { viewModel.selectSize("M") }
                )
                SizeButton(
                    isSelected = state.currentPizzaSize == "L",
                    size = "L",
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.BottomCenter)
                        .offset(x = 94.dp, y = -deltaY),
                    onClick = { viewModel.selectSize("L") }
                )
            }
            Spacer(Modifier.height(21.dp))
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isDescriptionExpanded) {
                            Modifier.wrapContentHeight()
                        } else {
                            Modifier.weight(1f)
                        }
                    )
                    .padding(horizontal = 40.dp)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = { isDescriptionExpanded = !isDescriptionExpanded }
                    ),
                text = state.pizzas.getOrNull(state.currentPizzaIndex)?.description.orEmpty(),
                style = AppTheme.textStyles.body,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                color = AppTheme.colors.active,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(40.dp))
            OrderBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 25.dp, end = 25.dp, bottom = 24.dp),
                count = state.pizzaCount,
                price = state.price,
                incrementCount = viewModel::incrementCount,
                decrementCount = viewModel::decrementCount
            )
            Spacer(Modifier.height(57.dp))
        }
    }
}

@Suppress("MagicNumber", "LongMethod", "LongParameterList")
@Composable
private fun PizzasPager(
    pagerState: PagerState,
    pizzas: List<Pizza>,
    currentPizzaSize: String,
    isZoomed: Boolean,
    modifier: Modifier = Modifier,
    onZoomChanged: (Boolean) -> Unit,
) {
    val zoomProgress by animateFloatAsState(
        targetValue = if (isZoomed) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ZoomAnimation"
    )

    val context = LocalContext.current
    val density = LocalDensity.current
    val containerSize = LocalWindowInfo.current.containerSize
    val scope = rememberCoroutineScope()

    val screenWidth = with(density) { containerSize.width.toDp() }
    val screenHeight = with(density) { containerSize.height.toDp() }
    val maxPizzaContainerSize = 274.dp
    val currentContainerHeight = androidx.compose.ui.unit.lerp(
        start = maxPizzaContainerSize,
        stop = screenHeight,
        fraction = zoomProgress
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        HorizontalPager(
            modifier = Modifier
                .height(currentContainerHeight)
                .zIndex(if (isZoomed) 1f else 0f),
            state = pagerState,
            pageSize = PageSize.Fill,
            contentPadding = PaddingValues(horizontal = (screenWidth - maxPizzaContainerSize) / 2f),
            beyondViewportPageCount = 1,
            overscrollEffect = null,
            userScrollEnabled = !isZoomed
        ) { page ->
            val isCurrentPage = page == pagerState.currentPage

            val imageRequest = remember(pizzas[page].imageUrl) {
                ImageRequest.Builder(context)
                    .data(pizzas[page].imageUrl)
                    .size(Size.ORIGINAL)
                    .crossfade(true)
                    .diskCacheKey(pizzas[page].imageUrl)
                    .memoryCacheKey(pizzas[page].imageUrl)
                    .build()
            }

            val targetCenterScale = when (currentPizzaSize) {
                "S" -> 196f / 274f
                "M" -> 244f / 274f
                else -> 1f
            }
            val centerScale by animateFloatAsState(
                targetValue = targetCenterScale,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "PizzaSize"
            )

            AsyncImage(
                modifier = Modifier
                    .size(maxPizzaContainerSize)
                    .graphicsLayer {
                        val rawOffset =
                            (page - pagerState.currentPage) - pagerState.currentPageOffsetFraction
                        val fraction = (1f - rawOffset.absoluteValue.coerceIn(0f, 1f))
                        val baseScale = lerp(80f / 274f, centerScale, fraction)

                        if (isCurrentPage) {
                            val finalScale = lerp(baseScale, 956f / 274f, zoomProgress)
                            scaleX = finalScale
                            scaleY = finalScale
                            val baseTranslationX =
                                rawOffset * ((screenWidth.toPx() / 2f) - maxPizzaContainerSize.toPx())
                            translationX = lerp(baseTranslationX, 0f, zoomProgress)
                        } else {
                            scaleX = baseScale * (1f - zoomProgress)
                            scaleY = baseScale * (1f - zoomProgress)
                            alpha = 1f - zoomProgress
                            translationX =
                                rawOffset * ((screenWidth.toPx() / 2f) - maxPizzaContainerSize.toPx())
                        }
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (!isCurrentPage) {
                            scope.launch { pagerState.animateScrollToPage(page) }
                        } else if (isZoomed) {
                            onZoomChanged(false)
                        }
                    },
                model = imageRequest,
                contentDescription = null,
                contentScale = ContentScale.Fit
            )
        }
        if (zoomProgress < 1f) {
            Image(
                modifier = Modifier
                    .size(88.dp)
                    .graphicsLayer { alpha = 1f - zoomProgress }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onZoomChanged(true) },
                painter = painterResource(R.drawable.ic_zoom),
                contentDescription = "zoom"
            )
        }
    }
}

@Composable
private fun SizeButton(
    isSelected: Boolean,
    size: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .then(
                if (isSelected) {
                    Modifier
                        .border(
                            width = 2.dp,
                            color = AppTheme.colors.background,
                            shape = CircleShape
                        )
                        .background(
                            color = AppTheme.colors.active,
                            shape = CircleShape
                        )
                } else {
                    Modifier
                        .dropShadow(
                            shape = CircleShape,
                            shadow = Shadow(
                                radius = 8.dp,
                                offset = DpOffset(0.dp, 2.dp),
                                color = AppTheme.colors.active.copy(alpha = 0.15f)
                            )
                        )
                        .background(color = AppTheme.colors.background, shape = CircleShape)
                }
            )
            .clickable(
                onClick = onClick,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = size,
            style = AppTheme.textStyles.heading2,
            fontSize = 18.sp,
            color = if (isSelected) AppTheme.colors.background else AppTheme.colors.active
        )
    }
}

@Suppress("LongMethod")
@Composable
private fun OrderBar(
    count: Int,
    price: Double,
    modifier: Modifier = Modifier,
    incrementCount: () -> Unit,
    decrementCount: () -> Unit
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val countBgColor = AppTheme.colors.highlight
        Row(
            modifier = Modifier
                .width(143.dp)
                .height(48.dp)
                .drawBehind {
                    drawRect(
                        color = countBgColor,
                        topLeft = Offset(x = 24.dp.toPx(), y = 0f),
                        size = androidx.compose.ui.geometry.Size(
                            width = 95.dp.toPx(),
                            height = 48.dp.toPx()
                        )
                    )
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleButton(
                modifier = Modifier.size(48.dp),
                iconResId = R.drawable.ic_minus,
                onClick = decrementCount
            )
            Text(
                modifier = Modifier.width(47.dp),
                text = count.toString(),
                style = AppTheme.textStyles.heading2,
                fontWeight = FontWeight.ExtraBold,
                color = AppTheme.colors.active,
                textAlign = TextAlign.Center
            )
            CircleButton(
                modifier = Modifier.size(48.dp),
                iconResId = R.drawable.ic_plus,
                onClick = incrementCount
            )
        }
        Text(
            text = stringResource(R.string.price, price),
            style = AppTheme.textStyles.heading2,
            fontWeight = FontWeight.ExtraBold,
            color = AppTheme.colors.active,
            textAlign = TextAlign.Center
        )
        Text(
            modifier = Modifier
                .background(
                    color = AppTheme.colors.accent,
                    shape = CircleShape
                )
                .padding(vertical = 12.dp, horizontal = 24.dp),
            text = stringResource(R.string.add),
            style = AppTheme.textStyles.heading2,
            fontWeight = FontWeight.ExtraBold,
            color = AppTheme.colors.background,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MainScreenTopBar(
    pizzaName: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        CircleButton(
            modifier = Modifier.size(48.dp),
            iconResId = R.drawable.ic_back,
            onClick = {}
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .height(43.dp)
                .offset(y = (-5).dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.pizzas),
                style = AppTheme.textStyles.minCaption,
                color = AppTheme.colors.active.copy(alpha = 0.7f)
            )
            AnimatedContent(
                targetState = pizzaName,
                transitionSpec = {
                    slideInHorizontally(tween()) { it } + fadeIn(tween()) togetherWith
                            fadeOut(tween()) + slideOutHorizontally(tween()) { it }
                }
            ) {
                Text(
                    text = it,
                    style = AppTheme.textStyles.heading2,
                    color = AppTheme.colors.active
                )
            }
        }

        CircleButton(
            modifier = Modifier.size(48.dp),
            iconResId = R.drawable.ic_heart,
            onClick = {}
        )
    }
}

@Composable
private fun CircleButton(
    modifier: Modifier = Modifier,
    @DrawableRes iconResId: Int,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .dropShadow(
                shape = CircleShape,
                shadow = Shadow(
                    radius = 8.dp,
                    offset = DpOffset(0.dp, 2.dp),
                    color = AppTheme.colors.active.copy(alpha = 0.15f)
                )
            )
            .background(color = AppTheme.colors.background, shape = CircleShape)
            .clickable(
                onClick = onClick,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = null,
            tint = AppTheme.colors.active
        )
    }
}
