package com.asnproject.asnnote.miscellaneous

import android.view.View
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.RecyclerView
import com.asnproject.asnnote.R

/** Menampilkan view dengan pudar singkat. Skala animasi sistem tetap dihormati. */
fun View.fadeIn() {
    if (visibility == View.VISIBLE && alpha == 1f) return
    alpha = 0f
    visibility = View.VISIBLE
    animate().alpha(1f).setDuration(resources.getInteger(R.integer.asn_motion_in).toLong()).start()
}

fun RecyclerView.useSoftAnimator() {
    itemAnimator = DefaultItemAnimator().apply {
        addDuration = 160
        removeDuration = 120
        moveDuration = 180
        changeDuration = 120
    }
}
