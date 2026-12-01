package com.lwg.challenge.feature.challenge.detail.component

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas

private const val DIMMED_AVATAR_ALPHA = 0.4f

/** 기권·거절자 아바타. ProfileImage 는 Coil 이미지를 안에서 그려 colorFilter 를 넘길 수 없어 레이어째 채도를 뺀다. */
internal fun Modifier.dimmedAvatar(): Modifier = this
    .alpha(DIMMED_AVATAR_ALPHA)
    .drawWithCache {
        val paint = Paint().apply {
            colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
        }
        onDrawWithContent {
            drawIntoCanvas { it.saveLayer(Rect(0f, 0f, size.width, size.height), paint) }
            drawContent()
            drawIntoCanvas { it.restore() }
        }
    }
