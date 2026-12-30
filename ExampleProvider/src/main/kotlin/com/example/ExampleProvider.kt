package com.example

import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.HomePageResponse
import com.lagradost.cloudstream3.MainPageRequest
import com.lagradost.cloudstream3.*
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
    }
}
