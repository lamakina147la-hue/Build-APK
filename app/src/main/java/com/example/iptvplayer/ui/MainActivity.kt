package com.example.iptvplayer.ui

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.iptvplayer.App
import com.example.iptvplayer.data.Playlist
import com.example.iptvplayer.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private val repo get() = (application as App).repo

    private val adapter = PlaylistAdapter(
        onClick = { openPlaylist(it) },
        onLongClick = { showActions(it) }
    )

    private val pickFile = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
            }
            val name = uri.lastPathSegment?.substringAfterLast('/') ?: "Arquivo"
            addPlaylist(name, uri.toString())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.list.layoutManager = LinearLayoutManager(this)
        b.list.adapter = adapter
        b.btnUrl.setOnClickListener { showUrlDialog() }
        b.btnFile.setOnClickListener { pickFile.launch(arrayOf("*/*")) }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                repo.playlists.collect { lists ->
                    adapter.submitList(lists)
                    b.empty.visibility = if (lists.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun openPlaylist(p: Playlist) {
        startActivity(
            Intent(this, ChannelsActivity::class.java)
                .putExtra("id", p.id)
                .putExtra("name", p.name)
        )
    }

    private fun showActions(p: Playlist) {
        AlertDialog.Builder(this)
            .setTitle(p.name)
            .setItems(arrayOf("Atualizar", "Excluir")) { _, which ->
                if (which == 0) refreshPlaylist(p) else lifecycleScope.launch { repo.delete(p.id) }
            }
            .show()
    }

    private fun showUrlDialog() {
        val pad = (16 * resources.displayMetrics.density).toInt()
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, 0)
        }
        val nameEt = EditText(this).apply {
            hint = "Nome da lista"
            setSingleLine()
        }
        val urlEt = EditText(this).apply {
            hint = "http://servidor/lista.m3u"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            setSingleLine()
        }
        box.addView(nameEt)
        box.addView(urlEt)
        AlertDialog.Builder(this)
            .setTitle("Adicionar lista por URL")
            .setView(box)
            .setPositiveButton("Importar") { _, _ ->
                val url = urlEt.text.toString().trim()
                val name = nameEt.text.toString().trim().ifEmpty { "Minha lista" }
                if (url.isNotEmpty()) addPlaylist(name, url)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun addPlaylist(name: String, source: String) {
        setBusy(true)
        lifecycleScope.launch {
            val result = repo.add(name, source)
            setBusy(false)
            result
                .onSuccess { toast("Lista importada") }
                .onFailure { toast("Falha ao importar: ${it.message}") }
        }
    }

    private fun refreshPlaylist(p: Playlist) {
        setBusy(true)
        lifecycleScope.launch {
            val result = repo.refresh(p.id)
            setBusy(false)
            result
                .onSuccess { toast("Lista atualizada") }
                .onFailure { toast("Falha ao atualizar: ${it.message}") }
        }
    }

    private fun setBusy(busy: Boolean) {
        b.progress.visibility = if (busy) View.VISIBLE else View.GONE
        b.btnUrl.isEnabled = !busy
        b.btnFile.isEnabled = !busy
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}
