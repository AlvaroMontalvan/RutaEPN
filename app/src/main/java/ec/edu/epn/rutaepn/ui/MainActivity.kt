package ec.edu.epn.rutaepn.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import ec.edu.epn.rutaepn.R
import ec.edu.epn.rutaepn.data.ViajeRepository
import ec.edu.epn.rutaepn.databinding.ActivityMainBinding
import ec.edu.epn.rutaepn.model.Zona

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val adapter = ViajeAdapter { viaje ->
        startActivity(
            Intent(this, ViajeDetalleActivity::class.java)
                .putExtra(ViajeDetalleActivity.EXTRA_ID, viaje.id)
        )
    }

    private var zona: Zona? = null
    private var soloMios = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        binding.chipGroup.setOnCheckedStateChangeListener { _, ids ->
            zona = when (ids.firstOrNull()) {
                R.id.chipNorte -> Zona.NORTE
                R.id.chipSur -> Zona.SUR
                R.id.chipValles -> Zona.VALLES
                else -> null
            }
            refrescar()
        }

        binding.fab.setOnClickListener {
            startActivity(Intent(this, ViajeFormActivity::class.java))
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inicio -> {
                    soloMios = false
                    refrescar()
                    true
                }
                R.id.nav_viajes -> {
                    soloMios = true
                    refrescar()
                    true
                }
                else -> {
                    Snackbar.make(binding.root, R.string.proximamente, Snackbar.LENGTH_SHORT)
                        .setAnchorView(binding.bottomNav)
                        .show()
                    false
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refrescar()
    }

    private fun refrescar() {
        val viajes = ViajeRepository.listar(zona, soloMios)
        adapter.submitList(viajes)

        binding.toolbar.setTitle(if (soloMios) R.string.titulo_mis_viajes else R.string.titulo_inicio)
        binding.txtConteo.text = resources.getQuantityString(
            R.plurals.viajes_disponibles, viajes.size, viajes.size
        )

        val vacio = viajes.isEmpty()
        binding.txtVacio.visibility = if (vacio) View.VISIBLE else View.GONE
        binding.recycler.visibility = if (vacio) View.GONE else View.VISIBLE
        binding.txtVacio.setText(if (soloMios) R.string.vacio_mis_viajes else R.string.vacio_inicio)
    }
}
