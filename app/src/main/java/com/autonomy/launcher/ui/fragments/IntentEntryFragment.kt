package com.autonomy.launcher.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.autonomy.launcher.R

class IntentEntryFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_intent_entry, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etIntention = view.findViewById<EditText>(R.id.etIntention)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmit)

        btnSubmit.setOnClickListener {
            val intention = etIntention.text.toString().trim()
            if (intention.isNotEmpty()) {
                Toast.makeText(requireContext(), "Intention captured: $intention", Toast.LENGTH_SHORT).show()
                etIntention.text.clear()
            } else {
                Toast.makeText(requireContext(), "Please enter your intention", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
