package com.tulibun.app.ui.components

import android.animation.ValueAnimator
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import com.tulibun.app.R
import com.tulibun.app.ui.navigation.Routes
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.BottomBarShape
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.DeepPinkDark
import com.tulibun.app.ui.theme.Dimensions
import com.tulibun.app.ui.theme.InkSoft
import com.tulibun.app.ui.theme.PureWhite
import com.tulibun.app.ui.theme.ScreenMiddle
import com.tulibun.app.ui.theme.SoftPink
import com.tulibun.app.ui.theme.SoftPinkTint
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private enum class NavIcon { HOME, STATS, BUDGET, SETTINGS }

private data class TabBounds(val left: Float, val width: Float) {
    val center: Float get() = left + width / 2f
}

internal object BottomNavMotion {
    const val PILL_DAMPING = 0.68f
    const val PILL_STIFFNESS = 340f
    const val PILL_HORIZONTAL_INSET_DP = 8f
    const val PILL_HEIGHT_DP = 56f

    const val ICON_POP_SCALE = 1.15f
    const val ICON_DAMPING = 0.58f
    const val ICON_STIFFNESS = 760f
    const val COLOR_CHANGE_MS = 200

    const val BUNNY_SIZE_DP = 32f
    const val BUNNY_VISIBLE_FRACTION = 0.60f
    const val BUNNY_JUMP_HEIGHT_DP = 14f
    const val BUNNY_JUMP_UP_MS = 120
    const val BUNNY_JUMP_DOWN_MS = 180
    const val BUNNY_LAND_SCALE_Y = 0.90f
    const val BUNNY_LAND_MS = 75
    const val BUNNY_WIGGLE_DEGREES = 6f
    const val BUNNY_WIGGLE_BEAT_MS = 62

    const val ADD_PRESS_SCALE = 0.92f
    const val ADD_BOUNCE_LOW = 0.90f
    const val ADD_BOUNCE_HIGH = 1.10f
    const val ADD_SPRING_DAMPING = 0.56f
    const val ADD_SPRING_STIFFNESS = 700f
    const val ADD_ROTATION_HALF_MS = 110
}

