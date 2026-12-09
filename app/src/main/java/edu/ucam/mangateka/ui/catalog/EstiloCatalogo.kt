package edu.ucam.mangateka.ui.catalog

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.min

internal data class TintasPortada(val fondo: Color, val acento: Color)

private val Tintas = listOf(
    TintasPortada(Color(0xFF512C4F), Color(0xFFF9B2B7)),
    TintasPortada(Color(0xFF84453D), Color(0xFFFFCFAB)),
    TintasPortada(Color(0xFF2C505B), Color(0xFFA6DDE0)),
    TintasPortada(Color(0xFF44496C), Color(0xFFC9C6FF))
)

internal fun tintasPortada(id: String): TintasPortada =
    Tintas[Math.floorMod(id.hashCode(), Tintas.size)]

@Composable
internal fun IlustracionManga(id: String, modifier: Modifier = Modifier) {
    val tintas = tintasPortada(id)
    Box(
        modifier.background(
            Brush.linearGradient(listOf(tintas.fondo, tintas.fondo.copy(alpha = 0.83f)))
        )
    ) {
        MotivoEditorial(tintas.acento, Modifier.matchParentSize())
    }
}

@Composable
internal fun MotivoEditorial(
    acento: Color,
    modifier: Modifier = Modifier,
    centroHorizontal: Float = 0.60f
) {
    Canvas(modifier) {
        val radio = min(size.width, size.height) * 0.31f
        val centro = Offset(size.width * centroHorizontal, size.height * 0.48f)
        val trazo = radio * 0.035f

        drawCircle(acento.copy(alpha = 0.16f), radio * 1.48f, centro)
        drawCircle(acento.copy(alpha = 0.76f), radio, centro, style = Stroke(trazo))
        drawCircle(acento.copy(alpha = 0.34f), radio * 1.25f, centro, style = Stroke(trazo))
        drawCircle(
            acento.copy(alpha = 0.64f),
            radio * 0.31f,
            centro + Offset(-radio * 0.34f, -radio * 0.23f)
        )

        repeat(3) { indice ->
            val desplazamiento = indice * radio * 0.30f
            drawLine(
                color = acento.copy(alpha = 0.54f - indice * 0.09f),
                start = centro + Offset(-radio * 1.55f, radio * 0.93f + desplazamiento),
                end = centro + Offset(radio * 1.42f, -radio * 0.56f + desplazamiento),
                strokeWidth = trazo,
                cap = StrokeCap.Round
            )
        }
    }
}