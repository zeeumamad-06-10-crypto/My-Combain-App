package com.example.bottomnavbarb

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.bottomnavbarb.databinding.FragmentNoteBinding
import org.json.JSONArray
import org.json.JSONObject

class NoteFragment : Fragment() {

    private lateinit var binding: FragmentNoteBinding
    private val PREFS_NAME = "MyNotesData"
    private val NOTES_KEY = "notes_list"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding = FragmentNoteBinding.inflate(inflater, container, false)

        // Load existing notes when view is created
        loadSavedData()

        // Save button click listener
        binding.saveBtn.setOnClickListener {
            val heading = binding.headingTxt.text.toString().trim()
            val note = binding.noteTxt.text.toString().trim()

            if (heading.isEmpty() || note.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter heading and note", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Add to view
            addNoteToView(heading, note)

            // Save to SharedPreferences
            saveNote(heading, note)

            // Clear inputs
            binding.headingTxt.text?.clear()
            binding.noteTxt.text?.clear()
        }

        return binding.root
    }

    private fun addNoteToView(heading: String, note: String) {
        val headingView = TextView(requireContext()).apply {
            text = heading
            textSize = 20f
            setTextColor(resources.getColor(android.R.color.white))
            setPadding(0, 16, 0, 0)
        }

        val noteView = TextView(requireContext()).apply {
            text = note
            textSize = 16f
            setTextColor(resources.getColor(android.R.color.white))
            setPadding(0, 4, 0, 16)
        }

        binding.notesContainer.addView(headingView)
        binding.notesContainer.addView(noteView)
    }

    private fun saveNote(heading: String, note: String) {
        val sharedPref = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonString = sharedPref.getString(NOTES_KEY, null)

        val notesArray = if (jsonString != null) JSONArray(jsonString) else JSONArray()

        val noteObject = JSONObject().apply {
            put("heading", heading)
            put("note", note)
        }

        notesArray.put(noteObject)

        with(sharedPref.edit()) {
            putString(NOTES_KEY, notesArray.toString())
            apply()
        }
    }

    private fun loadSavedData() {
        val sharedPref = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonString = sharedPref.getString(NOTES_KEY, null)

        if (jsonString != null) {
            val notesArray = JSONArray(jsonString)
            for (i in 0 until notesArray.length()) {
                val noteObject = notesArray.getJSONObject(i)
                val heading = noteObject.getString("heading")
                val note = noteObject.getString("note")
                addNoteToView(heading, note)
            }
        }
    }
}
