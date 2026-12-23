package com.asnproject.asnnote.activities

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.forEach
import androidx.core.widget.doAfterTextChanged
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.asnproject.asnnote.R
import com.asnproject.asnnote.databinding.ActivityMainBinding
import com.asnproject.asnnote.miscellaneous.ExportHelper
import com.asnproject.asnnote.miscellaneous.add
import com.asnproject.asnnote.miscellaneous.fadeIn
import com.asnproject.asnnote.view.RevealView
import com.asnproject.asnnote.miscellaneous.startActivityOnce
import com.asnproject.asnnote.viewmodels.BaseNoteModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var configuration: AppBarConfiguration
    private lateinit var exportHelper: ExportHelper

    private val model: BaseNoteModel by viewModels()

    private var isSearchOpen = false

    private companion object {
        var hasRevealed = false
    }

    /**
     * Aktif hanya saat mode pilih terbuka atau halaman pencarian tampil. Saat aktif, tombol kembali
     * menutup mode pilih atau kembali ke halaman utama; saat nonaktif, perilaku bawaan sistem berlaku.
     */
    private val backCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            if (model.actionMode.isEnabled()) {
                model.actionMode.close(true)
            } else {
                navController.popBackStack(R.id.Notes, false)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(configuration)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.AppTheme)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        exportHelper = ExportHelper(this)

        setSupportActionBar(binding.Toolbar)
        onBackPressedDispatcher.addCallback(this, backCallback)
        setupNavigation()
        setupSearch()
        setupActionMode()
        setupFAB()

        if (savedInstanceState == null) playRevealOnce()
    }

    /** Masked reveal: hanya sekali setiap proses aplikasi dimulai. */
    private fun playRevealOnce() {
        if (hasRevealed) return
        hasRevealed = true
        if (!ValueAnimator.areAnimatorsEnabled()) return
        if (Build.VERSION.SDK_INT >= 31) {
            splashScreen.setOnExitAnimationListener { it.remove() }
        }
        (window.decorView as ViewGroup).addView(RevealView(this))
    }

    private fun updateBackCallback() {
        backCallback.isEnabled = isSearchOpen || model.actionMode.isEnabled()
    }

    private fun setupFAB() {
        binding.TakeNote.setOnClickListener {
            startActivityOnce(Intent(this, TakeNote::class.java))
        }
        binding.MakeList.setOnClickListener {
            startActivityOnce(Intent(this, MakeList::class.java))
        }
    }

    private fun setupActionMode() {
        binding.ActionMode.setNavigationOnClickListener { model.actionMode.close(true) }

        model.actionMode.enabled.observe(this) { enabled ->
            updateBackCallback()
            if (enabled) {
                binding.Toolbar.visibility = View.GONE
                binding.ActionMode.fadeIn()
            } else {
                binding.ActionMode.visibility = View.GONE
                binding.Toolbar.fadeIn()
            }
        }

        val menu = binding.ActionMode.menu
        val pinned = menu.add(R.string.pin, R.drawable.pin) {}
        val export = menu.add(R.string.export, R.drawable.export) { exportSelected() }
        val delete = menu.add(R.string.delete, R.drawable.delete) { confirmDelete() }

        model.actionMode.count.observe(this) { count ->
            if (count == 0) {
                menu.forEach { item -> item.setVisible(false) }
            } else {
                binding.ActionMode.title = count.toString()

                if (count == 1) {
                    val baseNote = model.actionMode.getFirstNote()
                    if (baseNote.pinned) {
                        pinned.setTitle(R.string.unpin)
                        pinned.setIcon(R.drawable.unpin)
                    } else {
                        pinned.setTitle(R.string.pin)
                        pinned.setIcon(R.drawable.pin)
                    }
                    pinned.setOnMenuItemClickListener {
                        model.pinBaseNote(!baseNote.pinned)
                        false
                    }
                }

                pinned.setVisible(count == 1)
                export.setVisible(count == 1)
                delete.setVisible(true)
            }
        }
    }

    private fun exportSelected() {
        exportHelper.export(model.actionMode.getFirstNote())
    }

    private fun confirmDelete() {
        MaterialAlertDialogBuilder(this)
            .setMessage(R.string.delete_selected_notes)
            .setPositiveButton(R.string.delete) { _, _ -> model.deleteBaseNotes() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.NavHostFragment) as NavHostFragment
        navController = navHostFragment.navController
        configuration = AppBarConfiguration(setOf(R.id.Notes))
        setupActionBarWithNavController(navController, configuration)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            handleDestinationChange(destination)
        }
    }

    private fun handleDestinationChange(destination: NavDestination) {
        val isNotes = destination.id == R.id.Notes
        isSearchOpen = destination.id == R.id.Search
        updateBackCallback()

        if (isNotes) {
            binding.TakeNote.fadeIn()
            binding.MakeList.fadeIn()
        } else {
            binding.TakeNote.visibility = View.GONE
            binding.MakeList.visibility = View.GONE
        }

        val search = binding.EnterSearchKeyword
        val inputManager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        supportActionBar?.setDisplayShowTitleEnabled(!isSearchOpen)

        if (isSearchOpen) {
            search.visibility = View.VISIBLE
            search.post {
                search.requestFocus()
                inputManager.showSoftInput(search, InputMethodManager.SHOW_IMPLICIT)
            }
        } else {
            search.visibility = View.GONE
            search.text?.clear()
            inputManager.hideSoftInputFromWindow(search.windowToken, 0)
        }
    }

    private fun setupSearch() {
        binding.EnterSearchKeyword.setText(model.searchQuery.value)
        binding.EnterSearchKeyword.doAfterTextChanged { text ->
            model.updateSearchKeyword(text?.trim()?.toString().orEmpty())
        }
    }
}
