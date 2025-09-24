package com.ecosurveillance

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.ecosurveillance.databinding.ActivityMainBinding
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: com.ecosurveillance.ui.SpeciesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(null)

        binding.rvSpecies.layoutManager = LinearLayoutManager(this)
        val adapter = com.ecosurveillance.ui.SpeciesAdapter(
            onAddHabitat = { espece ->
                com.ecosurveillance.ui.EditHabitatDialog(espece.id) { habitat ->
                    lifecycleScope.launch {
                        val repo = com.ecosurveillance.data.repository.HabitatRepository(applicationContext, com.ecosurveillance.firebase.FirebaseProvider.getFirestoreOrNull())
                        val id = repo.upsertLocal(habitat)
                        repo.syncToRemote(habitat.copy(id = id))
                    }
                }.show(supportFragmentManager, "edit_habitat")
            },
            onAddObservation = { espece ->
                com.ecosurveillance.ui.EditObservationDialog(espece.id) { obs ->
                    lifecycleScope.launch {
                        val repo = com.ecosurveillance.data.repository.ObservationRepository(applicationContext, com.ecosurveillance.firebase.FirebaseProvider.getFirestoreOrNull())
                        val id = repo.upsertLocal(obs)
                        repo.syncToRemote(obs.copy(id = id))
                        // Déclenchement d'une vérification immédiate des seuils
                        val request = androidx.work.OneTimeWorkRequestBuilder<com.ecosurveillance.work.ThresholdCheckWorker>().build()
                        androidx.work.WorkManager.getInstance(this@MainActivity).enqueue(request)
                    }
                }.show(supportFragmentManager, "edit_observation")
            },
            onEdit = { espece ->
                val intent = android.content.Intent(this, com.ecosurveillance.AddEditEspeceActivity::class.java)
                intent.putExtra(com.ecosurveillance.AddEditEspeceActivity.EXTRA_ID, espece.id)
                startActivity(intent)
            },
            canEditProvider = { espece ->
                val isOwner = espece.ownerUserId == com.ecosurveillance.util.UserManager.getCurrentUserId(this)
                // fallback: si l'objet vient de la base sans marquage en mémoire, autoriser si moins de 10 min via champ persisted
                val persistedCanEdit = (System.currentTimeMillis() - espece.createdAtMillis) <= java.util.concurrent.TimeUnit.MINUTES.toMillis(10)
                viewModel.canEdit(espece.id, isOwner) && persistedCanEdit
            }
        )
        binding.rvSpecies.adapter = adapter

        viewModel.species.observe(this) { full -> adapter.submitList(full) }

        // Filtrage simple par nom depuis la barre de recherche
        val searchField = binding.etSearch
        val watcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val q = s?.toString()?.trim()?.lowercase().orEmpty()
                val current = viewModel.species.value ?: emptyList()
                val filtered = if (q.isEmpty()) current else current.filter { it.nom.lowercase().contains(q) }
                adapter.submitList(filtered)
            }
        }
        searchField.addTextChangedListener(watcher)

        binding.fabAdd.setOnClickListener {
            val intent = android.content.Intent(this, com.ecosurveillance.AddEditEspeceActivity::class.java)
            startActivityForResult(intent, 100)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val id = data?.getLongExtra(com.ecosurveillance.AddEditEspeceActivity.EXTRA_ID, 0L) ?: 0L
            if (id > 0) viewModel.markCreated(id)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_language_en -> { switchLanguage("en"); true }
            R.id.action_language_fr -> { switchLanguage("fr"); true }
            R.id.action_insert_demo -> { true }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun switchLanguage(lang: String) {
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
        recreate()
    }
}


