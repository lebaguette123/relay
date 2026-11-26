package com.example.relay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun RelayCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    visibleSize: Dp,
    checkedColor: Color,
    uncheckedBorderColor: Color,
    checkmarkColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(percent = 25)
    Box(
        modifier = modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .toggleable(
                value = checked,
                onValueChange = onCheckedChange,
                role = Role.Checkbox
            ),
        contentAlignment = Alignment.Center
    ){
        Box(
            modifier = Modifier
                .size(visibleSize)
                .clip(shape)
                .then(
                    if (checked){
                        Modifier.background(checkedColor)
                    } else {
                        Modifier.border(
                            width = 1.5.dp,
                            color = uncheckedBorderColor,
                            shape = shape
                        )
                    }
                ),
            contentAlignment = Alignment.Center
        ){
            if (checked){
                Canvas(
                    modifier = Modifier.size(visibleSize * 0.55f)
                ){
                    val strokeWidth = size.minDimension * 0.12f

                    drawLine(
                        color = checkmarkColor,
                        start = Offset(size.width * 0.15f, size.height *0.52f),
                        end = Offset(size.width * 0.42f, size.height * 0.78f),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )

                    drawLine(
                        color = checkmarkColor,
                        start = Offset(size.width * 0.42f, size.height * 0.78f),
                        end = Offset(size.width * 0.88f, size.height * 0.22f),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}