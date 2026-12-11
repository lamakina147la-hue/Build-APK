package com.example.iptvplayer.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
abstract class AppDao {

    @Query("SELECT * FROM playlists ORDER BY id DESC")
    abstract fun playlists(): Flow<List<Playlist>>

    @Query("SELECT * FROM playlists WHERE id = :id")
    abstract suspend fun playlist(id: Long): Playlist?

    @Insert
    abstract suspend fun insertPlaylist(p: Playlist): Long

    @Update
    abstract suspend fun updatePlaylist(p: Playlist)

    @Query("DELETE FROM playlists WHERE id = :id")
    abstract suspend fun deletePlaylist(id: Long)

    @Insert
    abstract suspend fun insertEntries(list: List<Entry>)

    @Query("DELETE FROM entries WHERE playlistId = :id")
    abstract suspend fun clearEntries(id: Long)

    @Query(
        "SELECT * FROM entries WHERE playlistId = :id " +
            "AND (:type = '' OR type = :type) " +
            "AND name LIKE '%' || :q || '%' " +
            "ORDER BY name COLLATE NOCASE LIMIT 2000"
    )
    abstract fun search(id: Long, type: String, q: String): Flow<List<Entry>>

    @Transaction
    open suspend fun replaceEntries(playlist: Playlist, list: List<Entry>) {
        clearEntries(playlist.id)
        insertEntries(list)
        updatePlaylist(playlist.copy(updatedAt = System.currentTimeMillis(), itemCount = list.size))
    }
}
