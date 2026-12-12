package com.example.data.remote

import com.example.BuildConfig
import com.example.data.model.AppNotification
import com.example.data.model.Order
import com.example.data.model.OrderReport
import com.example.data.model.Product
import com.example.data.model.Setoran
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class SawitApiService(
    initialBaseUrl: String = DEFAULT_BASE_URL
) {
    @Volatile
    var baseUrl: String = sanitizeUrl(initialBaseUrl)
        private set

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun updateBaseUrl(newUrl: String) {
        baseUrl = sanitizeUrl(newUrl)
    }

    suspend fun fetchOrders(status: String = "semua"): List<Order> = withContext(Dispatchers.IO) {
        val encodedStatus = URLEncoder.encode(status, "UTF-8")
        val req = Request.Builder()
            .url("$baseUrl/api/orders?status=$encodedStatus")
            .get()
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IllegalStateException("Gagal memuat orderan (${res.code})")
            }
            val arr = JSONArray(body)
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { add(Order.fromJson(it)) }
                }
            }
        }
    }

    suspend fun updateOrderStatus(orderId: Int, newStatus: String): Order = withContext(Dispatchers.IO) {
        val payload = JSONObject().put("status", newStatus).toString()
        val req = Request.Builder()
            .url("$baseUrl/api/orders/$orderId/status")
            .patch(payload.toRequestBody(jsonMediaType))
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IllegalStateException("Gagal memperbarui status order")
            }
            Order.fromJson(JSONObject(body))
        }
    }

    suspend fun deleteOrder(orderId: Int) = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$baseUrl/api/orders/$orderId")
            .delete()
            .build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) {
                throw IllegalStateException("Gagal menghapus order")
            }
        }
    }

    suspend fun deleteAllOrders() = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$baseUrl/api/orders")
            .delete()
            .build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) {
                throw IllegalStateException("Gagal menghapus semua order")
            }
        }
    }

    suspend fun fetchReports(period: String = "semua"): OrderReport = withContext(Dispatchers.IO) {
        val encodedPeriod = URLEncoder.encode(period, "UTF-8")
        val req = Request.Builder()
            .url("$baseUrl/api/reports?period=$encodedPeriod")
            .get()
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IllegalStateException("Gagal memuat laporan orderan")
            }
            OrderReport.fromJson(JSONObject(body))
        }
    }

    suspend fun fetchSetoran(): List<Setoran> = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$baseUrl/api/setoran")
            .get()
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IllegalStateException("Gagal memuat riwayat setoran")
            }
            val arr = JSONArray(body)
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { add(Setoran.fromJson(it)) }
                }
            }
        }
    }

    suspend fun createSetoran(
        amount: Int,
        method: String,
        depositorName: String,
        depositDate: String,
        referenceNo: String = "",
        notes: String = ""
    ): Setoran = withContext(Dispatchers.IO) {
        val payload = JSONObject()
            .put("amount", amount)
            .put("method", method)
            .put("depositor_name", depositorName)
            .put("deposit_date", depositDate)
            .put("reference_no", referenceNo)
            .put("notes", notes)
            .toString()
        val req = Request.Builder()
            .url("$baseUrl/api/setoran")
            .post(payload.toRequestBody(jsonMediaType))
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (res.code != 201 && !res.isSuccessful) {
                throw IllegalStateException("Gagal menyimpan setoran")
            }
            Setoran.fromJson(JSONObject(body))
        }
    }

    suspend fun verifySetoran(setoranId: Int): Setoran = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$baseUrl/api/setoran/$setoranId/verify")
            .patch("{}".toRequestBody(jsonMediaType))
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IllegalStateException("Gagal memverifikasi setoran")
            }
            Setoran.fromJson(JSONObject(body))
        }
    }

    suspend fun deleteSetoran(setoranId: Int) = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$baseUrl/api/setoran/$setoranId")
            .delete()
            .build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) {
                throw IllegalStateException("Gagal menghapus data setoran")
            }
        }
    }

    suspend fun clearAllSetoran() = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$baseUrl/api/setoran")
            .delete()
            .build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) {
                throw IllegalStateException("Gagal membersihkan semua setoran")
            }
        }
    }

    suspend fun fetchProducts(): List<Product> = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$baseUrl/api/products")
            .get()
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IllegalStateException("Gagal memuat daftar produk")
            }
            val arr = JSONArray(body)
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { add(Product.fromJson(it)) }
                }
            }
        }
    }

    suspend fun fetchNotifications(): List<AppNotification> = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$baseUrl/api/notifications")
            .get()
            .build()
        client.newCall(req).execute().use { res ->
            val body = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IllegalStateException("Gagal memuat notifikasi")
            }
            val arr = JSONArray(body)
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { add(AppNotification.fromJson(it)) }
                }
            }
        }
    }

    suspend fun markNotificationRead(notificationId: Int) = withContext(Dispatchers.IO) {
        val patchReq = Request.Builder()
            .url("$baseUrl/api/notifications/$notificationId/read")
            .patch("{}".toRequestBody(jsonMediaType))
            .build()
        client.newCall(patchReq).execute().use { res ->
            if (res.isSuccessful) return@withContext
            if (res.code == 404 || res.code == 405) {
                val postReq = Request.Builder()
                    .url("$baseUrl/api/notifications/$notificationId/read")
                    .post("{}".toRequestBody(jsonMediaType))
                    .build()
                client.newCall(postReq).execute().close()
            }
        }
    }

    suspend fun markAllNotificationsRead() = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("$baseUrl/api/notifications/read-all")
            .patch("{}".toRequestBody(jsonMediaType))
            .build()
        client.newCall(req).execute().close()
    }

    companion object {
        val DEFAULT_BASE_URL: String = BuildConfig.DEFAULT_API_BASE_URL

        fun sanitizeUrl(raw: String): String {
            val trimmed = raw.trim().replace(Regex("/+$"), "")
            return trimmed.ifEmpty { DEFAULT_BASE_URL }
        }
    }
}
