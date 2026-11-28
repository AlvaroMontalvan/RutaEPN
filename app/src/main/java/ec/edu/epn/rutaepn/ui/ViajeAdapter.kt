package ec.edu.epn.rutaepn.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ec.edu.epn.rutaepn.R
import ec.edu.epn.rutaepn.databinding.ItemViajeBinding
import ec.edu.epn.rutaepn.model.Viaje
import ec.edu.epn.rutaepn.model.formatearHora
import ec.edu.epn.rutaepn.model.textoCupos

class ViajeAdapter(
    private val alTocar: (Viaje) -> Unit
) : ListAdapter<Viaje, ViajeAdapter.VH>(Diff) {

    class VH(val binding: ItemViajeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemViajeBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val viaje = getItem(position)
        val ctx = holder.itemView.context
        with(holder.binding) {
            txtAvatar.text = viaje.conductor.first().uppercase()
            txtRuta.text = ctx.getString(R.string.ruta_formato, viaje.origen)
            val extra = when {
                viaje.esMio -> " · Tu viaje"
                viaje.solicitado -> " · Solicitado"
                else -> ""
            }
            txtDetalle.text = "${formatearHora(viaje.hora)} · ${textoCupos(viaje.cupos)}$extra"
            txtDetalle.setTextColor(
                ContextCompat.getColor(ctx, if (viaje.cupos == 0) R.color.alerta else R.color.texto_suave)
            )
            root.setOnClickListener { alTocar(viaje) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<Viaje>() {
        override fun areItemsTheSame(a: Viaje, b: Viaje) = a.id == b.id
        override fun areContentsTheSame(a: Viaje, b: Viaje) = a == b
    }
}
