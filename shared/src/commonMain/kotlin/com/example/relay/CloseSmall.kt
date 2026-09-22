package com.example.relay

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
val CloseSmall: ImageVector
  get() {
    if (_CloseSmall != null) {
      return _CloseSmall!!
    }
    _CloseSmall =
      ImageVector.Builder(
          name = "CloseSmall",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.NonZero,
          ) {
            moveTo(8.4f, 17f)
            lineTo(7f, 15.6f)
            lineTo(10.6f, 12f)
            lineTo(7f, 8.42f)
            lineTo(8.4f, 7.02f)
            lineToRelative(3.6f, 3.6f)
            lineToRelative(3.58f, -3.6f)
            lineToRelative(1.4f, 1.4f)
            lineTo(13.38f, 12f)
            lineToRelative(3.6f, 3.6f)
            lineTo(15.58f, 17f)
            lineTo(12f, 13.4f)
            lineTo(8.4f, 17f)
            close()
          }
        }
        .build()
    return _CloseSmall!!
  }

private var _CloseSmall: ImageVector? = null
