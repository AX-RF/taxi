package com.taximeter.fragments

import android.graphics.Bitmap
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import com.journeyapps.barcodescanner.BarcodeEncoder
import com.taximeter.app.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Get data from arguments
        val driverName = arguments?.getString("DRIVER_NAME") ?: "KARIMA"
        val driverAge = arguments?.getInt("DRIVER_AGE") ?: 33
        val driverLicense = arguments?.getString("DRIVER_LICENSE") ?: "Permis A"

        // Display data
        binding.tvDriverName.text = "Name: $driverName"
        binding.tvAge.text = "Age: $driverAge"
        binding.tvLicense.text = "License: $driverLicense"

        // 🔹 Generate QR Code content
        val qrData = "Driver: $driverName\nAge: $driverAge\nLicense: $driverLicense"

        // 🔹 Generate QR code
        val bitmap = generateQrCode(qrData)
        binding.ivQrCode.setImageBitmap(bitmap)
    }

    private fun generateQrCode(data: String): Bitmap {
        val writer = MultiFormatWriter()
        val bitMatrix: BitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, 400, 400)
        val encoder = BarcodeEncoder()
        return encoder.createBitmap(bitMatrix)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(name: String, age: Int, license: String): ProfileFragment {
            return ProfileFragment().apply {
                arguments = Bundle().apply {
                    putString("DRIVER_NAME", name)
                    putInt("DRIVER_AGE", age)
                    putString("DRIVER_LICENSE", license)
                }
            }
        }
    }
}
