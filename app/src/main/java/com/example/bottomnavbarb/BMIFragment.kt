package com.example.bottomnavbarb

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.bottomnavbarb.databinding.FragmentBMIBinding

class BMIFragment : Fragment() {

    private lateinit var binding: FragmentBMIBinding
    private val PREFS_NAME = "MyBMIData"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the fragment layout
        binding = FragmentBMIBinding.inflate(inflater, container, false)

        // Load saved data
        loadSavedData()

        // Calculate BMI button
        binding.calculateBtn.setOnClickListener {
            val heightStr = binding.heightEt.text.toString()
            val weightStr = binding.weightEt.text.toString()

            // Validate input
            if (heightStr.isEmpty() || weightStr.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter both height and weight", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val height = heightStr.toDoubleOrNull()
            val weight = weightStr.toDoubleOrNull()

            if (height == null || weight == null || height <= 0 || weight <= 0) {
                Toast.makeText(requireContext(), "Enter valid positive numbers", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Calculate BMI
            val bmi = weight / ((height / 100) * (height / 100))
            binding.resultTxt.text = String.format("BMI: %.2f", bmi)

            // Save data
            saveData(height, weight, bmi)
        }

        return binding.root
    }

    private fun saveData(height: Double, weight: Double, bmi: Double) {
        val sharedPref = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putFloat("height", height.toFloat())
            putFloat("weight", weight.toFloat())
            putFloat("bmi", bmi.toFloat())
            apply()
        }
    }

    private fun loadSavedData() {
        val sharedPref = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedHeight = sharedPref.getFloat("height", 0f)
        val savedWeight = sharedPref.getFloat("weight", 0f)
        val savedBmi = sharedPref.getFloat("bmi", 0f)

        if (savedHeight != 0f) binding.heightEt.setText(savedHeight.toString())
        if (savedWeight != 0f) binding.weightEt.setText(savedWeight.toString())
        if (savedBmi != 0f) binding.resultTxt.text = String.format("BMI: %.2f", savedBmi)
    }
}
