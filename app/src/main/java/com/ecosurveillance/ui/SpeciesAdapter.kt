package com.ecosurveillance.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ecosurveillance.data.local.entity.Espece
import com.ecosurveillance.databinding.ItemEspeceBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SpeciesAdapter(
    private val onAddHabitat: (Espece) -> Unit = {},
    private val onAddObservation: (Espece) -> Unit = {},
    private val onEdit: (Espece) -> Unit = {},
    private val canEditProvider: (Espece) -> Boolean = { false },
    private val onDetails: (Espece) -> Unit = {}
) : ListAdapter<Espece, SpeciesAdapter.SpeciesViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpeciesViewHolder {
        val binding = ItemEspeceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SpeciesViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SpeciesViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item, onAddHabitat, onAddObservation, onEdit, onDetails, canEditProvider(item))
    }

    class SpeciesViewHolder(private val binding: ItemEspeceBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(
            item: Espece,
            onAddHabitat: (Espece) -> Unit,
            onAddObservation: (Espece) -> Unit,
            onEdit: (Espece) -> Unit,
            onDetails: (Espece) -> Unit,
            canEdit: Boolean
        ) {
            binding.tvName.text = item.nom
            val thresholds = buildString {
                append("T: ")
                append(item.tempMin)
                append(" - ")
                append(item.tempMax)
                item.humiditeMin?.let {
                    append("  H: ")
                    append(it)
                    append(" - ")
                    append(item.humiditeMax ?: "-")
                }
            }
            binding.tvThresholds.text = thresholds
            binding.tvAddress.text = ""
            // Récupération de l'adresse la plus récente pour l'espèce
            val context = binding.root.context.applicationContext
            GlobalScope.launch(Dispatchers.Main) {
                val addr = withContext(Dispatchers.IO) {
                    val db = com.ecosurveillance.data.local.EcoDatabase.getInstance(context)
                    db.habitatDao().getLastAddress(item.id)
                }
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    binding.tvAddress.text = addr ?: ""
                }
            }
            binding.btnHabitat.setOnClickListener { onAddHabitat(item) }
            binding.btnObservation.setOnClickListener { onAddObservation(item) }
            binding.btnEdit.setOnClickListener { onEdit(item) }
            binding.btnEdit.visibility = if (canEdit) View.VISIBLE else View.GONE
            binding.btnDetails.setOnClickListener { onDetails(item) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Espece>() {
            override fun areItemsTheSame(oldItem: Espece, newItem: Espece): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Espece, newItem: Espece): Boolean = oldItem == newItem
        }
    }
}


