package id.suliarti.hpp

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

/** Kemasan: harga wadah per pcs + isi bawang goreng per pcs. */
data class KemasanResep(
    val nama: String,
    val isiGram: Double,
    val hargaKemasan: Double,
    val hargaPasarOffline: Double = 0.0,
)

/** Variabel resep, dihitung per [basisKg] kg bawang kupas. */
data class Resep(
    val basisKg: Double = 10.0,
    val minyakLiter: Double = 2.0,
    val gasKg: Double = 1.7,
    val tambahanNama: String = "Bahan tambahan",
    val tambahanGram: Double = 100.0,
    val listrikRp: Double = 3000.0,
    val upahRp: Double = 25000.0,
    val hasilGorengKg: Double = 3.0,
    val hargaBawangKg: Double = 35000.0,
    val hargaMinyakLiter: Double = 18000.0,
    val hargaGasKg: Double = 7000.0,
    val hargaTambahanKg: Double = 40000.0,
    val labelPerPcs: Double = 0.0,
    val marginPersen: Double = 30.0,
    val pembulatan: Double = 500.0,
    val shopeePotonganPersen: Double = 0.0,
    val shopeePerPesanan: Double = 0.0,
    val kemasan: List<KemasanResep> = listOf(
        KemasanResep("Toples", 250.0, 5000.0),
        KemasanResep("Botol", 150.0, 2500.0),
        KemasanResep("Pouch", 100.0, 400.0),
    ),
)

data class BarisBiaya(val nama: String, val jumlah: Double, val satuan: String, val biaya: Double)

data class HasilKemasan(
    val nama: String,
    val isiGram: Double,
    val hppIsi: Double,
    val biayaKemasan: Double,
    val hppPcs: Double,
    val hargaJualPas: Double,
    val hargaJual: Double,
    val labaPcs: Double,
    val jumlahPcs: Int,
    val totalLaba: Double,
    val hargaShopee: Double?,
    val hargaPasarOffline: Double,
)

data class HasilProduksi(
    val kgKupas: Double,
    val rincian: List<BarisBiaya>,
    val totalBiaya: Double,
    val hasilGorengKg: Double,
    val rendemenPersen: Double?,
    val hppPerKg: Double?,
    val kemasan: List<HasilKemasan>,
)

object Kalkulator {
    fun hitung(kgKupas: Double, r: Resep): HasilProduksi {
        val f = if (r.basisKg > 0) kgKupas / r.basisKg else 0.0
        val minyak = r.minyakLiter * f
        val gas = r.gasKg * f
        val tambahanG = r.tambahanGram * f
        val listrik = r.listrikRp * f
        val upah = r.upahRp * f
        val hasilKg = r.hasilGorengKg * f

        val rincian = listOf(
            BarisBiaya("Bawang kupas", kgKupas, "kg", kgKupas * r.hargaBawangKg),
            BarisBiaya("Minyak goreng", minyak, "liter", minyak * r.hargaMinyakLiter),
            BarisBiaya("Gas", gas, "kg", gas * r.hargaGasKg),
            BarisBiaya(r.tambahanNama.ifBlank { "Bahan tambahan" }, tambahanG, "gram", tambahanG / 1000.0 * r.hargaTambahanKg),
            BarisBiaya("Listrik", f, "x", listrik),
            BarisBiaya("Upah tenaga kerja", f, "x", upah),
        )
        val total = rincian.sumOf { it.biaya }
        val rendemen = if (r.basisKg > 0 && r.hasilGorengKg > 0) r.hasilGorengKg / r.basisKg * 100.0 else null
        val hppKg = if (hasilKg > 0) total / hasilKg else null

        val kemasan = if (hppKg == null) emptyList() else r.kemasan.filter { it.isiGram > 0 }.map { k ->
            val isi = hppKg * k.isiGram / 1000.0
            val wadah = k.hargaKemasan + r.labelPerPcs
            val hpp = isi + wadah
            val pas = hpp * (1 + r.marginPersen / 100.0)
            val jual = bulatkanKeAtas(pas, r.pembulatan)
            val pcs = floor(hasilKg * 1000.0 / k.isiGram + 1e-9).toInt()
            val persen = r.shopeePotonganPersen
            val shopee = if ((persen > 0 || r.shopeePerPesanan > 0) && persen < 100)
                bulatkanKeAtas((pas + r.shopeePerPesanan) / (1 - persen / 100.0), r.pembulatan) else null
            HasilKemasan(k.nama, k.isiGram, isi, wadah, hpp, pas, jual, jual - hpp, pcs, (jual - hpp) * pcs,
                shopee, k.hargaPasarOffline)
        }
        return HasilProduksi(kgKupas, rincian, total, hasilKg, rendemen, hppKg, kemasan)
    }

    fun bulatkanKeAtas(nilai: Double, kelipatan: Double): Double =
        if (kelipatan <= 0) nilai else ceil(nilai / kelipatan - 1e-9) * kelipatan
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
    fun desimal(d: Double, pola: String = "#,##0.##"): String = DecimalFormat(pola, simbol).format(d)

    fun untukEdit(d: Double): String = when {
        d == 0.0 -> "0"
        d == floor(d) && abs(d) < 1e15 -> d.toLong().toString()
        else -> DecimalFormat("0.####", simbol).format(d)
    }
}
