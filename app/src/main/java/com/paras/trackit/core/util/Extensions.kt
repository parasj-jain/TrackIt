package com.paras.trackit.core.util

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Typeface
import android.os.SystemClock
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.text.style.BulletSpan
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.SubscriptSpan
import android.text.style.SuperscriptSpan
import android.text.style.URLSpan
import android.text.style.UnderlineSpan
import androidx.annotation.StringRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import androidx.fragment.app.FragmentActivity
import com.valentinilk.shimmer.shimmer

inline fun Modifier.conditional(
    condition: Boolean,
    ifTrue: Modifier.() -> Modifier,
    ifFalse: Modifier.() -> Modifier = { this },
): Modifier = if (condition) {
    then(ifTrue(Modifier))
} else {
    then(ifFalse(Modifier))
}

@Composable
fun Modifier.shimmer(
    enabled: Boolean,
    color: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
    shape: Shape = RoundedCornerShape(8.dp),
): Modifier {
    if (!enabled) return this

    return this
        .shimmer() // 3rd party library call
        .background(color = color, shape = shape)
        .drawWithContent {}
}

@Composable
fun Modifier.click(
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val latestOnClick = rememberUpdatedState(onClick)
    val lastClickTime = remember { mutableLongStateOf(0L) }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "click_scale"
    )

    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null
        ) {
            val currentTime = SystemClock.elapsedRealtime()
            if (currentTime - lastClickTime.longValue >= 300) {
                lastClickTime.longValue = currentTime
                latestOnClick.value()
            }
        }
}

@Composable
fun Modifier.entranceAnimation(
    delayMillis: Int = 0
): Modifier {
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 500,
            delayMillis = delayMillis,
            easing = FastOutSlowInEasing
        ),
        label = "entrance_alpha"
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 30f,
        animationSpec = tween(
            durationMillis = 500,
            delayMillis = delayMillis,
            easing = FastOutSlowInEasing
        ),
        label = "entrance_offset"
    )

    LaunchedEffect(Unit) {
        visible = true
    }

    return this
        .graphicsLayer {
            this.alpha = alpha
            translationY = offsetY
        }
}

fun Spanned.toAnnotatedString(): AnnotatedString {
    return buildAnnotatedString {
        val text = this@toAnnotatedString
        append((text.toString()))
        text.getSpans(0, text.length, Any::class.java).forEach {
            val start = text.getSpanStart(it)
            val end = text.getSpanEnd(it)
            when (it) {
                is StyleSpan -> when (it.style) {
                    Typeface.NORMAL -> addStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Normal,
                            fontStyle = FontStyle.Normal
                        ),
                        start,
                        end
                    )

                    Typeface.BOLD -> addStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Normal
                        ),
                        start,
                        end
                    )

                    Typeface.ITALIC -> addStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Normal,
                            fontStyle = FontStyle.Italic
                        ),
                        start,
                        end
                    )

                    Typeface.BOLD_ITALIC -> addStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic
                        ),
                        start,
                        end
                    )
                }

                is BulletSpan -> {
                    addStyle(SpanStyle(), start, end)
                }

                is AbsoluteSizeSpan -> addStyle(
                    SpanStyle(fontSize = if (it.dip) it.size.sp else it.size.sp),
                    start,
                    end
                )

                is RelativeSizeSpan -> addStyle(
                    SpanStyle(fontSize = it.sizeChange.em),
                    start,
                    end
                )

                is StrikethroughSpan -> addStyle(
                    SpanStyle(textDecoration = TextDecoration.LineThrough),
                    start,
                    end
                )

                is UnderlineSpan -> addStyle(
                    SpanStyle(textDecoration = TextDecoration.Underline),
                    start,
                    end
                )

                is SuperscriptSpan -> addStyle(
                    SpanStyle(baselineShift = BaselineShift.Superscript),
                    start,
                    end
                )

                is SubscriptSpan -> addStyle(
                    SpanStyle(baselineShift = BaselineShift.Subscript),
                    start,
                    end
                )

                is ForegroundColorSpan -> addStyle(
                    SpanStyle(color = Color(it.foregroundColor)),
                    start,
                    end
                )

                is URLSpan -> {
                    addStyle(
                        style = SpanStyle(
                            color = Color(0xFF91C788),
                            textDecoration = TextDecoration.Underline
                        ), start = start, end = end
                    )
                    addStringAnnotation(
                        tag = it.url,
                        annotation = it.url,
                        start = start,
                        end = end
                    )
                }

                else -> addStyle(SpanStyle(), start, end)
            }
        }
    }
}

@Composable
fun htmlStringResource(@StringRes id: Int, vararg formatArgs: Any): AnnotatedString {
    val text = stringResource(id, *formatArgs)
    return HtmlCompat.fromHtml(text, HtmlCompat.FROM_HTML_MODE_COMPACT).toAnnotatedString()
}

fun Context.findFragmentActivity(): FragmentActivity? {
    var currentContext = this
    while (currentContext is ContextWrapper) {
        if (currentContext is FragmentActivity) {
            return currentContext
        }
        currentContext = currentContext.baseContext
    }
    return null
}
