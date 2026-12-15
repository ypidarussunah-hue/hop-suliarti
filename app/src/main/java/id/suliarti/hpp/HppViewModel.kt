package id.suliarti.hpp

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel

class KemasanForm(nama: String, isi: String, harga: String, offline: String) {
    var nama by mutableStateOf(nama)
    var isi by mutableStateOf(isi)
    var harga by mutableStateOf(harga)
    var offline by mutableStateOf(offline)
    fun keKemasan() = KemasanResep(nama.trim(), Angka.parse(isi), Angka.parse(harga), Angka.parse(offline))
}

class HppViewModel(app: Application) : AndroidViewModel(app) {
    private val penyimpanan = Penyimpanan(app)

    /** Isian variabel (teks apa adanya seperti diketik). */
    val isian = mutableStateMapOf<String, String>()
    val kemasan = mutableStateListOf<KemasanForm>()
    val riwayat = mutableStateListOf<CatatanBatch>().apply { addAll(penyimpanan.muatRiwayat()) }

    var kgKupas by mutableStateOf(penyimpanan.muatKg())
        private set
    var catatan by mutableStateOf("")

    init {
        val tersimpan = penyimpanan.muatResepTeks()
        if (tersimpan == null) isiDefault() else muatDariTeks(tersimpan)
    }

    fun ubahKg(v: String) { kgKupas = v; penyimpanan.simpanKg(v) }

    fun nilai(kunci: String): String = isian[kunci] ?: ""
    fun ubah(kunci: String, v: String) { isian[kunci] = v; simpan() }

    fun resep(): Resep {
        fun n(k: String) = Angka.parse(nilai(k))
        return Resep(
            basisKg = n(BASIS), minyakLiter = n(MINYAK), gasKg = n(GAS),
            tambahanNama = nilai(TAMBAHAN_NAMA), tambahanGram = n(TAMBAHAN_GRAM),
            listrikRp = n(LISTRIK), upahRp = n(UPAH), hasilGorengKg = n(HASIL),
            hargaBawangKg = n(H_BAWANG), hargaMinyakLiter = n(H_MINYAK), hargaGasKg = n(H_GAS),
            hargaTambahanKg = n(H_TAMBAHAN), labelPerPcs = n(LABEL), marginPersen = n(MARGIN),
            pembulatan = n(BULAT), shopeePotonganPersen = n(SHOPEE_PERSEN), shopeePerPesanan = n(SHOPEE_PESANAN),
            kemasan = kemasan.map { it.keKemasan() },
        )
    }

    fun hasil(): HasilProduksi = Kalkulator.hitung(Angka.parse(kgKupas), resep())

    fun tambahKemasan() { kemasan.add(KemasanForm("Kemasan baru", "", "", "")); simpan() }
    fun hapusKemasan(k: KemasanForm) { kemasan.remove(k); simpan() }

    fun isiDefault() {
        val d = Resep()
        isian.clear()
        isian.putAll(mapOf(
            BASIS to d.basisKg, MINYAK to d.minyakLiter, GAS to d.gasKg, TAMBAHAN_GRAM to d.tambahanGram,
            LISTRIK to d.listrikRp, UPAH to d.upahRp, HASIL to d.hasilGorengKg,
            H_BAWANG to d.hargaBawangKg, H_MINYAK to d.hargaMinyakLiter, H_GAS to d.hargaGasKg,
            H_TAMBAHAN to d.hargaTambahanKg, LABEL to d.labelPerPcs, MARGIN to d.marginPersen,
            BULAT to d.pembulatan, SHOPEE_PERSEN to d.shopeePotonganPersen, SHOPEE_PESANAN to d.shopeePerPesanan,
        ).mapValues { Angka.untukEdit(it.value) })
        isian[TAMBAHAN_NAMA] = d.tambahanNama
        kemasan.clear()
        d.kemasan.forEach {
            kemasan.add(KemasanForm(it.nama, Angka.untukEdit(it.isiGram), Angka.untukEdit(it.hargaKemasan), ""))
        }
        simpan()
    }

    /** Dipanggil setiap ada perubahan isian supaya langsung tersimpan. */
    fun simpan() {
        val data = HashMap<String, String>(isian)
        data["kemasan_jumlah"] = kemasan.size.toString()
        kemasan.forEachIndexed { i, k ->
            data["k${i}_nama"] = k.nama; data["k${i}_isi"] = k.isi
            data["k${i}_harga"] = k.harga; data["k${i}_offline"] = k.offline
        }
        penyimpanan.simpanResepTeks(data)
    }

    private fun muatDariTeks(t: Map<String, String>) {
        isiDefault() // pastikan semua kunci ada, lalu timpa dengan yang tersimpan
        val polaKemasan = Regex("^k\\d+_")
        t.filterKeys { !polaKemasan.containsMatchIn(it) && it != "kemasan_jumlah" }
            .forEach { (k, v) -> isian[k] = v }
        val n = t["kemasan_jumlah"]?.toIntOrNull()
        if (n != null) {
            kemasan.clear()
            for (i in 0 until n) {
                kemasan.add(KemasanForm(t["k${i}_nama"] ?: "", t["k${i}_isi"] ?: "",
                    t["k${i}_harga"] ?: "", t["k${i}_offline"] ?: ""))
            }
        }
        simpan()
    }

    fun simpanBatch(): String {
        val h = hasil()
        val hpp = h.hppPerKg ?: return "Isi jumlah bawang kupas dulu"
        riwayat.add(CatatanBatch(System.currentTimeMillis(), catatan.trim(), h.kgKupas, h.hasilGorengKg, h.totalBiaya, hpp))
        penyimpanan.simpanRiwayat(riwayat.toList())
        catatan = ""
        return "Batch tersimpan di Riwayat"
    }

    fun hapusBatch(b: CatatanBatch) {
        riwayat.removeAll { it.id == b.id }
        penyimpanan.simpanRiwayat(riwayat.toList())
    }

    companion object {
        const val BASIS = "basis"
        const val MINYAK = "minyak"
        const val GAS = "gas"
        const val TAMBAHAN_NAMA = "tambahan_nama"
        const val TAMBAHAN_GRAM = "tambahan_gram"
        const val LISTRIK = "listrik"
        const val UPAH = "upah"
        const val HASIL = "hasil"
        const val H_BAWANG = "h_bawang"
        const val H_MINYAK = "h_minyak"
        const val H_GAS = "h_gas"
        const val H_TAMBAHAN = "h_tambahan"
        const val LABEL = "label"
        const val MARGIN = "margin"
        const val BULAT = "bulat"
        const val SHOPEE_PERSEN = "shopee_persen"
        const val SHOPEE_PESANAN = "shopee_pesanan"
    }
}
