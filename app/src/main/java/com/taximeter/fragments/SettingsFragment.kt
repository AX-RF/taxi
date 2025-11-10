package com.taximeter.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.taximeter.app.databinding.FragmentSettingsBinding
import com.taximeter.app.ui.auth.LoginActivity

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.apply {
            // Rate Settings
            cardRateSettings.setOnClickListener {
                showRateSettingsDialog()
            }

            // Language Settings
            cardLanguage.setOnClickListener {
                showLanguageDialog()
            }

            // Notifications
            switchNotifications.setOnCheckedChangeListener { _, isChecked ->
                Toast.makeText(
                    requireContext(),
                    if (isChecked) "Notifications enabled" else "Notifications disabled",
                    Toast.LENGTH_SHORT
                ).show()
            }

            // Dark Mode
            switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
                Toast.makeText(
                    requireContext(),
                    if (isChecked) "Dark mode enabled" else "Dark mode disabled",
                    Toast.LENGTH_SHORT
                ).show()
            }

            // About
            cardAbout.setOnClickListener {
                showAboutDialog()
            }

            // Logout
            btnLogout.setOnClickListener {
                showLogoutDialog()
            }
        }
    }

    private fun showRateSettingsDialog() {
        val builder = AlertDialog.Builder(requireContext())
        val dialogView = layoutInflater.inflate(
            com.taximeter.app.R.layout.dialog_rate_settings,
            null
        )

        // Get references to EditTexts
        val etBaseFare = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(
            com.taximeter.app.R.id.etBaseFare
        )
        val etFarePerKm = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(
            com.taximeter.app.R.id.etFarePerKm
        )
        val etFarePerMinute = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(
            com.taximeter.app.R.id.etFarePerMinute
        )

        // Load current rates from SharedPreferences
        val prefs = requireContext().getSharedPreferences("TaximeterPrefs", android.content.Context.MODE_PRIVATE)
        etBaseFare.setText(prefs.getFloat("base_fare", 2.5f).toString())
        etFarePerKm.setText(prefs.getFloat("fare_per_km", 1.5f).toString())
        etFarePerMinute.setText(prefs.getFloat("fare_per_minute", 0.5f).toString())

        builder.setView(dialogView)
            .setTitle("Rate Settings")
            .setPositiveButton("Save") { dialog, _ ->
                // Save to SharedPreferences
                val baseFare = etBaseFare.text.toString().toFloatOrNull() ?: 2.5f
                val farePerKm = etFarePerKm.text.toString().toFloatOrNull() ?: 1.5f
                val farePerMinute = etFarePerMinute.text.toString().toFloatOrNull() ?: 0.5f

                prefs.edit().apply {
                    putFloat("base_fare", baseFare)
                    putFloat("fare_per_km", farePerKm)
                    putFloat("fare_per_minute", farePerMinute)
                    apply()
                }

                // Reload rates in MainActivity
                (activity as? com.taximeter.ui.main.MainActivity)?.reloadRates()

                Toast.makeText(requireContext(), "Rates saved successfully", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showLanguageDialog() {
        val languages = arrayOf("English", "Français", "العربية")
        var selectedLanguage = 0

        AlertDialog.Builder(requireContext())
            .setTitle("Choose Language")
            .setSingleChoiceItems(languages, selectedLanguage) { _, which ->
                selectedLanguage = which
            }
            .setPositiveButton("OK") { dialog, _ ->
                Toast.makeText(
                    requireContext(),
                    "Language: ${languages[selectedLanguage]}",
                    Toast.LENGTH_SHORT
                ).show()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("About Taximeter")
            .setMessage(
                """
                Taximeter App v1.0
                
                A professional taxi meter application for drivers.
                
                Features:
                • Real-time fare calculation
                • Trip history tracking
                • Google Maps integration
                • Customizable rates
                
                © 2024 Taximeter
                """.trimIndent()
            )
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                logout()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun logout() {
        // TODO: Clear user session/preferences
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}