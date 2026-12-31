package com.example

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*

class ExampleProvider : MainAPI() {
    override var mainUrl = "https://contoh-tv.local"
    override var name = "TV Live Saya"
    override val hasMainPage = true
    override var lang = "id"
    override val supportedTypes = setOf(TvType.Live)

    // Daftar saluran TV (Nama, URL Stream .m3u8, URL Logo/Poster)
    data class SaluranTv(val nama: String, val streamUrl: String, val logo: String)

    private val daftarSaluran = listOf(
        SaluranTv(
            nama = "TVRI Nasional",
            streamUrl = "https://tvri.go.id",
            logo = "https://wikimedia.org"
        ),
        SaluranTv(
            nama = "Kompas TV",
            streamUrl = "https://contoh-link-stream-lain.m3u8",
            logo = "https://wikimedia.org"
        )
        // Tambahkan saluran lain di sini dengan format yang sama
    )

    // Menampilkan daftar saluran di halaman utama
    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val items = daftarSaluran.map { saluran ->
            newLiveSearchResponse(
                name = saluran.nama,
                url = saluran.streamUrl,
                type = TvType.Live
            ) {
                this.posterUrl = saluran.logo
            }
        }
        return newHomePageResponse(
            list = HomePageList("Saluran TV Langsung", items, isHorizontalImages = true),
            hasNext = false
        )
    }

    // Fitur pencarian saluran
    override suspend fun search(query: String): List<SearchResponse> {
        return daftarSaluran
            .filter { it.nama.contains(query, ignoreCase = true) }
            .map { saluran ->
                newLiveSearchResponse(saluran.nama, saluran.streamUrl, TvType.Live) {
                    this.posterUrl = saluran.logo
                }
            }
    }
