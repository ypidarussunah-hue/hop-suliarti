package id.suliarti.hpp

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel

class BahanForm(nama: String = "", jumlah: String = "", satuan: String = "", harga: String = "") {
    var nama by mutableStateOf(nama)
    var jumlah by mutableStateOf(jumlah)
    var satuan by mutableStateOf(satuan)
    var harga by mutableStateOf(harga)
    fun keBahan() = Bahan(nama.trim(), Angka.parse(jumlah), satuan.trim(), Angka.parse(harga))
}

class KemasanForm(
    nama: String = "", gram: String = "", biaya: String = "", shopee: String = "", offline: String = "",
) {
    var nama by mutableStateOf(nama)
    var gram by mutableStateOf(gram)
    var biaya by mutableStateOf(biaya)
    var shopee by mutableStateOf(shopee)
    var offline by mutableStateOf(offline)
    fun keKemasan() = Kemasan(
        nama.trim(), Angka.parse(gram), Angka.parse(biaya), Angka.parse(shopee), Angka.parse(offline),
    )
}

class HppViewModel(app: Application) : AndroidViewModel(app) {
    private val penyimpanan = Penyimpanan(app)

    val riwayat = mutableStateListOf<BatchTersimpan>().apply { addAll(penyimpanan.muatBatch()) }
    var tarif by mutableStateOf(penyimpanan.muatTarif())
        private set

    val bahan = mutableStateListOf<BahanForm>()
    val kemasan = mutableStateListOf<KemasanForm>()
    var catatan by mutableStateOf("")
    var beratMentah by mutableStateOf("")
    var beratMatang by mutableStateOf("")
    var gas by mutableStateOf("")
    var listrik by mutableStateOf("")
    var tenaga by mutableStateOf("")
    var idEdit by mutableStateOf<Long?>(null)
        private set
    var tanggalEdit by mutableStateOf(0L)
        private set

    init { formBaru() }

    /** Form baru. Harga bahan & kemasan disalin dari batch terakhir supaya tidak ketik ulang. */
    fun formBaru() {
        val terakhir = riwayat.maxByOrNull { it.tanggal }?.input
        bahan.clear()
        kemasan.clear()
        if (terakhir != null) {
            terakhir.bahan.forEach { bahan.add(BahanForm(it.nama, "", it.satuan, Angka.untukEdit(it.hargaSatuan))) }
            terakhir.kemasan.forEach {
                kemasan.add(KemasanForm(it.nama, Angka.untukEdit(it.gram), Angka.untukEdit(it.biayaKemasan),
                    Angka.untukEdit(it.hargaShopee), Angka.untukEdit(it.hargaOffline)))
            }
        }
        if (bahan.isEmpty()) {
            bahan.addAll(listOf(
                BahanForm("Bawang merah", "", "kg"),
                BahanForm("Minyak goreng", "", "liter"),
                BahanForm("Garam", "", "kg"),
            ))
        }
        if (kemasan.isEmpty()) {
            kemasan.addAll(listOf(KemasanForm("100 g", "100"), KemasanForm("250 g", "250"), KemasanForm("500 g", "500")))
        }
        catatan = ""; beratMentah = ""; beratMatang = ""; gas = ""; listrik = ""; tenaga = ""
        idEdit = null; tanggalEdit = 0L
    }

    fun input() = InputBatch(
        bahan = bahan.map { it.keBahan() }.filter { it.nama.isNotEmpty() || it.total != 0.0 },
        beratMentahKg = Angka.parse(beratMentah),
        beratMatangGram = Angka.parse(beratMatang),
        biayaGas = Angka.parse(gas),
        biayaListrik = Angka.parse(listrik),
        biayaTenaga = Angka.parse(tenaga),
        kemasan = kemasan.map { it.keKemasan() }.filter { it.gram > 0 },
        tarif = tarif,
    )

    /** Mengembalikan pesan untuk ditampilkan ke pengguna. */
    fun simpanBatch(sebagaiBaru: Boolean): String {
        val inp = input()
        if (inp.beratMatangGram <= 0) return "Isi dulu berat bawang goreng matang (gram)"
        val lama = idEdit
        val perbarui = !sebagaiBaru && lama != null
        val sekarang = System.currentTimeMillis()
        val id = if (perbarui) lama!! else sekarang
        val tgl = if (perbarui) tanggalEdit else sekarang
        val rec = BatchTersimpan(id, tgl, catatan.trim(), inp)
        val idx = riwayat.indexOfFirst { it.id == id }
        if (idx >= 0) riwayat[idx] = rec else riwayat.add(rec)
        penyimpanan.simpanBatch(riwayat.toList())
        idEdit = id; tanggalEdit = tgl
        return if (idx >= 0) "Batch diperbarui" else "Batch tersimpan"
    }

    fun buka(b: BatchTersimpan) {
        val i = b.input
        bahan.clear()
        i.bahan.forEach { bahan.add(BahanForm(it.nama, Angka.untukEdit(it.jumlah), it.satuan, Angka.untukEdit(it.hargaSatuan))) }
        kemasan.clear()
        i.kemasan.forEach {
            kemasan.add(KemasanForm(it.nama, Angka.untukEdit(it.gram), Angka.untukEdit(it.biayaKemasan),
                Angka.untukEdit(it.hargaShopee), Angka.untukEdit(it.hargaOffline)))
        }
        catatan = b.catatan
        beratMentah = Angka.untukEdit(i.beratMentahKg)
        beratMatang = Angka.untukEdit(i.beratMatangGram)
        gas = Angka.untukEdit(i.biayaGas)
        listrik = Angka.untukEdit(i.biayaListrik)
        tenaga = Angka.untukEdit(i.biayaTenaga)
        idEdit = b.id; tanggalEdit = b.tanggal
    }

    fun hapus(b: BatchTersimpan) {
        riwayat.removeAll { it.id == b.id }
        penyimpanan.simpanBatch(riwayat.toList())
        if (idEdit == b.id) { idEdit = null; tanggalEdit = 0L }
    }

    fun ubahTarif(t: TarifShopee) {
        tarif = t
        penyimpanan.simpanTarif(t)
    }
}
