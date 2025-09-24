package com.ecosurveillance.ui

import android.Manifest
import android.app.Dialog
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.core.app.ActivityCompat
import androidx.fragment.app.DialogFragment
import com.ecosurveillance.data.local.entity.Habitat
import com.ecosurveillance.databinding.DialogEditHabitatBinding
import com.ecosurveillance.location.GeocoderHelper
import com.ecosurveillance.location.LocationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EditHabitatDialog(private val especeId: Long, private val onSave: (Habitat) -> Unit) : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = DialogEditHabitatBinding.inflate(layoutInflater)
        val dialog = Dialog(requireContext())
        dialog.setContentView(binding.root)

        val locHelper = LocationHelper(requireContext())
        val geocoder = GeocoderHelper(requireContext())

        binding.btnUseLocation.setOnClickListener {
            if (!locHelper.hasLocationPermission()) {
                ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1001)
                android.widget.Toast.makeText(requireContext(), getString(com.ecosurveillance.R.string.permission_denied), android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            CoroutineScope(Dispatchers.Main).launch {
                val pair = locHelper.getLastLocation()
                if (pair == null) {
                    android.widget.Toast.makeText(requireContext(), getString(com.ecosurveillance.R.string.no_location), android.widget.Toast.LENGTH_SHORT).show()
                } else {
                    val (lat, lon) = pair
                    binding.etLat.setText(lat.toString())
                    binding.etLon.setText(lon.toString())
                    val addr = geocoder.reverse(lat, lon)
                    if (addr != null) {
                        binding.etAddress.setText(addr)
                        binding.etAddress.requestFocus()
                        binding.etAddress.setSelection(binding.etAddress.text?.length ?: 0)
                    }
                }
            }
        }

        binding.btnSave.setOnClickListener {
            val lat = binding.etLat.text?.toString()?.toDoubleOrNull()
            val lon = binding.etLon.text?.toString()?.toDoubleOrNull()
            val address = binding.etAddress.text?.toString()?.trim()

            val tilLat = (binding.etLat.parent?.parent) as? com.google.android.material.textfield.TextInputLayout
            val tilLon = (binding.etLon.parent?.parent) as? com.google.android.material.textfield.TextInputLayout
            val tilAddr = (binding.etAddress.parent?.parent) as? com.google.android.material.textfield.TextInputLayout

            tilLat?.error = null; tilLon?.error = null; tilAddr?.error = null

            val hasCoords = lat != null && lon != null
            val hasAddress = !address.isNullOrBlank()
            if (!hasCoords && !hasAddress) {
                tilLat?.error = getString(com.ecosurveillance.R.string.validation_error)
                tilLon?.error = getString(com.ecosurveillance.R.string.validation_error)
                tilAddr?.error = getString(com.ecosurveillance.R.string.validation_error)
                return@setOnClickListener
            }

            onSave(Habitat(especeId = especeId, latitude = lat, longitude = lon, adresse = address))
            dismiss()
        }

        return dialog
    }
}



