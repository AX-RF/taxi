package com.taximeter.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.taximeter.app.databinding.FragmentTripSummaryBinding

class TripSummaryFragment : Fragment() {

    private var _binding: FragmentTripSummaryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTripSummaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Get data from arguments
        val distance = arguments?.getDouble("DISTANCE") ?: 0.0
        val duration = arguments?.getDouble("DURATION") ?: 0.0
        val fare = arguments?.getDouble("FARE") ?: 0.0
        val baseFare = arguments?.getDouble("BASE_FARE") ?: 0.0
        val distanceFare = arguments?.getDouble("DISTANCE_FARE") ?: 0.0
        val timeFare = arguments?.getDouble("TIME_FARE") ?: 0.0

        displaySummary(distance, duration, fare, baseFare, distanceFare, timeFare)
        setupListeners()
    }

    private fun displaySummary(
        distance: Double,
        duration: Double,
        fare: Double,
        baseFare: Double,
        distanceFare: Double,
        timeFare: Double
    ) {
        binding.apply {
            // Display main metrics
            tvTotalFare.text = String.format("%.2f DH", fare)
            tvDistance.text = String.format("%.2f km", distance)

            // Convert duration to minutes and seconds
            val totalSeconds = (duration * 60).toInt()
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            tvDuration.text = String.format("%d min %d sec", minutes, seconds)

            // Display fare breakdown
            tvBaseFare.text = String.format("%.2f DH", baseFare)
            tvDistanceFare.text = String.format("%.2f DH", distanceFare)
            tvTimeFare.text = String.format("%.2f DH", timeFare)
        }
    }

    private fun setupListeners() {
        binding.btnDone.setOnClickListener {
            // Go back to MeterFragment
            parentFragmentManager.popBackStack()
        }

        binding.btnSaveTrip.setOnClickListener {
            // TODO: Save trip to database
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(
            distance: Double,
            duration: Double,
            fare: Double,
            baseFare: Double,
            distanceFare: Double,
            timeFare: Double
        ): TripSummaryFragment {
            return TripSummaryFragment().apply {
                arguments = Bundle().apply {
                    putDouble("DISTANCE", distance)
                    putDouble("DURATION", duration)
                    putDouble("FARE", fare)
                    putDouble("BASE_FARE", baseFare)
                    putDouble("DISTANCE_FARE", distanceFare)
                    putDouble("TIME_FARE", timeFare)
                }
            }
        }
    }
}