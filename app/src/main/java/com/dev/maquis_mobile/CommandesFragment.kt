package com.dev.maquis_mobile

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.bumptech.glide.Glide
import com.dev.maquis_mobile.databinding.FragmentCommandesBinding
import com.dev.maquis_mobile.databinding.DialogEditProductBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File

@AndroidEntryPoint
class CommandesFragment : Fragment() {

    private var _binding: FragmentCommandesBinding? = null
    private val binding get() = _binding!!

    private val boissonListViewModel: BoissonListViewModel by viewModels()
    private lateinit var adapter: BoissonAdapter

    // Variables pour la gestion d'images
    private var currentImagePath: String? = null
    private var latestTmpUri: Uri? = null
    private var currentDialogBinding: DialogEditProductBinding? = null

    // Launcher pour la caméra
    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { isSuccess ->
        if (isSuccess) {
            latestTmpUri?.let { uri ->
                currentImagePath = uri.toString()
                currentDialogBinding?.ivSelectedImage?.let { imageView ->
                    Glide.with(this)
                        .load(uri)
                        .placeholder(R.drawable.bg_image_missing)
                        .error(R.drawable.bg_image_missing)
                        .into(imageView)
                }
            }
        }
    }

    // Launcher pour la galerie
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            currentImagePath = it.toString()
            currentDialogBinding?.ivSelectedImage?.let { imageView ->
                Glide.with(this)
                    .load(it)
                    .placeholder(R.drawable.bg_image_missing)
                    .error(R.drawable.bg_image_missing)
                    .into(imageView)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCommandesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeBoissons()
        setupStatistics()
        setupSearchAndFilters()

        binding.fabAddProduct.setOnClickListener {
            showAddEditDialog(null)
        }
    }

    private fun setupRecyclerView() {
        adapter = BoissonAdapter { boisson ->
            // Ouvre le dialog d'édition au clic sur un produit
            showAddEditDialog(boisson)
        }
        binding.recyclerViewProducts.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewProducts.adapter = adapter
    }

    private fun observeBoissons() {
        viewLifecycleOwner.lifecycleScope.launch {
            boissonListViewModel.boissons.collectLatest { boissons ->
                adapter.submitList(boissons)
                binding.emptyStateLayout.visibility = if (boissons.isEmpty()) View.VISIBLE else View.GONE
                updateStatistics(boissons)
            }
        }
    }

    private fun setupStatistics() {
        // Les statistiques seront mises à jour dans observeBoissons()
    }

    private fun updateStatistics(boissons: List<Boisson>) {
        // Total produits
        binding.tvTotalProducts.text = boissons.size.toString()

        // Valeur totale du stock
        val valeurTotale = boissons.sumOf { it.prix * it.quantite }
        binding.tvStockValue.text = "$valeurTotale FCFA"

        // Produits en rupture (quantité <= 5)
        val produitsEnRupture = boissons.count { it.quantite <= 5 }
        binding.tvLowStock.text = produitsEnRupture.toString()
    }

