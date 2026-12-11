package com.example.iptvplayer.data

import java.io.BufferedReader

data class ParsedItem(
    val name: String,
    val url: String,
    val logo: String?,
    val group: String?,
    val type: String
)

object M3uParser {
    private val attrRegex = Regex("""([\w-]+)="([^"]*)"""")
    private val episodeRegex = Regex("""s\d{1,2}\s?e\d{1,3}""")

    fun parse(reader: BufferedReader): List<ParsedItem> {
        val out = ArrayList<ParsedItem>()
        var name: String? = null
        var logo: String? = null
        var group: String? = null

        for (raw in reader.lineSequence()) {
            val line = raw.trim()
            if (line.startsWith("#EXTINF", ignoreCase = true)) {
                val matches = attrRegex.findAll(line).toList()
                val attrs = matches.associate { it.groupValues[1].lowercase() to it.groupValues[2] }
                logo = attrs["tvg-logo"]?.ifBlank { null }
                group = attrs["group-title"]?.ifBlank { null }
                val from = matches.lastOrNull()?.range?.last ?: 0
                val comma = line.indexOf(',', from)
                val title = if (comma >= 0) line.substring(comma + 1).trim() else ""
                name = title.ifBlank { attrs["tvg-name"] ?: "" }
            } else if (line.startsWith("#EXTGRP:", ignoreCase = true)) {
                if (group == null) group = line.substringAfter(':').trim().ifBlank { null }
            } else if (line.isEmpty() || line.startsWith("#")) {
                // comentário ou diretiva ignorada
            } else if (line.contains("://")) {
                val title = name?.ifBlank { null } ?: line
                out.add(ParsedItem(title, line, logo, group, classify(title, line, group)))
                name = null
                logo = null
                group = null
            }
        }
        return out
    }

    fun classify(name: String, url: String, group: String?): String {
        val u = url.lowercase()
        val g = group?.lowercase().orEmpty()
        val n = name.lowercase()
        return when {
            "/series/" in u || episodeRegex.containsMatchIn(n) || g.contains("serie") || g.contains("série") -> "series"
            "/movie/" in u || g.contains("filme") || g.contains("movie") ||
                u.endsWith(".mp4") || u.endsWith(".mkv") || u.endsWith(".avi") -> "movie"
            else -> "live"
        }
    }
}
