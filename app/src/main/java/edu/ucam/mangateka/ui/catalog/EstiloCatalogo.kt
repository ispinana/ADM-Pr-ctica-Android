package edu.ucam.mangateka.ui.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import edu.ucam.mangateka.ui.theme.PapelEditorial
import edu.ucam.mangateka.ui.theme.RojoEditorial
import edu.ucam.mangateka.ui.theme.TintaEditorial

@Composable
internal fun MarcoVineta(
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = PapelEditorial,
        contentColor = TintaEditorial,
        border = BorderStroke(1.5.dp, TintaEditorial)
    ) {
        Box {
            Canvas(Modifier.matchParentSize()) {
                val limite = size.width * 0.68f
                val panel = Path().apply {
                    moveTo(size.width * 0.84f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height)
                    lineTo(limite, size.height)
                    close()
                }
                drawPath(panel, color = TintaEditorial.copy(alpha = 0.05f))
                clipPath(panel) {
                    val paso = ((size.width - limite) / 10f).coerceAtLeast(1f)
                    val filas = (size.height / paso).toInt() + 1
                    repeat(filas) { fila ->
                        repeat(11) { columna ->
                            drawCircle(
                                color = TintaEditorial.copy(alpha = 0.24f),
                                radius = paso * 0.16f,
                                center = Offset(
                                    limite + (columna + (fila % 2) * 0.5f) * paso,
                                    fila * paso
                                )
                            )
                        }
                    }
                    drawLine(
                        color = TintaEditorial.copy(alpha = 0.23f),
                        start = Offset(size.width * 0.94f, 0f),
                        end = Offset(size.width * 0.78f, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
            contenido()
        }
    }
}

@Composable
internal fun IlustracionManga(id: String, modifier: Modifier = Modifier) {
    val variante = Math.floorMod(id.hashCode(), 4)

    Canvas(modifier) {
        drawRect(PapelEditorial)
        val division = size.width * (0.32f + variante * 0.07f)
        val tinta = Path().apply {
            moveTo(division, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            lineTo(division - size.width * 0.21f, size.height)
            close()
        }
        drawPath(tinta, TintaEditorial)

        clipPath(tinta) {
            val anchoTrazo = 0.8.dp.toPx()
            repeat(8) { linea ->
                drawLine(
                    color = PapelEditorial.copy(alpha = 0.24f + (linea % 2) * 0.12f),
                    start = Offset(size.width, size.height * linea / 7f),
                    end = Offset(division, size.height * 0.56f),
                    strokeWidth = anchoTrazo
                )
            }
        }

        drawLine(
            color = RojoEditorial,
            start = Offset(division + size.width * 0.06f, 0f),
            end = Offset(division - size.width * 0.15f, size.height),
            strokeWidth = 2.dp.toPx()
        )
    }
}