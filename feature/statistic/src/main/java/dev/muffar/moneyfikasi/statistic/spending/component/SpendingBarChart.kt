package dev.muffar.moneyfikasi.statistic.spending.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.muffar.moneyfikasi.utils.formatShort
import dev.muffar.moneyfikasi.utils.formatThousand

data class SpendingBar(
    val label: String,
    /** What a screen reader says for [label]. */
    val fullLabel: String,
    val amount: Double,
    /** Drawn as an outline, because more can still be added. */
    val isUnfinished: Boolean = false,
)

/** One bar per item with its amount on top, and a dashed line at [average] when there is one. */
@Composable
fun SpendingBarChart(
    modifier: Modifier = Modifier,
    bars: List<SpendingBar>,
    average: Double? = null,
) {
    val highest = maxOf(bars.maxOfOrNull { it.amount } ?: 0.0, average ?: 0.0, 1.0)
    // Grows with the phone's text size, so the amounts always fit above the bars.
    val amountHeight = with(LocalDensity.current) { 20.sp.toDp() }
    val lineColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(HIGHEST_BAR + amountHeight)
                .drawBehind {
                    if (average == null) return@drawBehind
                    val y = size.height - HIGHEST_BAR.toPx() * (average / highest).toFloat()
                    drawLine(
                        color = lineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(6.dp.toPx(), 4.dp.toPx())
                        )
                    )
                },
            verticalAlignment = Alignment.Bottom
        ) {
            bars.forEach { bar ->
                Bar(
                    modifier = Modifier.weight(1f),
                    bar = bar,
                    share = (bar.amount / highest).toFloat()
                )
            }
        }
        HorizontalDivider()
        // The bars already say their own name to a screen reader.
        Row(
            modifier = Modifier
                .padding(top = 4.dp)
                .clearAndSetSemantics {}
        ) {
            bars.forEach { bar ->
                Text(
                    modifier = Modifier.weight(1f),
                    text = bar.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun Bar(modifier: Modifier, bar: SpendingBar, share: Float) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
    val fill = if (bar.isUnfinished) {
        Modifier
            .background(colors.primaryContainer, shape)
            .border(1.5.dp, colors.primary, shape)
    } else {
        Modifier.background(colors.primary, shape)
    }

    Column(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = "${bar.fullLabel}: ${bar.amount.toLong().formatThousand()}"
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Its own background keeps the average line from running through the amount.
        Text(
            modifier = Modifier
                .background(colors.surface)
                .padding(horizontal = 2.dp),
            text = bar.amount.formatShort(),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurface,
            maxLines = 1,
            softWrap = false
        )
        if (bar.amount > 0) {
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height((HIGHEST_BAR * share).coerceAtLeast(2.dp))
                    .then(fill)
            )
        }
    }
}

private val HIGHEST_BAR = 120.dp
