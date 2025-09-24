package com.ecosurveillance.ui

import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.ecosurveillance.data.local.entity.Espece
import com.ecosurveillance.databinding.DialogEditEspeceBinding

class EditEspeceDialog(private val onSave: (Espece) -> Unit) : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = DialogEditEspeceBinding.inflate(layoutInflater)
        val dialog = Dialog(requireContext())
        dialog.setContentView(binding.root)
        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener {
            val name = binding.etName.text?.toString()?.trim().orEmpty()
            val tmin = binding.etTempMin.text?.toString()?.toFloatOrNull()
            val tmax = binding.etTempMax.text?.toString()?.toFloatOrNull()
            val hmin = binding.etHumMin.text?.toString()?.toFloatOrNull()
            val hmax = binding.etHumMax.text?.toString()?.toFloatOrNull()

            if (name.isBlank() || tmin == null || tmax == null || tmin >= tmax ||
                (hmin != null && hmax != null && hmin >= hmax)) {
                // Simple validation: keep dialog open
                return@setOnClickListener
            }
            onSave(
                Espece(
                    nom = name,
                    tempMin = tmin,
                    tempMax = tmax,
                    humiditeMin = hmin,
                    humiditeMax = hmax,
                    ownerUserId = com.ecosurveillance.util.UserManager.getCurrentUserId(requireContext()),
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            dismiss()
        }
        return dialog
    }
}


