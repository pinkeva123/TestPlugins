package com.example

import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.HomePageResponse
import com.lagradost.cloudstream3.MainPageRequest
import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*
class ExampleProvider : MainAPI() { // All providers must be an instance of MainAPI
    override var mainUrl = "https://example.com/" 
    override var name = "Example provider"
    override val supportedTypes = setOf(TvType.Movie)

    override var lang = "id"

    // Enable this when your provider has a main page
    override val hasMainPage = true
    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val film = listOf(
            newMovieSearchResponse("Film Contoh Satu", "$mainUrl/1") {
                this.posterUrl = "https://picsum.photos/300/450?1"
            },
            newMovieSearchResponse("Film Contoh Dua", "$mainUrl/2") {
                this.posterUrl = "https://picsum.photos/300/450?2"
            }
        )
        return newHomePageResponse("Beranda Contoh", film)
    }
    // This function gets called when you search for something
    override suspend fun search(query: String): List<SearchResponse> {
        return listOf()
    }    override suspend fun load(url: String): LoadResponse {
        return newMovieLoadResponse("Film Contoh", url, TvType.Movie, url) {
            this.posterUrl = "https://picsum.photos/300/450?1"
            this.plot = "Ini halaman film contoh. Klik tombol putar buat ngetes videonya."
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        callback.invoke(
            newExtractorLink(
                "Contoh",
                "Video Contoh",
                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
            ) {
                this.quality = Qualities.P720.value
            }
        )
        return true
    }
}
