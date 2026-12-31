package com.example

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.app
import java.net.URLEncoder
import com.lagradost.cloudstream3.utils.*
class ExampleProvider : MainAPI() {
    override var mainUrl = "https://archive.org"
    override var name = "Film Klasik"
    override val hasMainPage = true
    override var lang = "en"
    override val supportedTypes = setOf(TvType.Movie,TvType.Live)

    private fun parseList(json: String): List<SearchResponse> {
        val regex = Regex("\"identifier\":\"([^\"]+)\",\"title\":\"([^\"]+)\"")
        return regex.findAll(json).map { m ->
            val id = m.groupValues[1]
            val title = m.groupValues[2]
            newMovieSearchResponse(title, id, TvType.Movie) {
                posterUrl = "https://archive.org/services/img/$id"
            }
        }.toList()
    }

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val url = "https://archive.org/advancedsearch.php?q=collection%3Asilent_films+AND+mediatype%3Amovies&fl[]=identifier&fl[]=title&sort[]=downloads+desc&rows=30&output=json"
        val json = app.get(url).text
        return newHomePageResponse(listOf(HomePageList("Live Streaming", listOf(newMovieSearchResponse("Channel Tes Live", "live|Channel Tes Live|https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8", TvType.Live))),HomePageList("Film Klasik Populer", parseList(json))))
    }

    override suspend fun search(query: String): List<SearchResponse> {
        val q = URLEncoder.encode("title:($query) AND collection:silent_films AND mediatype:movies", "UTF-8")
        val url = "https://archive.org/advancedsearch.php?q=$q&fl[]=identifier&fl[]=title&sort[]=downloads+desc&rows=30&output=json"
        val json = app.get(url).text
        return parseList(json)
    }

    override suspend fun load(url: String): LoadResponse {if (url.startsWith("live|")) { val p = url.split("|", limit = 3); return newMovieLoadResponse(p[1], url, TvType.Live, p[2]) }
        val id = url
        val json = app.get("https://archive.org/metadata/$id").text
        val title = Regex("\"title\":\"([^\"]+)\"").find(json)?.groupValues?.get(1) ?: id
        return newMovieLoadResponse(title, id, TvType.Movie, id) {
            posterUrl = "https://archive.org/services/img/$id"
            plot = "Film klasik dari Archive.org"
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {if (data.startsWith("http")) { callback.invoke(newExtractorLink(name, "Live", data, ExtractorLinkType.M3U8)); return true }
        val id = data
        val json = app.get("https://archive.org/metadata/$id").text
        val regex = Regex("\"name\":\"([^\"]+\\.mp4)\"")
        val files = regex.findAll(json).map { it.groupValues[1] }.distinct().toList()
        val sorted = files.sortedByDescending { it.contains("512kb") }
        for (file in sorted) {
            val link = "https://archive.org/download/$id/" + file.replace(" ", "%20")
            callback.invoke(
                newExtractorLink("Archive", file, link) {
                    this.quality = Qualities.Unknown.value
                }
            )
        }
        return sorted.isNotEmpty()
    }
}
