package com.caterlink.app.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * Kontrak REST API backend CaterLink (Node.js + WhatsApp Meta Cloud API).
 *
 * Pada tahap ini aplikasi berjalan offline (Room) sehingga endpoint berikut
 * hanya didefinisikan strukturnya dan BELUM diaktifkan. Disiapkan agar mudah
 * disambungkan ke backend di kemudian hari.
 */
interface CaterLinkApiService {

    @GET("pesanan")
    suspend fun getPesanan(): List<Any>

    @POST("pesanan/status")
    suspend fun updateStatus(@Body body: Map<String, String>): Any

    @POST("whatsapp/notify")
    suspend fun notifyWhatsApp(@Body body: Map<String, String>): Any
}
