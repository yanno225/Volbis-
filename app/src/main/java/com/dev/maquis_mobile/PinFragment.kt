package com.dev.maquis_mobile

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.dev.maquis_mobile.databinding.FragmentPinBinding

class PinFragment : Fragment() {
    private var _binding: FragmentPinBinding? = null
    private val binding get() = _binding!!

    private val pinLength = 4
    private var pinInput = StringBuilder()
    private var pinAttendu: String = "1234" // À remplacer par le PIN réel du gérant

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Récupérer le PIN attendu passé en argument si besoin
        arguments?.getString("PIN_ATTENDU")?.let { pinAttendu = it }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPinBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupKeypad()
        updatePinIndicators()
        binding.tvError.visibility = View.GONE
    }

    private fun setupKeypad() {
        val buttons = listOf(
            binding.btn0, binding.btn1, binding.btn2, binding.btn3,
            binding.btn4, binding.btn5, binding.btn6, binding.btn7, binding.btn8, binding.btn9
        )
        buttons.forEach { btn ->
            btn.setOnClickListener {
                if (pinInput.length < pinLength) {
                    pinInput.append(btn.text)
                    updatePinIndicators()
                    binding.tvError.visibility = View.GONE
                }
            }
        }
        binding.btnClear.setOnClickListener {
            if (pinInput.isNotEmpty()) {
                pinInput.deleteAt(pinInput.length - 1)
                updatePinIndicators()
                binding.tvError.visibility = View.GONE
            }
        }
        binding.btnValidate.setOnClickListener {
            validatePin()
        }
    }

    private fun updatePinIndicators() {
        val dots = listOf(binding.pinDot1, binding.pinDot2, binding.pinDot3, binding.pinDot4)
        for (i in 0 until pinLength) {
            if (i < pinInput.length) {
                dots[i].setBackgroundResource(R.drawable.pin_dot_filled)
            } else {
                dots[i].setBackgroundResource(R.drawable.pin_dot_empty)
            }
        }
    }

    private fun validatePin() {
        if (pinInput.length == pinLength) {
            if (pinInput.toString() == pinAttendu) {
                try {
                    // Accès à l'interface gérant - rediriger vers MainActivity
                    Log.d("PinFragment", "Code PIN correct, redirection vers MainActivity")
                    val intent = Intent(requireActivity(), MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    requireActivity().finish() // Fermer PinActivity
                } catch (e: Exception) {
                    Log.e("PinFragment", "Erreur lors de la redirection", e)
                    Toast.makeText(requireContext(), "Erreur lors de l'ouverture de l'application", Toast.LENGTH_LONG).show()
                }
            } else {
                binding.tvError.visibility = View.VISIBLE
                binding.tvError.text = "Code incorrect"
                pinInput.clear()
                updatePinIndicators()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
