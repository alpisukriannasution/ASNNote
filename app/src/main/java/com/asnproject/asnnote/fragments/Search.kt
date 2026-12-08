package com.asnproject.asnnote.fragments

import android.os.Bundle
import android.view.View
import com.asnproject.asnnote.R

class Search : NoteFragment() {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.RecyclerView?.scrollIndicators = View.SCROLL_INDICATOR_TOP
    }

    override fun getBackground() = R.drawable.search

    override fun getObservable() = model.searchResults
}