@Composable
fun BottomNavBar(selectedRoute: String, onNavigate: (String) -> Unit, onAdd: () -> Unit) {
    val addDescription = stringResource(R.string.nav_add_content_description)
    val animationsEnabled = rememberAnimationsEnabled()
    val density = LocalDensity.current
    val tabBounds = remember { mutableStateMapOf<String, TabBounds>() }
    var barCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val pillLeft = remember { Animatable(0f) }
    val pillWidth = remember { Animatable(0f) }
    val bunnyCenter = remember { Animatable(0f) }
    val bunnyJump = remember { Animatable(0f) }
    val bunnyRotation = remember { Animatable(0f) }
    val bunnyScaleY = remember { Animatable(1f) }
    var hasInitialPosition by remember { mutableStateOf(false) }
    val targetBounds = tabBounds[selectedRoute]
    val pillInsetPx = with(density) { BottomNavMotion.PILL_HORIZONTAL_INSET_DP.dp.toPx() }
    val targetPillLeft = targetBounds?.let { it.left + pillInsetPx } ?: 0f
    val targetPillWidth = targetBounds?.let { (it.width - 2f * pillInsetPx).coerceAtLeast(0f) } ?: 0f
    LaunchedEffect(selectedRoute, targetBounds, animationsEnabled) {
        val bounds = targetBounds ?: return@LaunchedEffect
        if (!hasInitialPosition) {
            pillLeft.snapTo(targetPillLeft)
            pillWidth.snapTo(targetPillWidth)
            bunnyCenter.snapTo(bounds.center)
            hasInitialPosition = true
            return@LaunchedEffect
        }
        if (!animationsEnabled) {
            pillLeft.snapTo(targetPillLeft)
            pillWidth.snapTo(targetPillWidth)
            bunnyCenter.snapTo(bounds.center)
            bunnyJump.snapTo(0f)
            bunnyRotation.snapTo(0f)
            bunnyScaleY.snapTo(1f)
            return@LaunchedEffect
        }

        coroutineScope {
            launch {
                pillLeft.animateTo(
                    targetPillLeft,
                    spring(BottomNavMotion.PILL_DAMPING, BottomNavMotion.PILL_STIFFNESS),
                )
            }
            launch {
                pillWidth.animateTo(
                    targetPillWidth,
                    spring(BottomNavMotion.PILL_DAMPING, BottomNavMotion.PILL_STIFFNESS),
                )
            }
            launch {
                bunnyCenter.animateTo(
                    bounds.center,
                    spring(BottomNavMotion.PILL_DAMPING, BottomNavMotion.PILL_STIFFNESS),
                )
            }
            launch {
                bunnyJump.animateTo(
                    -with(density) { BottomNavMotion.BUNNY_JUMP_HEIGHT_DP.dp.toPx() },
                    tween(BottomNavMotion.BUNNY_JUMP_UP_MS),
                )
                bunnyJump.animateTo(0f, tween(BottomNavMotion.BUNNY_JUMP_DOWN_MS))
            }
            launch {
                val beat = BottomNavMotion.BUNNY_WIGGLE_BEAT_MS
                val swing = BottomNavMotion.BUNNY_WIGGLE_DEGREES
                bunnyRotation.animateTo(swing, tween(beat))
                bunnyRotation.animateTo(-swing, tween(beat))
                bunnyRotation.animateTo(swing * 0.55f, tween(beat))
                bunnyRotation.animateTo(0f, tween(beat))
            }
            launch {
                kotlinx.coroutines.delay(
                    (BottomNavMotion.BUNNY_JUMP_UP_MS + BottomNavMotion.BUNNY_JUMP_DOWN_MS - BottomNavMotion.BUNNY_LAND_MS).toLong(),
                )
                bunnyScaleY.animateTo(BottomNavMotion.BUNNY_LAND_SCALE_Y, tween(BottomNavMotion.BUNNY_LAND_MS / 2))
                bunnyScaleY.animateTo(1f, tween(BottomNavMotion.BUNNY_LAND_MS / 2))
            }
        }
    }

    Box(
        Modifier.fillMaxWidth()
            .shadow(Dimensions.dp8, BottomBarShape, clip = false)
            .onGloballyPositioned { barCoordinates = it },
    ) {
        // This child establishes the same system-bar inset and content height as the static bar.
        Spacer(Modifier.fillMaxWidth().navigationBarsPadding().height(Dimensions.dp70))

        if (hasInitialPosition) {
            BunnyPeek(
                centerX = bunnyCenter.value,
                jumpOffsetY = bunnyJump.value,
                rotationDegrees = bunnyRotation.value,
                scaleY = bunnyScaleY.value,
                visibleFraction = BottomNavMotion.BUNNY_VISIBLE_FRACTION,
                modifier = Modifier.matchParentSize(),
            )
        }

        Box(Modifier.matchParentSize().background(PureWhite, BottomBarShape))
        Box(Modifier.matchParentSize().border(Dimensions.dp1_5, Border, BottomBarShape))

        Box(Modifier.fillMaxWidth().height(Dimensions.dp70)) {
            if (hasInitialPosition) {
                Canvas(
                    Modifier.align(Alignment.CenterStart)
                        .fillMaxWidth()
                        .height(BottomNavMotion.PILL_HEIGHT_DP.dp)
                        .graphicsLayer {
                            translationX = pillLeft.value
                        },
                ) {
                    val borderWidth = Dimensions.dp1.toPx()
                    val animatedWidth = pillWidth.value.coerceIn(0f, size.width)
                    drawRoundRect(
                        color = SoftPinkTint,
                        size = Size(animatedWidth, size.height),
                        cornerRadius = CornerRadius(size.height / 2f),
                    )
                    drawRoundRect(
                        color = SoftPink,
                        topLeft = Offset(borderWidth / 2f, borderWidth / 2f),
                        size = Size((animatedWidth - borderWidth).coerceAtLeast(0f), size.height - borderWidth),
                        cornerRadius = CornerRadius((size.height - borderWidth) / 2f),
                        style = Stroke(borderWidth),
                    )
                }
            }

            Row(Modifier.fillMaxWidth().height(Dimensions.dp70), verticalAlignment = Alignment.CenterVertically) {
                NavItem(
                    Routes.HOME, R.string.tab_home, NavIcon.HOME, selectedRoute == Routes.HOME,
                    Modifier.weight(1f), animationsEnabled,
                    onPositioned = { coordinates -> updateTabBounds(Routes.HOME, coordinates, barCoordinates, tabBounds) },
                ) { onNavigate(Routes.HOME) }
                NavItem(
                    Routes.STATS, R.string.tab_stats, NavIcon.STATS, selectedRoute == Routes.STATS,
                    Modifier.weight(1f), animationsEnabled,
                    onPositioned = { coordinates -> updateTabBounds(Routes.STATS, coordinates, barCoordinates, tabBounds) },
                ) { onNavigate(Routes.STATS) }
                Spacer(Modifier.width(Dimensions.dp68))
                NavItem(
                    Routes.BUDGET, R.string.tab_budget, NavIcon.BUDGET, selectedRoute == Routes.BUDGET,
                    Modifier.weight(1f), animationsEnabled,
                    onPositioned = { coordinates -> updateTabBounds(Routes.BUDGET, coordinates, barCoordinates, tabBounds) },
                ) { onNavigate(Routes.BUDGET) }
                NavItem(
                    Routes.SETTINGS, R.string.tab_settings, NavIcon.SETTINGS, selectedRoute == Routes.SETTINGS,
                    Modifier.weight(1f), animationsEnabled,
                    onPositioned = { coordinates -> updateTabBounds(Routes.SETTINGS, coordinates, barCoordinates, tabBounds) },
                ) { onNavigate(Routes.SETTINGS) }
            }

            AddButton(
                addDescription,
                animationsEnabled,
                Modifier.align(Alignment.TopCenter).offset(y = -Dimensions.dp16).size(Dimensions.dp56),
                onAdd,
            )
        }
    }
}

