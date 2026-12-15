package id.suliarti.hpp

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Ringkasan batch yang dibekukan saat disimpan (tidak ikut berubah kalau harga diubah). */
data class CatatanBatch(
    val id: Long,
    val catatan: String,
    val kgKupas: Double,
    val hasilKg: Double,
    val totalBiaya: Double,
    val hppPerKg: Double,
)

/** Data disimpan di HP (offline), tidak dikirim ke mana pun. */
class Penyimpanan(context: Context) {
    private val sp = context.getSharedPreferences("hpp_suliarti", Context.MODE_PRIVATE)

    fun muatResepTeks(): Map<String, String>? {
        val s = sp.getString(KUNCI_RESEP, null) ?: return null
        return try {
            val o = JSONObject(s)
            o.keys().asSequence().associateWith { o.optString(it) }
        } catch (e: Exception) { null }
    }

    fun simpanResepTeks(data: Map<String, String>) {
        sp.edit().putString(KUNCI_RESEP, JSONObject(data).toString()).apply()
    }

    fun muatRiwayat(): List<CatatanBatch> {
        val mentah = sp.getString(KUNCI_RIWAYAT, "[]") ?: "[]"
        return try {
            val arr = JSONArray(mentah)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                CatatanBatch(o.getLong("id"), o.optString("catatan"), o.optDouble("kg", 0.0),
                    o.optDouble("hasil", 0.0), o.optDouble("biaya", 0.0), o.optDouble("hpp", 0.0))
            }
        } catch (e: Exception) {
            sp.edit().putString(KUNCI_RIWAYAT + "_rusak_" + System.currentTimeMillis(), mentah).apply()
            emptyList()
        }
    }

    fun simpanRiwayat(list: List<CatatanBatch>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("id", it.id).put("catatan", it.catatan).put("kg", it.kgKupas)
                .put("hasil", it.hasilKg).put("biaya", it.totalBiaya).put("hpp", it.hppPerKg))
        }
        sp.edit().putString(KUNCI_RIWAYAT, arr.toString()).apply()
    }

    fun muatKg(): String = sp.getString("kg_terakhir", "10") ?: "10"
    fun simpanKg(kg: String) = sp.edit().putString("kg_terakhir", kg).apply()

    companion object {
        private const val KUNCI_RESEP = "resep_v2"
        private const val KUNCI_RIWAYAT = "riwayat_v2"
    }
}
