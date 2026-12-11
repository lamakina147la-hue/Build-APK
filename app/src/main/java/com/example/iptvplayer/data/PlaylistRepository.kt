package com.example.iptvplayer.data

import android.content.ContentResolver
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.BufferedReader

class PlaylistRepository(
    private val dao: AppDao,
    private val client: OkHttpClient,
    private val resolver: ContentResolver
) {
    val playlists: Flow<List<Playlist>> = dao.playlists()

    fun entries(id: Long, type: String, query: String): Flow<List<Entry>> = dao.search(id, type, query)

    suspend fun add(name: String, source: String): Result<Long> = withContext(Dispatchers.IO) {
        val id = dao.insertPlaylist(Playlist(name = name, source = source))
        runCatching { load(id); id }.onFailure { dao.deletePlaylist(id) }
    }

    suspend fun refresh(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { load(id) }
    }

    suspend fun delete(id: Long) = withContext(Dispatchers.IO) { dao.deletePlaylist(id) }

    private suspend fun load(id: Long) {
        val playlist = dao.playlist(id) ?: error("Lista não encontrada")
        val parsed = openReader(playlist.source).use { M3uParser.parse(it) }
        if (parsed.isEmpty()) error("Nenhum item encontrado na lista")
        val entries = parsed.map {
            Entry(
                playlistId = id,
                name = it.name,
                url = it.url,
                logo = it.logo,
                groupTitle = it.group,
                type = it.type
            )
        }
        dao.replaceEntries(playlist, entries)
    }

    private fun openReader(source: String): BufferedReader {
        if (source.startsWith("content://") || source.startsWith("file://")) {
            val stream = resolver.openInputStream(Uri.parse(source))
                ?: error("Não foi possível abrir o arquivo")
            return stream.bufferedReader()
        }
        val request = Request.Builder().url(source).header("User-Agent", "Mozilla/5.0").build()
        val response = client.newCall(request).execute()
        if (!response.isSuccessful) {
            val code = response.code
            response.close()
            error("HTTP $code")
        }
        val body = response.body
        if (body == null) {
            response.close()
            error("Resposta vazia")
        }
        return body.charStream().buffered()
    }
}
