package id.suliarti.hpp

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor

data class Bahan(val nama: String, val jumlah: Double, val satuan: String, val hargaSatuan: Double) {
    val total: Double get() = jumlah * hargaSatuan
}

data class Kemasan(
    val nama: String,
    val gram: Double,
    val biayaKemasan: Double,
    val hargaShopee: Double,
    val hargaOffline: Double,
)

data class TarifShopee(val adminPersen: Double, val layananPersen: Double, val biayaPerPesanan: Double) {
    val totalPersen: Double get() = adminPersen + layananPersen
}

data class InputBatch(
    val bahan: List<Bahan>,
    val beratMentahKg: Double,
    val beratMatangGram: Double,
    val biayaGas: Double,
    val biayaListrik: Double,
    val biayaTenaga: Double,
    val kemasan: List<Kemasan>,
    val tarif: TarifShopee,
)

data class HasilJual(
    val harga: Double,
    val potongan: Double,
    val bersih: Double,
    val laba: Double,
    val marginPersen: Double,
)

data class HasilKemasan(
    val nama: String,
    val gram: Double,
    val hppIsi: Double,
    val biayaKemasan: Double,
    val hppTotal: Double,
    val shopee: HasilJual?,
    val hargaMinShopee: Double?,
    val offline: HasilJual?,
    val jumlahPack: Int,
)

data class HasilBatch(
    val totalBahan: Double,
    val biayaEnergi: Double,
    val biayaTenaga: Double,
    val biayaProduksi: Double,
    val rendemenPersen: Double?,
    val hppPerGram: Double?,
    val hppPerKg: Double?,
    val kemasan: List<HasilKemasan>,
)

object Kalkulator {
    fun hitung(i: InputBatch): HasilBatch {
        val totalBahan = i.bahan.sumOf { it.total }
        val energi = i.biayaGas + i.biayaListrik
        val produksi = totalBahan + energi + i.biayaTenaga
        val rendemen = if (i.beratMentahKg > 0 && i.beratMatangGram > 0)
            i.beratMatangGram / (i.beratMentahKg * 1000.0) * 100.0 else null
        val hppGram = if (i.beratMatangGram > 0) produksi / i.beratMatangGram else null

        val kemasan = if (hppGram == null) emptyList() else i.kemasan.filter { it.gram > 0 }.map { k ->
            val isi = hppGram * k.gram
            val total = isi + k.biayaKemasan
            val shopee = if (k.hargaShopee > 0) {
                val pot = k.hargaShopee * i.tarif.totalPersen / 100.0 + i.tarif.biayaPerPesanan
                val bersih = k.hargaShopee - pot
                HasilJual(k.hargaShopee, pot, bersih, bersih - total, (bersih - total) / k.hargaShopee * 100.0)
            } else null
            val minShopee = if (i.tarif.totalPersen < 100.0)
                (total + i.tarif.biayaPerPesanan) / (1.0 - i.tarif.totalPersen / 100.0) else null
            val offline = if (k.hargaOffline > 0) HasilJual(
                k.hargaOffline, 0.0, k.hargaOffline, k.hargaOffline - total,
                (k.hargaOffline - total) / k.hargaOffline * 100.0,
            ) else null
            HasilKemasan(
                k.nama, k.gram, isi, k.biayaKemasan, total, shopee, minShopee, offline,
                floor(i.beratMatangGram / k.gram).toInt(),
            )
        }
        return HasilBatch(totalBahan, energi, i.biayaTenaga, produksi, rendemen, hppGram, hppGram?.times(1000.0), kemasan)
    }
}

/** Baca & tulis angka gaya Indonesia: titik = ribuan, koma = desimal. */
object Angka {
    private val polaRibuan = Regex("^-?\\d{1,3}(\\.\\d{3})+$")
    private val simbol = DecimalFormatSymbols(Locale.ROOT).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    fun parse(teks: String): Double {
        val s = teks.trim().replace(" ", "").replace("Rp", "", ignoreCase = true).replace("%", "")
        if (s.isEmpty()) return 0.0
        val norm = when {
            s.contains(',') -> s.replace(".", "").replace(',', '.')
            polaRibuan.matches(s) -> s.replace(".", "")
            else -> s
        }
        return norm.toDoubleOrNull() ?: 0.0
    }

    fun rupiah(d: Double): String = "Rp " + DecimalFormat("#,##0", simbol).format(d)
    fun desimal(d: Double, pola: String = "#,##0.0"): String = DecimalFormat(pola, simbol).format(d)

    /** Angka untuk ditampilkan kembali di kolom isian. */
    fun untukEdit(d: Double): String = when {
        d == 0.0 -> ""
        d == floor(d) && abs(d) < 1e15 -> d.toLong().toString()
        else -> DecimalFormat("0.####", simbol).format(d)
    }
}
