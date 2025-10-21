package com.dev.maquis_mobile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.dev.maquis_mobile.databinding.FragmentVentesBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.layout.properties.UnitValue
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.io.font.constants.StandardFonts
import android.os.Environment
import android.content.ContentValues
import android.provider.MediaStore
import android.os.Build
import androidx.core.net.toUri

@AndroidEntryPoint
class VentesFragment : Fragment() {
    private var _binding: FragmentVentesBinding? = null
    private val binding get() = _binding!!
    private val ventesViewModel: VentesViewModel by viewModels()
    private lateinit var adapter: VenteAdapter
    private var ventesList: List<Vente> = emptyList() // Changé de Commande à Vente

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVentesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeVentes()
        setupButtons()
    }

    private fun setupRecyclerView() {
        adapter = VenteAdapter(emptyList())
        binding.recyclerVentes.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerVentes.adapter = adapter
    }

    private fun setupButtons() {
        binding.btnGenererRecap.setOnClickListener {
            genererRecapitulatif()
        }

        binding.btnPartager.setOnClickListener {
            partagerRecapitulatif()
        }
    }

    private fun observeVentes() {
        viewLifecycleOwner.lifecycleScope.launch {
            ventesViewModel.ventes.collectLatest { ventes ->
                ventesList = ventes
                adapter.updateVentes(ventes)

                if (ventes.isEmpty()) {
                    binding.emptyVentesLayout.visibility = View.VISIBLE
                    binding.recyclerVentes.visibility = View.GONE
                    binding.tvTotalVentes.text = "Total: 0 FCFA"
                } else {
                    binding.emptyVentesLayout.visibility = View.GONE
                    binding.recyclerVentes.visibility = View.VISIBLE
                    val total = ventes.sumOf { it.prixTotal } // Changé de it.total à it.prixTotal
                    binding.tvTotalVentes.text = "Total: ${total.toInt()} FCFA"
                }
            }
        }
    }

    private fun genererRecapitulatif() {
        if (ventesList.isEmpty()) {
            Toast.makeText(requireContext(), "Aucune vente à récapituler", Toast.LENGTH_SHORT).show()
            return
        }

        // Afficher le dialogue de confirmation
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("📊 Récapitulatif des Ventes")
            .setMessage("Voulez-vous générer le récapitulatif en PDF ?")
            .setPositiveButton("Générer PDF") { _, _ ->
                exporterPDF()
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun exporterPDF() {
        try {
            val fileName = "Recapitulatif_Ventes_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.FRANCE).format(Date())}.pdf"

            // Créer le fichier dans le dossier Downloads
            val file = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Pour Android 10 et supérieur, utiliser MediaStore
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }

                val uri = requireContext().contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)

                if (uri == null) {
                    Toast.makeText(requireContext(), "Erreur: Impossible de créer le fichier", Toast.LENGTH_SHORT).show()
                    return
                }

                // Créer le PDF avec MediaStore
                requireContext().contentResolver.openOutputStream(uri)?.use { outputStream ->
                    creerPDF(outputStream)
                }

                // Ouvrir le PDF
                ouvrirPDF(uri)

                Toast.makeText(requireContext(), "✓ PDF enregistré dans Téléchargements: $fileName", Toast.LENGTH_LONG).show()
                return
            } else {
                // Pour les anciennes versions d'Android
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                File(downloadsDir, fileName)
            }

            // Pour les anciennes versions d'Android
            FileOutputStream(file).use { outputStream ->
                creerPDF(outputStream)
            }

            // Notifier le système du nouveau fichier
            val uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.provider",
                file
            )

            ouvrirPDF(uri)

            Toast.makeText(requireContext(), "✓ PDF enregistré dans Téléchargements: $fileName", Toast.LENGTH_LONG).show()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Erreur lors de la génération du PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun creerPDF(outputStream: java.io.OutputStream) {
        // Initialiser le PDF
        val pdfWriter = PdfWriter(outputStream)
        val pdfDocument = PdfDocument(pdfWriter)
        val document = Document(pdfDocument)

        // Police
        val boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD)
        val normalFont = PdfFontFactory.createFont(StandardFonts.HELVETICA)

        // Titre principal
        val titre = Paragraph("MAQUIS - RÉCAPITULATIF DES VENTES")
            .setFont(boldFont)
            .setFontSize(18f)
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginBottom(10f)
        document.add(titre)

        // Date
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
        val dateActuelle = dateFormat.format(Date())
        val dateParagraph = Paragraph("Date: $dateActuelle")
            .setFont(normalFont)
            .setFontSize(12f)
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginBottom(20f)
        document.add(dateParagraph)

        // Ligne de séparation
        document.add(Paragraph("═══════════════════════════════════════════════════════════════")
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginBottom(15f))

        // En-tête du tableau
        val sectionTitle = Paragraph("DÉTAILS DES VENTES")
            .setFont(boldFont)
            .setFontSize(14f)
            .setMarginBottom(10f)
        document.add(sectionTitle)

        // Créer un tableau pour les ventes
        val table = Table(UnitValue.createPercentArray(floatArrayOf(10f, 40f, 25f, 25f)))
            .setWidth(UnitValue.createPercentValue(100f))

        // En-têtes du tableau
        table.addHeaderCell(Paragraph("#").setFont(boldFont).setFontSize(10f))
        table.addHeaderCell(Paragraph("Produit").setFont(boldFont).setFontSize(10f))
        table.addHeaderCell(Paragraph("Date").setFont(boldFont).setFontSize(10f))
        table.addHeaderCell(Paragraph("Montant").setFont(boldFont).setFontSize(10f))

        // Remplir le tableau avec les ventes
        ventesList.forEachIndexed { index, vente ->
            table.addCell(Paragraph((index + 1).toString()).setFont(normalFont).setFontSize(9f))
            table.addCell(Paragraph(vente.nomProduit).setFont(normalFont).setFontSize(9f))
            table.addCell(Paragraph(vente.date).setFont(normalFont).setFontSize(9f))
            table.addCell(Paragraph("${vente.prixTotal.toInt()} FCFA").setFont(normalFont).setFontSize(9f))
        }

        document.add(table)

        // Ligne de séparation
        document.add(Paragraph("\n═══════════════════════════════════════════════════════════════")
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginTop(15f)
            .setMarginBottom(15f))

        // Résumé
        val resumeTitle = Paragraph("RÉSUMÉ")
            .setFont(boldFont)
            .setFontSize(14f)
            .setMarginBottom(10f)
        document.add(resumeTitle)

        val nombreVentes = Paragraph("Nombre de ventes: ${ventesList.size}")
            .setFont(normalFont)
            .setFontSize(12f)
        document.add(nombreVentes)

        val totalGeneral = ventesList.sumOf { it.prixTotal }.toInt()
        val totalParagraph = Paragraph("Total général: $totalGeneral FCFA")
            .setFont(boldFont)
            .setFontSize(14f)
            .setFontColor(ColorConstants.GREEN)
        document.add(totalParagraph)

        val moyenne = if (ventesList.isNotEmpty()) totalGeneral / ventesList.size else 0
        val moyenneParagraph = Paragraph("Vente moyenne: $moyenne FCFA")
            .setFont(normalFont)
            .setFontSize(12f)
        document.add(moyenneParagraph)

        // Pied de page
        document.add(Paragraph("\n═══════════════════════════════════════════════════════════════")
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginTop(20f))

        val footer = Paragraph("Merci pour votre confiance")
            .setFont(normalFont)
            .setFontSize(10f)
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginTop(5f)
        document.add(footer)

        // Fermer le document
        document.close()
    }

    private fun ouvrirPDF(uri: android.net.Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            // Vérifier qu'une application peut ouvrir le PDF
            if (intent.resolveActivity(requireContext().packageManager) != null) {
                startActivity(Intent.createChooser(intent, "Ouvrir le PDF avec"))
            } else {
                // Proposer de partager si aucune app pour ouvrir
                partagerPDFDirectement(uri)
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "PDF généré ! Consultez le dossier Téléchargements", Toast.LENGTH_LONG).show()
        }
    }

    private fun partagerPDFDirectement(uri: android.net.Uri) {
        try {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Récapitulatif des Ventes - Maquis")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, "Partager le PDF via"))
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "PDF enregistré dans Téléchargements", Toast.LENGTH_SHORT).show()
        }
    }

    private fun buildRecapitulatif(): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
        val dateActuelle = dateFormat.format(Date())

        val sb = StringBuilder()
        sb.append("═══════════════════════════\n")
        sb.append("    MAQUIS - RÉCAPITULATIF\n")
        sb.append("═══════════════════════════\n\n")
        sb.append("Date: $dateActuelle\n\n")
        sb.append("───────────────────────────\n")
        sb.append("DÉTAILS DES VENTES\n")
        sb.append("───────────────────────────\n\n")

        ventesList.forEachIndexed { index, vente ->
            sb.append("${index + 1}. ${vente.nomProduit}\n")
            sb.append("   Date: ${vente.date}\n")
            sb.append("   Montant: ${vente.prixTotal.toInt()} FCFA\n\n")
        }

        sb.append("───────────────────────────\n")
        sb.append("RÉSUMÉ\n")
        sb.append("───────────────────────────\n")
        sb.append("Nombre de ventes: ${ventesList.size}\n")
        val totalGeneral = ventesList.sumOf { it.prixTotal }.toInt()
        sb.append("Total général: $totalGeneral FCFA\n")
        val moyenne = if (ventesList.isNotEmpty()) totalGeneral / ventesList.size else 0
        sb.append("Vente moyenne: $moyenne FCFA\n")
        sb.append("\n═══════════════════════════\n")
        sb.append("  Merci pour votre confiance\n")
        sb.append("═══════════════════════════\n")

        return sb.toString()
    }

    private fun partagerRecapitulatif() {
        if (ventesList.isEmpty()) {
            Toast.makeText(requireContext(), "Aucune vente à partager", Toast.LENGTH_SHORT).show()
            return
        }

        val recap = buildRecapitulatif()

        // Partager via Intent
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Récapitulatif des Ventes - Maquis")
            putExtra(Intent.EXTRA_TEXT, recap)
        }

        startActivity(Intent.createChooser(shareIntent, "Partager via"))
    }

    private fun partagerFichier(file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.provider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Récapitulatif des Ventes - Maquis")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(shareIntent, "Partager le PDF via"))
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Erreur lors du partage: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}