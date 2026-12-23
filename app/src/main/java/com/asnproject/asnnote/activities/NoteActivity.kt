package com.asnproject.asnnote.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.asnproject.asnnote.R
import com.asnproject.asnnote.databinding.ActivityNoteBinding
import com.asnproject.asnnote.miscellaneous.Constants
import com.asnproject.asnnote.miscellaneous.ExportHelper
import com.asnproject.asnnote.miscellaneous.add
import com.asnproject.asnnote.miscellaneous.fadeIn
import com.asnproject.asnnote.room.Type
import com.asnproject.asnnote.viewmodels.NoteModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.text.DateFormat

abstract class NoteActivity(private val type: Type) : AppCompatActivity() {

    internal lateinit var binding: ActivityNoteBinding
    internal val model: NoteModel by viewModels()
    private lateinit var exportHelper: ExportHelper

    override fun finish() {
        lifecycleScope.launch {
            model.saveNote()
            super.finish()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong("id", model.id)
        lifecycleScope.launch {
            model.saveNote()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        exportHelper = ExportHelper(this)
        model.type = type
        initialiseBinding()
        setContentView(binding.root)

        lifecycleScope.launch {
            if (model.isFirstInstance) {
                val persistedId = savedInstanceState?.getLong("id")
                val selectedId = intent.getLongExtra(Constants.SelectedBaseNote, 0L)
                model.setState(persistedId ?: selectedId)

                if (model.isNewNote && intent.action == Intent.ACTION_SEND) {
                    handleSharedNote()
                }

                model.isFirstInstance = false
            }

            setupToolbar()
            setupListeners()
            setStateFromModel()

            configureUI()
            binding.ScrollView.fadeIn()
        }
    }

    abstract fun configureUI()

    open fun setupListeners() {
        binding.EnterTitle.doAfterTextChanged { text ->
            model.title = requireNotNull(text).trim().toString()
        }
    }

    open fun setStateFromModel() {
        val formatter = DateFormat.getDateInstance(DateFormat.FULL)
        binding.DateCreated.text = formatter.format(model.timestamp)

        binding.EnterTitle.setText(model.title)

        binding.EnterBody.setEditableFactory(object : Editable.Factory() {

            override fun newEditable(source: CharSequence?): Editable {
                return model.body
            }
        })
    }

    private fun handleSharedNote() {
        val title = intent.getStringExtra(Intent.EXTRA_SUBJECT)

        val body = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)

        if (body != null) {
            model.body = Editable.Factory.getInstance().newEditable(body)
        }
        if (title != null) {
            model.title = title
        }
    }

    private fun export() {
        exportHelper.export(model.toBaseNote())
    }

    private fun delete() {
        MaterialAlertDialogBuilder(this)
            .setMessage(R.string.delete_note_forever)
            .setPositiveButton(R.string.delete) { _, _ ->
                lifecycleScope.launch {
                    model.deleteBaseNote()
                    super.finish()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun setupToolbar() {
        binding.Toolbar.setNavigationOnClickListener { finish() }

        val menu = binding.Toolbar.menu

        val pin = menu.add(R.string.pin, R.drawable.pin) { model.togglePin() }
        model.pinned.observe(this) { pinned -> bindPinned(pin, pinned) }

        menu.add(R.string.export, R.drawable.export) { export() }
        menu.add(R.string.delete, R.drawable.delete) { delete() }
    }

    private fun initialiseBinding() {
        binding = ActivityNoteBinding.inflate(layoutInflater)
        when (type) {
            Type.NOTE -> {
                binding.AddItem.visibility = View.GONE
                binding.RecyclerView.visibility = View.GONE
            }

            Type.LIST -> binding.EnterBody.visibility = View.GONE
        }

        binding.root.isSaveFromParentEnabled = false
    }

    private fun bindPinned(item: MenuItem, pinned: Boolean) {
        if (pinned) {
            item.setTitle(R.string.unpin)
            item.setIcon(R.drawable.unpin)
        } else {
            item.setTitle(R.string.pin)
            item.setIcon(R.drawable.pin)
        }
    }
}
