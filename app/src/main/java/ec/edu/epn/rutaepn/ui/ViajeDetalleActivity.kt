package ec.edu.epn.rutaepn.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import ec.edu.epn.rutaepn.R
import ec.edu.epn.rutaepn.data.ViajeRepository
import ec.edu.epn.rutaepn.databinding.ActivityDetalleBinding
import ec.edu.epn.rutaepn.model.formatearHora
import ec.edu.epn.rutaepn.model.textoCupos

class ViajeDetalleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetalleBinding
    private var id = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        id = intent.getLongExtra(EXTRA_ID, -1L)

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.toolbar.inflateMenu(R.menu.menu_detalle)
        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_editar -> {
                    startActivity(
                        Intent(this, ViajeFormActivity::class.java)
                            .putExtra(ViajeFormActivity.EXTRA_ID, id)
                    )
                    true
                }
                R.id.action_eliminar -> {
                    confirmarEliminar()
                    true
                }
                else -> false
            }
        }
        binding.btnAccion.setOnClickListener { accionPrincipal() }
    }

    override fun onResume() {
        super.onResume()
        mostrar()
    }

    private fun mostrar() {
        val v = ViajeRepository.obtener(id)
        if (v == null) {
            finish()
            return
        }
        binding.txtAvatar.text = v.conductor.first().uppercase()
        binding.txtConductor.text = v.conductor
        binding.txtRuta.text = getString(R.string.ruta_formato, v.origen)
        binding.txtHora.text = formatearHora(v.hora)
        binding.txtCupos.text = textoCupos(v.cupos)
        binding.txtZona.text = v.zona.etiqueta
        binding.txtPunto.text = v.puntoEncuentro

        binding.toolbar.menu.findItem(R.id.action_editar)?.isVisible = v.esMio
        binding.toolbar.menu.findItem(R.id.action_eliminar)?.isVisible = v.esMio

        when {
            v.esMio -> binding.btnAccion.visibility = View.GONE
            v.solicitado -> {
                binding.btnAccion.visibility = View.VISIBLE
                binding.btnAccion.isEnabled = true
                binding.btnAccion.setText(R.string.cancelar_solicitud)
            }
            v.cupos == 0 -> {
                binding.btnAccion.visibility = View.VISIBLE
                binding.btnAccion.isEnabled = false
                binding.btnAccion.setText(R.string.sin_cupos)
            }
            else -> {
                binding.btnAccion.visibility = View.VISIBLE
                binding.btnAccion.isEnabled = true
                binding.btnAccion.setText(R.string.solicitar_cupo)
            }
        }
    }

    private fun accionPrincipal() {
        val v = ViajeRepository.obtener(id) ?: return
        if (v.solicitado) {
            ViajeRepository.cancelarSolicitud(id)
            aviso(R.string.solicitud_cancelada)
        } else if (ViajeRepository.solicitarCupo(id)) {
            aviso(R.string.cupo_solicitado)
        }
        mostrar()
    }

    private fun aviso(texto: Int) {
        Snackbar.make(binding.root, texto, Snackbar.LENGTH_SHORT).show()
    }

    private fun confirmarEliminar() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.confirmar_eliminar_titulo)
            .setMessage(R.string.confirmar_eliminar_mensaje)
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.eliminar) { _, _ ->
                ViajeRepository.eliminar(id)
                finish()
            }
            .show()
    }

    companion object {
        const val EXTRA_ID = "viaje_id"
    }
}
