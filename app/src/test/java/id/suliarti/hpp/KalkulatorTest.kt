package id.suliarti.hpp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KalkulatorTest {
    private val tarif = TarifShopee(adminPersen = 8.0, layananPersen = 4.0, biayaPerPesanan = 1250.0)

    private fun contoh(matang: Double = 2600.0) = InputBatch(
        bahan = listOf(
            Bahan("Bawang merah", 10.0, "kg", 35000.0),
            Bahan("Minyak goreng", 5.0, "liter", 18000.0),
            Bahan("Garam", 0.2, "kg", 10000.0),
        ),
        beratMentahKg = 10.0,
        beratMatangGram = matang,
        biayaGas = 25000.0,
        biayaListrik = 5000.0,
        biayaTenaga = 100000.0,
        kemasan = listOf(Kemasan("100 g", 100.0, 3000.0, 35000.0, 30000.0)),
        tarif = tarif,
    )

    @Test fun hitungBatchLengkap() {
        val h = Kalkulator.hitung(contoh())
        assertEquals(442000.0, h.totalBahan, 0.001)
        assertEquals(572000.0, h.biayaProduksi, 0.001)
        assertEquals(26.0, h.rendemenPersen!!, 0.0001)
        assertEquals(220.0, h.hppPerGram!!, 0.0001)
        assertEquals(220000.0, h.hppPerKg!!, 0.001)

        val k = h.kemasan.single()
        assertEquals(22000.0, k.hppIsi, 0.001)
        assertEquals(25000.0, k.hppTotal, 0.001)
        assertEquals(26, k.jumlahPack)
        assertEquals(5450.0, k.shopee!!.potongan, 0.001)
        assertEquals(29550.0, k.shopee!!.bersih, 0.001)
        assertEquals(4550.0, k.shopee!!.laba, 0.001)
        assertEquals(13.0, k.shopee!!.marginPersen, 0.0001)
        assertEquals(29829.545, k.hargaMinShopee!!, 0.01)
        assertEquals(5000.0, k.offline!!.laba, 0.001)
    }

    @Test fun hargaMinimumShopeeBenarBenarImpas() {
        val k = Kalkulator.hitung(contoh()).kemasan.single()
        val harga = k.hargaMinShopee!!
        val bersih = harga - (harga * tarif.totalPersen / 100.0 + tarif.biayaPerPesanan)
        assertEquals(k.hppTotal, bersih, 0.001)
    }

    @Test fun beratMatangKosongTidakCrash() {
        val h = Kalkulator.hitung(contoh(matang = 0.0))
        assertNull(h.hppPerGram)
        assertNull(h.rendemenPersen)
        assertTrue(h.kemasan.isEmpty())
    }

    @Test fun hargaJualKosongTidakDihitung() {
        val i = contoh().copy(kemasan = listOf(Kemasan("250 g", 250.0, 4000.0, 0.0, 0.0)))
        val k = Kalkulator.hitung(i).kemasan.single()
        assertNull(k.shopee)
        assertNull(k.offline)
        assertEquals(59000.0, k.hppTotal, 0.001)
    }

    @Test fun parseAngkaIndonesia() {
        assertEquals(35000.0, Angka.parse("35.000"), 0.0)
        assertEquals(1250000.0, Angka.parse("1.250.000"), 0.0)
        assertEquals(35000.0, Angka.parse("Rp 35.000"), 0.0)
        assertEquals(2.5, Angka.parse("2,5"), 0.0)
        assertEquals(2.5, Angka.parse("2.5"), 0.0)
        assertEquals(1234.5, Angka.parse("1.234,5"), 0.0)
        assertEquals(8.0, Angka.parse("8%"), 0.0)
        assertEquals(0.0, Angka.parse(""), 0.0)
        assertEquals(0.0, Angka.parse("abc"), 0.0)
    }

    @Test fun formatAngka() {
        assertEquals("Rp 1.250.000", Angka.rupiah(1250000.0))
        assertEquals("26,0", Angka.desimal(26.0))
        assertEquals("2,5", Angka.untukEdit(2.5))
        assertEquals("35000", Angka.untukEdit(35000.0))
        assertEquals("", Angka.untukEdit(0.0))
        assertEquals(2.5, Angka.parse(Angka.untukEdit(2.5)), 0.0)
    }
}