@Composable
private fun NavItem(
    route: String,
    labelRes: Int,
    icon: NavIcon,
    selected: Boolean,
    modifier: Modifier,
    animationsEnabled: Boolean,
    onPositioned: (LayoutCoordinates) -> Unit,
    onClick: () -> Unit,
) {
    val color by animateColorAsState(
        targetValue = if (selected) DeepPinkDark else InkSoft,
        animationSpec = tween(BottomNavMotion.COLOR_CHANGE_MS),
        label = "bottomNavTabColor",
    )
    val iconScale = remember { Animatable(1f) }
    var wasSelected by remember { mutableStateOf(selected) }

    LaunchedEffect(selected, animationsEnabled) {
        if (!animationsEnabled) {
            iconScale.snapTo(1f)
        } else if (selected && !wasSelected) {
            iconScale.snapTo(1f)
            iconScale.animateTo(
                BottomNavMotion.ICON_POP_SCALE,
                spring(BottomNavMotion.ICON_DAMPING, BottomNavMotion.ICON_STIFFNESS),
            )
            iconScale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, BottomNavMotion.ICON_STIFFNESS))
        } else if (!selected) {
            iconScale.snapTo(1f)
        }
        wasSelected = selected
    }

    val label = stringResource(labelRes)
    androidx.compose.foundation.layout.Column(
        modifier = modifier.height(Dimensions.dp60)
            .onGloballyPositioned(onPositioned)
            .semantics {
                contentDescription = label
                this.selected = selected
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        NavGlyph(icon, color, Modifier.graphicsLayer {
            scaleX = iconScale.value
            scaleY = iconScale.value
        })
        Spacer(Modifier.height(Dimensions.dp3))
        Text(label, color = color, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun AddButton(contentDescription: String, animationsEnabled: Boolean, modifier: Modifier, onAdd: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressedScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (animationsEnabled && isPressed) BottomNavMotion.ADD_PRESS_SCALE else 1f,
        animationSpec = spring(BottomNavMotion.ADD_SPRING_DAMPING, BottomNavMotion.ADD_SPRING_STIFFNESS),
        label = "bottomNavAddPressedScale",
    )
    val bounceScale = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier
            .graphicsLayer {
                val scale = if (animationsEnabled) pressedScale * bounceScale.value else 1f
                scaleX = scale
                scaleY = scale
                rotationZ = if (animationsEnabled) rotation.value else 0f
            }
            .shadow(Dimensions.dp8, CircleShape)
            .background(DeepPink, CircleShape)
            .border(Dimensions.dp4, ScreenMiddle, CircleShape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = {
                onAdd()
                scope.launch {
                    if (!animationsEnabled) {
                        bounceScale.snapTo(1f)
                        rotation.snapTo(0f)
                    } else {
                        coroutineScope {
                            launch {
                                bounceScale.animateTo(
                                    BottomNavMotion.ADD_BOUNCE_LOW,
                                    spring(BottomNavMotion.ADD_SPRING_DAMPING, BottomNavMotion.ADD_SPRING_STIFFNESS),
                                )
                                bounceScale.animateTo(
                                    BottomNavMotion.ADD_BOUNCE_HIGH,
                                    spring(BottomNavMotion.ADD_SPRING_DAMPING, BottomNavMotion.ADD_SPRING_STIFFNESS),
                                )
                                bounceScale.animateTo(
                                    1f,
                                    spring(Spring.DampingRatioMediumBouncy, BottomNavMotion.ADD_SPRING_STIFFNESS),
                                )
                            }
                            launch {
                                rotation.animateTo(90f, tween(BottomNavMotion.ADD_ROTATION_HALF_MS))
                                rotation.animateTo(0f, tween(BottomNavMotion.ADD_ROTATION_HALF_MS))
                            }
                        }
                    }
                }
            })
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(Dimensions.dp24)) {
            val s = size.minDimension
            drawLine(PureWhite, Offset(s * .5f, s * .16f), Offset(s * .5f, s * .84f), Dimensions.dp2_5.toPx(), cap = StrokeCap.Round)
            drawLine(PureWhite, Offset(s * .16f, s * .5f), Offset(s * .84f, s * .5f), Dimensions.dp2_5.toPx(), cap = StrokeCap.Round)
        }
    }
}

