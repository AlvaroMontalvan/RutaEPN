package ec.edu.epn.rutaepn.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import ec.edu.epn.rutaepn.R
import ec.edu.epn.rutaepn.data.ViajeRepository
import ec.edu.epn.rutaepn.databinding.ActivityFormBinding
import ec.edu.epn.rutaepn.model.Viaje
import ec.edu.epn.rutaepn.model.Zona
import ec.edu.epn.rutaepn.model.formatearHora
import java.util.Locale

/** Crea un viaje nuevo o edita uno existente si recibe EXTRA_ID. */
class ViajeFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormBinding
    private var editando: Viaje? = null
    private var hora: String? = null
    private var cupos = 2
    private var minCupos = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editando = ViajeRepository.obtener(intent.getLongExtra(EXTRA_ID, -1L))
        minCupos = if (editando != null) 0 else 1

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.acZona.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, Zona.values().map { it.etiqueta })
        )

        editando?.let { v ->
            binding.toolbar.setTitle(R.string.form_editar)
            binding.btnGuardar.setText(R.string.guardar_cambios)
            binding.inputOrigen.setText(v.origen)
            binding.acZona.setText(v.zona.etiqueta, false)
            hora = v.hora
            binding.inputHora.setText(formatearHora(v.hora))
            binding.inputPunto.setText(v.puntoEncuentro)
            cupos = v.cupos
        }
        mostrarCupos()

        binding.inputHora.setOnClickListener { elegirHora() }
        binding.btnMenos.setOnClickListener {
            if (cupos > minCupos) cupos--
            mostrarCupos()
        }
        binding.btnMas.setOnClickListener {
            if (cupos < MAX_CUPOS) cupos++
            mostrarCupos()
        }
        binding.btnGuardar.setOnClickListener { guardar() }
    }

    private fun mostrarCupos() {
        binding.txtCupos.text = cupos.toString()
        binding.btnMenos.isEnabled = cupos > minCupos
        binding.btnMas.isEnabled = cupos < MAX_CUPOS
    }

    private fun elegirHora() {
        val actual = hora?.split(":")
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(actual?.get(0)?.toInt() ?: 7)
            .setMinute(actual?.get(1)?.toInt() ?: 0)
            .setTitleText(R.string.hint_hora)
            .build()
        picker.addOnPositiveButtonClickListener {
            hora = String.format(Locale.US, "%02d:%02d", picker.hour, picker.minute)
            binding.inputHora.setText(formatearHora(hora!!))
            binding.tilHora.error = null
        }
        picker.show(supportFragmentManager, "hora")
    }

    private fun guardar() {
        val origen = binding.inputOrigen.text.toString().trim()
        val zona = Zona.values().firstOrNull { it.etiqueta == binding.acZona.text.toString() }
        val punto = binding.inputPunto.text.toString().trim()

        binding.tilOrigen.error = if (origen.isEmpty()) getString(R.string.error_origen) else null
        binding.tilZona.error = if (zona == null) getString(R.string.error_zona) else null
        binding.tilHora.error = if (hora == null) getString(R.string.error_hora) else null
        binding.tilPunto.error = if (punto.isEmpty()) getString(R.string.error_punto) else null

        if (origen.isEmpty() || zona == null || hora == null || punto.isEmpty()) return

        val existente = editando
        if (existente == null) {
            ViajeRepository.crear(origen, zona, hora!!, cupos, punto)
            Toast.makeText(this, R.string.viaje_publicado, Toast.LENGTH_SHORT).show()
        } else {
            ViajeRepository.actualizar(
                existente.copy(origen = origen, zona = zona, hora = hora!!, cupos = cupos, puntoEncuentro = punto)
            )
            Toast.makeText(this, R.string.viaje_actualizado, Toast.LENGTH_SHORT).show()
        }
        finish()
    }

    companion object {
        const val EXTRA_ID = "viaje_id"
        private const val MAX_CUPOS = 6
    }
}
