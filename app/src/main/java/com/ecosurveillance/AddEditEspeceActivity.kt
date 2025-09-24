package com.ecosurveillance

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ecosurveillance.databinding.ActivityAddEditEspeceBinding
import androidx.lifecycle.lifecycleScope
import com.ecosurveillance.data.local.entity.Espece
import com.ecosurveillance.data.repository.SpeciesRepository
import com.ecosurveillance.firebase.FirebaseProvider
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AddEditEspeceActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddEditEspeceBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditEspeceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val existingId = intent.getLongExtra(EXTRA_ID, 0L).takeIf { it > 0L }
        binding.tvTitle.setText(if (existingId != null) R.string.edit else R.string.add_species)

        if (existingId != null) {
            lifecycleScope.launch {
                val repo = SpeciesRepository(application, FirebaseProvider.getFirestoreOrNull())
                val current = withContext(Dispatchers.IO) { repo.getById(existingId) }
                current?.let { e ->
                    binding.etName.setText(e.nom)
                    binding.etStatus.setText(e.statutConservation ?: "")
                    binding.etPopulation.setText(e.populationEstimee?.toString() ?: "")
                    binding.etTempMin.setText(e.tempMin.toString())
                    binding.etTempMax.setText(e.tempMax.toString())
                    binding.etHumMin.setText(e.humiditeMin?.toString() ?: "")
                    binding.etHumMax.setText(e.humiditeMax?.toString() ?: "")
                }
            }
        }

        binding.btnCancel.setOnClickListener { finish() }
        binding.btnSave.setOnClickListener {
            val name = binding.etName.text?.toString()?.trim().orEmpty()
            val status = binding.etStatus.text?.toString()?.trim().takeIf { !it.isNullOrBlank() }
            val pop = binding.etPopulation.text?.toString()?.toIntOrNull()
            val tmin = binding.etTempMin.text?.toString()?.toFloatOrNull()
            val tmax = binding.etTempMax.text?.toString()?.toFloatOrNull()
            val hmin = binding.etHumMin.text?.toString()?.toFloatOrNull()
            val hmax = binding.etHumMax.text?.toString()?.toFloatOrNull()

            // Réinitialiser erreurs
            val tilName = (binding.etName.parent?.parent) as? com.google.android.material.textfield.TextInputLayout
            val tilTmin = (binding.etTempMin.parent?.parent) as? com.google.android.material.textfield.TextInputLayout
            val tilTmax = (binding.etTempMax.parent?.parent) as? com.google.android.material.textfield.TextInputLayout
            val tilHmin = (binding.etHumMin.parent?.parent) as? com.google.android.material.textfield.TextInputLayout
            val tilHmax = (binding.etHumMax.parent?.parent) as? com.google.android.material.textfield.TextInputLayout

            tilName?.error = null
            tilTmin?.error = null
            tilTmax?.error = null
            tilHmin?.error = null
            tilHmax?.error = null

            // Validation et affichage des erreurs
            var hasError = false
            if (name.isBlank()) { tilName?.error = getString(R.string.validation_error); hasError = true }
            if (tmin == null) { tilTmin?.error = getString(R.string.validation_error); hasError = true }
            if (tmax == null) { tilTmax?.error = getString(R.string.validation_error); hasError = true }
            if (tmin != null && tmax != null && tmin >= tmax) {
                tilTmax?.error = getString(R.string.validation_error); hasError = true
            }
            if (hmin != null && hmax != null && hmin >= hmax) {
                tilHmax?.error = getString(R.string.validation_error); hasError = true
            }
            if (hasError) return@setOnClickListener

            lifecycleScope.launch {
                val repo = SpeciesRepository(application, FirebaseProvider.getFirestoreOrNull())
                val obj = Espece(
                    id = existingId ?: 0L,
                    nom = name,
                    statutConservation = status,
                    populationEstimee = pop,
                    tempMin = tmin!!,
                    tempMax = tmax!!,
                    humiditeMin = hmin,
                    humiditeMax = hmax,
                    ownerUserId = com.ecosurveillance.util.UserManager.getCurrentUserId(this@AddEditEspeceActivity),
                    createdAtMillis = System.currentTimeMillis()
                )
                val id = if (existingId == null) repo.upsertLocal(obj) else { repo.upsertLocal(obj); existingId }
                repo.syncToRemote(obj.copy(id = id ?: 0L))
                setResult(RESULT_OK, intent.putExtra(EXTRA_ID, id ?: 0L))
                finish()
            }
        }
    }

    companion object {
        const val EXTRA_ID = "espece_id"
    }
}


