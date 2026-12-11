package com.example.iptvplayer.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.iptvplayer.App
import com.example.iptvplayer.databinding.ActivityChannelsBinding
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class ChannelsActivity : AppCompatActivity() {

    private lateinit var b: ActivityChannelsBinding
    private val repo get() = (application as App).repo
    private val queryFlow = MutableStateFlow("")
    private val typeFlow = MutableStateFlow("")

    private val adapter = EntryAdapter { entry ->
        startActivity(
            Intent(this, PlayerActivity::class.java)
                .putExtra("url", entry.url)
                .putExtra("name", entry.name)
        )
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityChannelsBinding.inflate(layoutInflater)
        setContentView(b.root)

        val playlistId = intent.getLongExtra("id", -1L)
        b.title.text = intent.getStringExtra("name") ?: ""

        b.list.layoutManager = LinearLayoutManager(this)
        b.list.adapter = adapter

        val labels = listOf("Todos", "Ao vivo", "Filmes", "Séries")
        val types = listOf("", "live", "movie", "series")
        b.filter.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
        b.filter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, rowId: Long) {
                typeFlow.value = types[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        b.search.doAfterTextChanged { queryFlow.value = it?.toString()?.trim().orEmpty() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(queryFlow.debounce(250), typeFlow) { q, t -> q to t }
                    .flatMapLatest { (q, t) -> repo.entries(playlistId, t, q) }
                    .collect { items ->
                        adapter.submitList(items)
                        b.count.text = "${items.size} itens (máx. 2000 exibidos)"
                    }
            }
        }
    }
}