    private fun setupSearchAndFilters() {
        // Recherche
        binding.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterBoissons(s.toString())
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        // Filtres
        binding.chipAll.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                boissonListViewModel.boissons.collectLatest { boissons ->
                    adapter.submitList(boissons)
                }
            }
        }

        binding.chipLowStock.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                boissonListViewModel.boissons.collectLatest { boissons ->
                    adapter.submitList(boissons.filter { it.quantite <= 5 })
                }
            }
        }
    }

    private fun filterBoissons(query: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            boissonListViewModel.boissons.collectLatest { boissons ->
                if (query.isEmpty()) {
                    adapter.submitList(boissons)
                } else {
                    val filtered = boissons.filter {
                        it.nom.contains(query, ignoreCase = true) ||
                        it.format.contains(query, ignoreCase = true)
                    }
                    adapter.submitList(filtered)
                }
            }
        }
    }

    private fun showAddEditDialog(boisson: Boisson?) {
        val dialogBinding = DialogEditProductBinding.inflate(layoutInflater)
        currentDialogBinding = dialogBinding
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        // Initialiser l'imagePath
        currentImagePath = boisson?.imagePath

        // Configuration du dialog selon le mode (ajout ou édition)
        if (boisson != null) {
            // Mode édition
            dialogBinding.tvDialogTitle.text = "Modifier le produit"
            dialogBinding.etProductName.setText(boisson.nom)
            dialogBinding.etProductFormat.setText(boisson.format)
            dialogBinding.etProductPrice.setText(boisson.prix.toString())
            dialogBinding.etProductQuantity.setText(boisson.quantite.toString())
            dialogBinding.btnDelete.visibility = View.VISIBLE

            // Charger l'image si disponible
            if (!boisson.imagePath.isNullOrEmpty()) {
                Glide.with(this)
                    .load(boisson.imagePath)
                    .placeholder(R.drawable.bg_image_missing)
                    .error(R.drawable.bg_image_missing)
                    .into(dialogBinding.ivSelectedImage)
            } else {
                dialogBinding.ivSelectedImage.setImageResource(R.drawable.bg_image_missing)
            }
        } else {
            // Mode ajout
            dialogBinding.tvDialogTitle.text = "Ajouter un produit"
            dialogBinding.btnDelete.visibility = View.GONE
            dialogBinding.etProductQuantity.setText("0")
            dialogBinding.ivSelectedImage.setImageResource(R.drawable.bg_image_missing)
        }

        // Gestion du clic sur l'image pour sélectionner/modifier
        dialogBinding.ivSelectedImage.setOnClickListener {
            showImagePickerDialog()
        }

        // Bouton Annuler
        dialogBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        // Bouton Supprimer
        dialogBinding.btnDelete.setOnClickListener {
            if (boisson != null) {
                showDeleteConfirmation(boisson, dialog)
            }
        }

        // Bouton Enregistrer
        dialogBinding.btnSave.setOnClickListener {
            val nom = dialogBinding.etProductName.text.toString().trim()
            val format = dialogBinding.etProductFormat.text.toString().trim()
            val prixText = dialogBinding.etProductPrice.text.toString().trim()
            val quantiteText = dialogBinding.etProductQuantity.text.toString().trim()

            // Validation
            if (nom.isEmpty()) {
                dialogBinding.tilProductName.error = "Le nom est requis"
                return@setOnClickListener
            }
            if (format.isEmpty()) {
                dialogBinding.tilProductFormat.error = "Le format est requis"
                return@setOnClickListener
            }
            if (prixText.isEmpty()) {
                dialogBinding.tilProductPrice.error = "Le prix est requis"
                return@setOnClickListener
            }
            if (quantiteText.isEmpty()) {
                dialogBinding.tilProductQuantity.error = "La quantité est requise"
                return@setOnClickListener
            }

            val prix = prixText.toIntOrNull()
            val quantite = quantiteText.toIntOrNull()

            if (prix == null || prix <= 0) {
                dialogBinding.tilProductPrice.error = "Prix invalide"
                return@setOnClickListener
            }
            if (quantite == null || quantite < 0) {
                dialogBinding.tilProductQuantity.error = "Quantité invalide"
                return@setOnClickListener
            }

            // Sauvegarder le produit AVEC L'IMAGE
            if (boisson != null) {
                // Mise à jour
                val updatedBoisson = boisson.copy(
                    nom = nom,
                    format = format,
                    prix = prix,
                    quantite = quantite,
                    imagePath = currentImagePath  // ✅ Sauvegarder l'image
                )
                boissonListViewModel.updateBoisson(updatedBoisson)
                Toast.makeText(context, "Produit mis à jour avec succès", Toast.LENGTH_SHORT).show()
            } else {
                // Ajout
                val newBoisson = Boisson(
                    nom = nom,
                    format = format,
                    prix = prix,
                    quantite = quantite,
                    imagePath = currentImagePath  // ✅ Sauvegarder l'image
                )
                boissonListViewModel.addBoisson(newBoisson)
                Toast.makeText(context, "Produit ajouté avec succès", Toast.LENGTH_SHORT).show()
            }

            dialog.dismiss()
            currentDialogBinding = null
        }

        dialog.setOnDismissListener {
            currentDialogBinding = null
        }

        dialog.show()
    }

    private fun showImagePickerDialog() {
        val options = arrayOf("Prendre une photo", "Choisir depuis la galerie", "Supprimer l'image")
        AlertDialog.Builder(requireContext())
            .setTitle("Image du produit")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkAndRequestCameraPermission()
                    1 -> pickImageLauncher.launch("image/*")
                    2 -> {
                        currentImagePath = null
                        currentDialogBinding?.ivSelectedImage?.setImageResource(R.drawable.bg_image_missing)
                    }
                }
            }
            .show()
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
        val tmpFile = File.createTempFile("tmp_image_file", ".png", requireContext().cacheDir).apply {
            createNewFile()
            deleteOnExit()
        }
        return FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.provider", tmpFile)
    }

    private fun showDeleteConfirmation(boisson: Boisson, parentDialog: AlertDialog) {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirmer la suppression")
            .setMessage("Voulez-vous vraiment supprimer ${boisson.nom} ?")
            .setPositiveButton("Supprimer") { _, _ ->
                boissonListViewModel.deleteBoisson(boisson)
                Toast.makeText(context, "Produit supprimé", Toast.LENGTH_SHORT).show()
                parentDialog.dismiss()
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun checkAndRequestCameraPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), CAMERA_PERMISSION_REQUEST_CODE)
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
                Toast.makeText(requireContext(), "Permission caméra refusée", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        private const val CAMERA_PERMISSION_REQUEST_CODE = 1001
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}