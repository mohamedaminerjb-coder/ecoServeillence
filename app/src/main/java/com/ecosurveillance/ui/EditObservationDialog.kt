package com.ecosurveillance.ui

import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.ecosurveillance.data.local.entity.Observation
import com.ecosurveillance.databinding.DialogEditObservationBinding
import com.ecosurveillance.sensors.SensorReader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Date

class EditObservationDialog(private val especeId: Long, private val onSave: (Observation) -> Unit) : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = DialogEditObservationBinding.inflate(layoutInflater)
        val dialog = Dialog(requireContext())
        dialog.setContentView(binding.root)

        val sensorReader = SensorReader(requireContext())

        binding.btnUseSensors.setOnClickListener {
            CoroutineScope(Dispatchers.Main).launch {
                val (t, h) = sensorReader.readOnce()
                if (t == null && h == null) {
                    android.widget.Toast.makeText(requireContext(), getString(com.ecosurveillance.R.string.no_sensor), android.widget.Toast.LENGTH_SHORT).show()
                } else {
                    t?.let { binding.etTemp.setText(it.toString()) }
                    h?.let { binding.etHum.setText(it.toString()) }
                }
            }
        }

        binding.btnSave.setOnClickListener {
            val tempStr = binding.etTemp.text?.toString()
            val humStr = binding.etHum.text?.toString()
            val temp = tempStr?.toFloatOrNull()
            val hum = humStr?.toFloatOrNull()

            val tilTemp = (binding.etTemp.parent?.parent) as? com.google.android.material.textfield.TextInputLayout
            val tilHum = (binding.etHum.parent?.parent) as? com.google.android.material.textfield.TextInputLayout
            tilTemp?.error = null; tilHum?.error = null

            if (!tempStr.isNullOrBlank() && temp == null) {
                tilTemp?.error = getString(com.ecosurveillance.R.string.validation_error)
                return@setOnClickListener
            }
            if (!humStr.isNullOrBlank() && hum == null) {
                tilHum?.error = getString(com.ecosurveillance.R.string.validation_error)
                return@setOnClickListener
            }

            onSave(Observation(especeId = especeId, date = System.currentTimeMillis(), temperature = temp, humidite = hum))
            dismiss()
        }
        return dialog
    }
}



