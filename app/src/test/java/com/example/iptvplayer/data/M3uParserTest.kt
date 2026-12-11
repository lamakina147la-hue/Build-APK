package com.example.iptvplayer.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.BufferedReader
import java.io.StringReader

class M3uParserTest {
    private val sample = """
        #EXTM3U
        #EXTINF:-1 tvg-id="a" tvg-logo="http://x/l.png" group-title="Noticias",Canal Um
        http://host/live/1.ts
        #EXTINF:-1 group-title="Filmes",Filme Dois
        http://host/movie/u/p/2.mp4
        #EXTINF:-1 group-title="Outros",Minha Serie S01E02
        http://host/series/u/p/3.mkv
    """.trimIndent()

    @Test
    fun parsesNamesLogosAndGroups() {
        val items = M3uParser.parse(BufferedReader(StringReader(sample)))
        assertEquals(3, items.size)
        assertEquals("Canal Um", items[0].name)
        assertEquals("http://x/l.png", items[0].logo)
        assertEquals("Noticias", items[0].group)
        assertEquals("http://host/live/1.ts", items[0].url)
    }

    @Test
    fun classifiesTypes() {
        val items = M3uParser.parse(BufferedReader(StringReader(sample)))
        assertEquals("live", items[0].type)
        assertEquals("movie", items[1].type)
        assertEquals("series", items[2].type)
    }
}
