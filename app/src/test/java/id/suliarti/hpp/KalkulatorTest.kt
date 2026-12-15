package id.suliarti.hpp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KalkulatorTest {
    private val r = Resep() // nilai default = resep Suliarti per 10 kg

    @Test fun sepuluhKgSesuaiResep() {
        val h = Kalkulator.hitung(10.0, r)
        // 350.000 + 36.000 + 11.900 + 4.000 + 3.000 + 25.000
        assertEquals(429900.0, h.totalBiaya, 0.001)
        assertEquals(3.0, h.hasilGorengKg, 1e-9)
        assertEquals(30.0, h.rendemenPersen!!, 1e-9)
        assertEquals(143300.0, h.hppPerKg!!, 0.001)
        assertEquals(2.0, h.rincian[1].jumlah, 1e-9)   // minyak liter
        assertEquals(1.7, h.rincian[2].jumlah, 1e-9)   // gas kg
        assertEquals(100.0, h.rincian[3].jumlah, 1e-9) // tambahan gram
    }

    @Test fun skalaOtomatisLimaKg() {
        val h = Kalkulator.hitung(5.0, r)
        assertEquals(1.0, h.rincian[1].jumlah, 1e-9)
        assertEquals(0.85, h.rincian[2].jumlah, 1e-9)
        assertEquals(1.5, h.hasilGorengKg, 1e-9)
        assertEquals(214950.0, h.totalBiaya, 0.001)
        assertEquals(143300.0, h.hppPerKg!!, 0.001) // HPP/kg tetap
    }

    @Test fun kemasanMarkup30PersenDariHpp() {
        val h = Kalkulator.hitung(10.0, r)
        val pouch = h.kemasan.first { it.nama == "Pouch" }
        assertEquals(14330.0, pouch.hppIsi, 0.001)
        assertEquals(14730.0, pouch.hppPcs, 0.001)
        assertEquals(19149.0, pouch.hargaJualPas, 0.001)
        assertEquals(19500.0, pouch.hargaJual, 0.001)
        assertEquals(30, pouch.jumlahPcs)
        assertTrue(pouch.labaPcs >= pouch.hppPcs * 0.30)

        val toples = h.kemasan.first { it.nama == "Toples" }
        assertEquals(40825.0, toples.hppPcs, 0.001)
        assertEquals(53500.0, toples.hargaJual, 0.001)
        assertEquals(12, toples.jumlahPcs)
    }

    @Test fun hargaShopeeTetapUntung30Persen() {
        val rs = r.copy(shopeePotonganPersen = 10.0, shopeePerPesanan = 1250.0, pembulatan = 0.0)
        val pouch = Kalkulator.hitung(10.0, rs).kemasan.first { it.nama == "Pouch" }
        val h = pouch.hargaShopee!!
        val diterima = h * 0.9 - 1250.0
        assertEquals(pouch.hppPcs * 1.3, diterima, 0.001)
        assertNull(Kalkulator.hitung(10.0, r).kemasan.first().hargaShopee)
    }

    @Test fun nolKgTidakCrash() {
        val h = Kalkulator.hitung(0.0, r)
        assertEquals(0.0, h.totalBiaya, 0.0)
        assertNull(h.hppPerKg)
        assertTrue(h.kemasan.isEmpty())
    }

    @Test fun parseAngkaIndonesia() {
        assertEquals(35000.0, Angka.parse("35.000"), 0.0)
        assertEquals(1250000.0, Angka.parse("1.250.000"), 0.0)
        assertEquals(1.7, Angka.parse("1,7"), 0.0)
        assertEquals(1.7, Angka.parse("1.7"), 0.0)
        assertEquals(0.0, Angka.parse("abc"), 0.0)
        assertEquals("1,7", Angka.untukEdit(1.7))
        assertEquals("Rp 429.900", Angka.rupiah(429900.0))
        assertEquals(19500.0, Kalkulator.bulatkanKeAtas(19149.0, 500.0), 0.0)
        assertEquals(19500.0, Kalkulator.bulatkanKeAtas(19500.0, 500.0), 0.0)
    }
}
