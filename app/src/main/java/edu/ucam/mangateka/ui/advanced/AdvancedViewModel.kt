package edu.ucam.mangateka.ui.advanced

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import edu.ucam.mangateka.data.repository.HistorialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import kotlin.math.sqrt

@HiltViewModel
class AdvancedViewModel @Inject constructor(
    historialRepository: HistorialRepository,
    @ApplicationContext context: Context
) : ViewModel(), SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val sensorLuz = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
    private val acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val lecturasSensores = MutableStateFlow(SensorReadings())

    val estado = combine(
        historialRepository.obtenerHistorial(),
        lecturasSensores
    ) { historial, sensores ->
        AdvancedUiState(
            cargando = false,
            totalMangas = historial.size,
            capitulosLeidos = historial.sumOf { it.capituloActual },
            mangasCompletados = historial.count { it.completado },
            progresoReciente = historial.take(5).map { lectura ->
                val porcentaje = if (lectura.totalCapitulos > 0) {
                    lectura.capituloActual.toFloat() / lectura.totalCapitulos.toFloat()
                } else {
                    0f
                }
                ReadingProgress(lectura.titulo, porcentaje.coerceIn(0f, 1f))
            },
            sensorLuzDisponible = sensorLuz != null,
            iluminacionLux = sensores.iluminacionLux,
            acelerometroDisponible = acelerometro != null,
            aceleracion = sensores.aceleracion
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdvancedUiState(
            sensorLuzDisponible = sensorLuz != null,
            acelerometroDisponible = acelerometro != null
        )
    )

    fun iniciarSensores() {
        sensorLuz?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        acelerometro?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    fun detenerSensores() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_LIGHT -> lecturasSensores.value = lecturasSensores.value.copy(
                iluminacionLux = event.values.firstOrNull()
            )

            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values.getOrElse(0) { 0f }
                val y = event.values.getOrElse(1) { 0f }
                val z = event.values.getOrElse(2) { 0f }
                lecturasSensores.value = lecturasSensores.value.copy(
                    aceleracion = sqrt(x * x + y * y + z * z)
                )
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onCleared() {
        detenerSensores()
        super.onCleared()
    }

    private data class SensorReadings(
        val iluminacionLux: Float? = null,
        val aceleracion: Float? = null
    )
}
