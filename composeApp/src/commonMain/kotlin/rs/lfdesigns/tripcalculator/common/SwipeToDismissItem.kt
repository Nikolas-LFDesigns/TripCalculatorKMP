package rs.lfdesigns.tripcalculator.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import rs.lfdesigns.tripcalculator.theme.TripCalculatorTheme
import rs.lfdesigns.tripcalculator.theme.delegateRemoved
import rs.lfdesigns.tripcalculator.theme.onDelegateRemoved
import rs.lfdesigns.tripcalculator.theme.swipeableRemove
import tripcalculatorkmp.composeapp.generated.resources.Res
import tripcalculatorkmp.composeapp.generated.resources.remove
import kotlin.math.roundToInt

enum class DragValue { Center, End }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun <T> SwipeToDismissItem(
    modifier: Modifier = Modifier,
    value: T,
    itemRemoved: (T) -> Unit,
    content: @Composable RowScope.(T) -> Unit
) {
    val density = LocalDensity.current
    val anchors = remember {
        DraggableAnchors {
            DragValue.Center at 0f
            DragValue.End at with(density) { 200.dp.toPx() }
        }
    }
    val dismissState = remember {
        AnchoredDraggableState(
            initialValue = DragValue.Center,
            anchors = anchors,
        )
    }
    val positionalThreshold = { distance:Float -> distance * 0.2f }

    LaunchedEffect(dismissState.settledValue) {
        if (dismissState.settledValue == DragValue.End) {
            itemRemoved(value)
        }
    }
    val color by animateColorAsState(
        targetValue = when (dismissState.targetValue) {
            DragValue.End -> MaterialTheme.colorScheme.delegateRemoved
            else -> {
                MaterialTheme.colorScheme.background
            }
        }, label = "Change color on swipe"
    )
    val scale by
    animateFloatAsState(
        targetValue = if (dismissState.targetValue == DragValue.Center) 0.0f else 1.2f,
        label = "Auto-dismiss when on threshold"
    )

    Box(
        modifier = modifier
            .anchoredDraggable(
                state = dismissState,
                orientation = Orientation.Horizontal, reverseDirection = true,
                flingBehavior = AnchoredDraggableDefaults.flingBehavior(
                    dismissState,
                    positionalThreshold,
                    snap(),
                ),
            )
    ) {
        Card(
            modifier = Modifier.matchParentSize(),
            colors = CardDefaults.cardColors(
                containerColor = color
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = stringResource(Res.string.remove),
                    color = MaterialTheme.colorScheme.onDelegateRemoved,
                    style = MaterialTheme.typography.swipeableRemove,
                    modifier = Modifier.scale(scale)
                )
            }
        }
        Row(
            Modifier
                .fillMaxSize()
                .offset {
                    IntOffset(
                        x = -dismissState
                            .requireOffset()
                            .roundToInt(), y = 0
                    )
                }
        ) {
            content(value)
        }
    }
}

@Preview
@Composable
private fun SwipeToDismissItemPreview() {
    TripCalculatorTheme {
        SwipeToDismissItem(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            value = 0,
            itemRemoved = {}) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp), colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {

            }
        }
    }
}