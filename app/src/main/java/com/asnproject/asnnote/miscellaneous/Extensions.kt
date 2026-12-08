package com.asnproject.asnnote.miscellaneous

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.SystemClock
import android.text.Editable
import android.text.InputType
import android.text.Spannable
import android.text.Spanned
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.TypefaceSpan
import android.text.style.URLSpan
import android.view.KeyEvent
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.view.animation.AnimationUtils
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import com.asnproject.asnnote.R
import com.asnproject.asnnote.activities.TakeNote
import com.asnproject.asnnote.room.SpanRepresentation

fun String.applySpans(representations: List<SpanRepresentation>): Editable {
    val editable = Editable.Factory.getInstance().newEditable(this)
    representations.forEach { (bold, link, italic, monospace, strikethrough, start, end) ->
        try {
            if (bold) {
                editable.setSpan(StyleSpan(Typeface.BOLD), start, end)
            }
            if (italic) {
                editable.setSpan(StyleSpan(Typeface.ITALIC), start, end)
            }
            if (link) {
                editable.setSpan(URLSpan(getURL(start, end)), start, end)
            }
            if (monospace) {
                editable.setSpan(TypefaceSpan("monospace"), start, end)
            }
            if (strikethrough) {
                editable.setSpan(StrikethroughSpan(), start, end)
            }
        } catch (exception: Exception) {
            exception.printStackTrace()
        }
    }
    return editable
}

private fun String.getURL(start: Int, end: Int): String {
    return TakeNote.getURLFrom(substring(start.coerceIn(0, length), end.coerceIn(0, length)))
}

private fun Spannable.setSpan(span: Any, start: Int, end: Int) {
    setSpan(span, start, end.coerceAtMost(length), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
}

fun EditText.setOnNextAction(onNext: () -> Unit) {
    setRawInputType(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)

    setOnKeyListener { _, keyCode, event ->
        if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
            onNext()
            true
        } else false
    }

    setOnEditorActionListener { _, actionId, _ ->
        if (actionId == EditorInfo.IME_ACTION_NEXT) {
            onNext()
            true
        } else false
    }
}

fun Menu.add(title: Int, drawable: Int, onClick: (item: MenuItem) -> Unit): MenuItem {
    val menuItem = add(title)
    menuItem.setIcon(drawable)
    menuItem.setOnMenuItemClickListener { item ->
        onClick(item)
        false
    }
    menuItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
    return menuItem
}

private const val PRESS_SCALE = 0.96f
private const val LAUNCH_DEBOUNCE_MS = 600L
private var lastLaunchTime = 0L

/** Animasi sentuh ringan: sedikit mengecil saat ditekan, kembali halus saat dilepas. */
@SuppressLint("ClickableViewAccessibility")
fun View.addPressFeedback(pressedScale: Float = PRESS_SCALE) {
    val interpolator = AnimationUtils.loadInterpolator(context, R.interpolator.asn_ease_standard)
    val pressDuration = resources.getInteger(R.integer.asn_motion_micro).toLong()
    val releaseDuration = resources.getInteger(R.integer.asn_motion_short).toLong()

    setOnTouchListener { view, event ->
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> view.animate()
                .scaleX(pressedScale)
                .scaleY(pressedScale)
                .setDuration(pressDuration)
                .setInterpolator(interpolator)
                .start()

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> view.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(releaseDuration)
                .setInterpolator(interpolator)
                .start()
        }
        false
    }
}

/** Membuka activity sekali saja; ketukan ganda beruntun diabaikan agar tidak terbuka dua kali. */
fun Context.startActivityOnce(intent: Intent) {
    val now = SystemClock.elapsedRealtime()
    if (now - lastLaunchTime < LAUNCH_DEBOUNCE_MS) {
        return
    }
    lastLaunchTime = now
    startActivity(intent)
}
