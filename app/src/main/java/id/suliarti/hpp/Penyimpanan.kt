package id.suliarti.hpp

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class BatchTersimpan(val id: Long, val tanggal: Long, val catatan: String, val input: InputBatch)

/** Data disimpan di HP (offline), tidak dikirim ke mana pun. */
class Penyimpanan(context: Context) {
    private val sp = context.getSharedPreferences("hpp_suliarti", Context.MODE_PRIVATE)

    fun muatBatch(): List<BatchTersimpan> {
        val mentah = sp.getString(KUNCI_BATCH, "[]") ?: "[]"
        return try {
            val arr = JSONArray(mentah)
            (0 until arr.length()).map { keBatch(arr.getJSONObject(it)) }
        } catch (e: Exception) {
            // Jangan sampai riwayat hilang: simpan salinan data rusak dulu.
            sp.edit().putString(KUNCI_BATCH + "_rusak_" + System.currentTimeMillis(), mentah).apply()
            emptyList()
        }
    }

    fun simpanBatch(list: List<BatchTersimpan>) {
        val arr = JSONArray()
        list.forEach { arr.put(keJson(it)) }
        sp.edit().putString(KUNCI_BATCH, arr.toString()).apply()
    }

    fun muatTarif() = TarifShopee(
        adminPersen = baca("tarif_admin"),
        layananPersen = baca("tarif_layanan"),
        biayaPerPesanan = baca("tarif_per_pesanan"),
    )

    fun simpanTarif(t: TarifShopee) {
        sp.edit()
            .putString("tarif_admin", t.adminPersen.toString())
            .putString("tarif_layanan", t.layananPersen.toString())
            .putString("tarif_per_pesanan", t.biayaPerPesanan.toString())
            .apply()
    }

    private fun baca(k: String) = sp.getString(k, "0")?.toDoubleOrNull() ?: 0.0

    private fun keJson(b: BatchTersimpan): JSONObject {
        val i = b.input
        return JSONObject()
            .put("id", b.id).put("tanggal", b.tanggal).put("catatan", b.catatan)
            .put("mentahKg", i.beratMentahKg).put("matangGram", i.beratMatangGram)
            .put("gas", i.biayaGas).put("listrik", i.biayaListrik).put("tenaga", i.biayaTenaga)
            .put("admin", i.tarif.adminPersen).put("layanan", i.tarif.layananPersen)
            .put("perPesanan", i.tarif.biayaPerPesanan)
            .put("bahan", JSONArray().apply {
                i.bahan.forEach {
                    put(JSONObject().put("nama", it.nama).put("jumlah", it.jumlah)
                        .put("satuan", it.satuan).put("harga", it.hargaSatuan))
                }
            })
            .put("kemasan", JSONArray().apply {
                i.kemasan.forEach {
                    put(JSONObject().put("nama", it.nama).put("gram", it.gram).put("biaya", it.biayaKemasan)
                        .put("shopee", it.hargaShopee).put("offline", it.hargaOffline))
                }
            })
    }

    private fun keBatch(o: JSONObject): BatchTersimpan {
        val bahan = o.optJSONArray("bahan") ?: JSONArray()
        val kemasan = o.optJSONArray("kemasan") ?: JSONArray()
        return BatchTersimpan(
            id = o.getLong("id"),
            tanggal = o.optLong("tanggal", o.getLong("id")),
            catatan = o.optString("catatan", ""),
            input = InputBatch(
                bahan = (0 until bahan.length()).map {
                    val x = bahan.getJSONObject(it)
                    Bahan(x.optString("nama"), x.optDouble("jumlah", 0.0), x.optString("satuan"), x.optDouble("harga", 0.0))
                },
                beratMentahKg = o.optDouble("mentahKg", 0.0),
                beratMatangGram = o.optDouble("matangGram", 0.0),
                biayaGas = o.optDouble("gas", 0.0),
                biayaListrik = o.optDouble("listrik", 0.0),
                biayaTenaga = o.optDouble("tenaga", 0.0),
                kemasan = (0 until kemasan.length()).map {
                    val x = kemasan.getJSONObject(it)
                    Kemasan(x.optString("nama"), x.optDouble("gram", 0.0), x.optDouble("biaya", 0.0),
                        x.optDouble("shopee", 0.0), x.optDouble("offline", 0.0))
                },
                tarif = TarifShopee(o.optDouble("admin", 0.0), o.optDouble("layanan", 0.0), o.optDouble("perPesanan", 0.0)),
            ),
        )
    }

    companion object { private const val KUNCI_BATCH = "batch" }
}
