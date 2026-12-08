package com.asnproject.asnnote.fragments

import android.view.Menu
import android.view.MenuInflater
import androidx.navigation.fragment.findNavController
import com.asnproject.asnnote.R
import com.asnproject.asnnote.miscellaneous.add

class Notes : NoteFragment() {

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        menu.add(R.string.search, R.drawable.search) {
            // Ketukan ganda: tujuan sudah berpindah, aksi dari Notes tidak lagi valid.
            val navController = findNavController()
            if (navController.currentDestination?.id == R.id.Notes) {
                navController.navigate(R.id.NotesToSearch)
            }
        }
    }

    override fun getObservable() = model.baseNotes

    override fun getBackground() = R.drawable.notebook
}
