package com.dev.maquis_mobile

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.dev.maquis_mobile.databinding.ActivityAddEditBoissonBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File

@AndroidEntryPoint
class AddEditBoissonActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditBoissonBinding
    private val viewModel: AddEditBoissonViewModel by viewModels()

    private var latestTmpUri: Uri? = null

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { isSuccess ->
        if (isSuccess) {
            latestTmpUri?.let { uri ->
                viewModel.onImagePathChange(uri.toString())
            }
        }
    }

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            viewModel.onImagePathChange(it.toString())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        android.widget.Toast.makeText(this, "AddEditBoissonActivity démarrée", android.widget.Toast.LENGTH_LONG).show()
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditBoissonBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Récupérer l'id de la boisson passée en extra
        val boissonId = intent.getIntExtra("boissonId", -1)
        android.widget.Toast.makeText(this, "ID reçu: $boissonId", android.widget.Toast.LENGTH_SHORT).show()
        if (boissonId != -1) {
            // Mode édition : charger la boisson et pré-remplir les champs
            lifecycleScope.launch {
                val boisson = viewModel.getBoissonById(boissonId)
                boisson?.let {
                    binding.editTextNomBoisson.setText(it.nom)
                    binding.editTextFormatBoisson.setText(it.format)
                    binding.editTextPrixBoisson.setText(it.prix.toString())
                    binding.editTextQuantite.setText(it.quantite.toString())
                    // Charger l'image si besoin
                    // ...
                }
            }
        }

        // Ajout gestion du clic sur l'image pour ouvrir le sélecteur d'image
        binding.imageBoisson.setOnClickListener { showImagePickerDialog() }

        setupListeners()
        observeUiState()
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnPrendrePhoto.setOnClickListener {
            checkAndRequestCameraPermission()
        }

        binding.editTextNomBoisson.doOnTextChanged { text, _, _, _ ->
            viewModel.onNomChange(text.toString())
        }
        binding.editTextFormatBoisson.doOnTextChanged { text, _, _, _ ->
            viewModel.onFormatChange(text.toString())
        }
        binding.editTextPrixBoisson.doOnTextChanged { text, _, _, _ ->
            viewModel.onPrixChange(text.toString())
        }

        binding.btnEnregistrer.setOnClickListener {
            viewModel.saveBoisson()
        }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->
                if (binding.editTextNomBoisson.text.toString() != state.nom) {
                    binding.editTextNomBoisson.setText(state.nom)
                }
                if (binding.editTextFormatBoisson.text.toString() != state.format) {
                    binding.editTextFormatBoisson.setText(state.format)
                }
                if (binding.editTextPrixBoisson.text.toString() != state.prix) {
                    binding.editTextPrixBoisson.setText(state.prix)
                }

                // Chargement dynamique de l'image
                if (!state.imagePath.isNullOrEmpty()) {
                    Glide.with(binding.imageBoisson.context)
                        .load(state.imagePath)
                        .placeholder(R.drawable.ic_image_placeholder)
                        .error(R.drawable.ic_image_placeholder)
                        .into(binding.imageBoisson)
                } else {
                    binding.imageBoisson.setImageResource(R.drawable.ic_image_placeholder)
                }

                if(state.saveCompleted) {
                    finish()
                }
            }
        }
    }

    private fun takeImage() {
        lifecycleScope.launch {
            getTmpFileUri().let {
                latestTmpUri = it
                takePictureLauncher.launch(it)
            }
        }
    }

    private fun getTmpFileUri(): Uri {
        val tmpFile = File.createTempFile("tmp_image_file", ".png", cacheDir).apply {
            createNewFile()
            deleteOnExit()
        }

        return FileProvider.getUriForFile(applicationContext, "${applicationContext.packageName}.provider", tmpFile)
    }

    private fun showImagePickerDialog() {
        val options = arrayOf("Prendre une photo", "Choisir depuis la galerie")
        AlertDialog.Builder(this)
            .setTitle("Sélectionner une image")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkAndRequestCameraPermission()
                    1 -> pickImageLauncher.launch("image/*")
                }
            }
            .show()
    }

    private fun checkAndRequestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), CAMERA_PERMISSION_REQUEST_CODE)
        } else {
            // La permission est déjà accordée, lancez la capture d'image
            takeImage()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission accordée, lancez la capture d'image
                takeImage()
            } else {
                android.widget.Toast.makeText(this, "Permission caméra refusée", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        private const val CAMERA_PERMISSION_REQUEST_CODE = 1001
    }
}