@Composable
private fun NavGlyph(icon: NavIcon, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(Dimensions.dp22)) {
        val scale = size.minDimension / 24f
        fun p(x: Float, y: Float) = Offset(x * scale, y * scale)
        fun line(points: List<Pair<Float, Float>>, close: Boolean = false) {
            val path = Path().apply {
                moveTo(points.first().first * scale, points.first().second * scale)
                points.drop(1).forEach { lineTo(it.first * scale, it.second * scale) }
                if (close) close()
            }
            drawPath(path, color, style = Stroke(width = Dimensions.dp1_8.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        when (icon) {
            NavIcon.HOME -> {
                line(listOf(3f to 10f, 12f to 3f, 21f to 10f))
                line(listOf(5f to 9f, 5f to 20f, 19f to 20f, 19f to 9f))
                line(listOf(10f to 20f, 10f to 14f, 14f to 14f, 14f to 20f))
            }
            NavIcon.STATS -> {
                line(listOf(4f to 20f, 4f to 4f))
                line(listOf(4f to 20f, 21f to 20f))
                line(listOf(7f to 16f, 11f to 12f, 14f to 15f, 20f to 8f))
            }
            NavIcon.BUDGET -> {
                line(listOf(4f to 7f, 20f to 7f, 20f to 20f, 4f to 20f, 4f to 7f))
                line(listOf(4f to 10f, 20f to 10f))
                drawCircle(color, radius = Dimensions.dp1_1.toPx(), center = p(16f, 15f))
            }
            NavIcon.SETTINGS -> {
                drawCircle(color, radius = Dimensions.dp7_2.toPx(), center = p(12f, 12f), style = Stroke(Dimensions.dp1_8.toPx()))
                drawCircle(color, radius = Dimensions.dp2_6.toPx(), center = p(12f, 12f), style = Stroke(Dimensions.dp1_8.toPx()))
                listOf(0f, 45f, 90f, 135f).forEach { angle ->
                    val rad = Math.toRadians(angle.toDouble())
                    drawLine(color, p(12f + 8.8f * kotlin.math.cos(rad).toFloat(), 12f + 8.8f * kotlin.math.sin(rad).toFloat()), p(12f + 10.7f * kotlin.math.cos(rad).toFloat(), 12f + 10.7f * kotlin.math.sin(rad).toFloat()), Dimensions.dp1_8.toPx(), cap = StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
private fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    val enabled = remember { mutableStateOf(ValueAnimator.areAnimatorsEnabled()) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                enabled.value = ValueAnimator.areAnimatorsEnabled()
            }
        }
        val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        context.contentResolver.registerContentObserver(uri, false, observer)
        enabled.value = ValueAnimator.areAnimatorsEnabled()
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
    return enabled.value
}

private fun updateTabBounds(
    route: String,
    tabCoordinates: LayoutCoordinates,
    barCoordinates: LayoutCoordinates?,
    bounds: MutableMap<String, TabBounds>,
) {
    val bar = barCoordinates ?: return
    val topLeft = bar.localPositionOf(tabCoordinates, Offset.Zero)
    val measuredBounds = TabBounds(topLeft.x, tabCoordinates.size.width.toFloat())
    if (bounds[route] != measuredBounds) bounds[route] = measuredBounds
}
