package id.suliarti.hpp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TemaSuliarti { AplikasiHpp() } }
    }
}

// ---------- Tema ----------
private val Coklat = Color(0xFF8A4B14)
private val Merah = Color(0xFFC62828)
private val Hijau = Color(0xFF2E7D32)

private val WarnaSuliarti = lightColorScheme(
    primary = Coklat,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF6DFC4),
    secondary = Color(0xFFC9A84C),
    secondaryContainer = Color(0xFFF3E8C8),
    background = Color(0xFFFFFBF6),
    surface = Color(0xFFFFFBF6),
)

@Composable
fun TemaSuliarti(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = WarnaSuliarti, content = content)
}

private fun fmtTanggal(ms: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(ms))

private fun toast(ctx: Context, pesan: String) = Toast.makeText(ctx, pesan, Toast.LENGTH_SHORT).show()

// ---------- Kerangka ----------
private data class Tab(val judul: String, val ikon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AplikasiHpp(vm: HppViewModel = viewModel()) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val daftarTab = listOf(
        Tab("Hitung", Icons.Default.Home),
        Tab("Riwayat", Icons.Default.DateRange),
        Tab("Pengaturan", Icons.Default.Settings),
    )
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("HPP Bawang Goreng Suliarti", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                ),
            )
        },
        bottomBar = {
            NavigationBar {
                daftarTab.forEachIndexed { i, t ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { Icon(t.ikon, contentDescription = t.judul) },
                        label = { Text(t.judul) },
                    )
                }
            }
        },
    ) { pad ->
        Box(Modifier.padding(pad)) {
            when (tab) {
                0 -> LayarHitung(vm)
                1 -> LayarRiwayat(vm) { tab = 0 }
                else -> LayarPengaturan(vm)
            }
        }
    }
}

// ---------- Komponen kecil ----------
@Composable
private fun Bagian(judul: String, isi: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(judul, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Coklat)
            isi()
        }
    }
}

@Composable
private fun KolomAngka(
    label: String, nilai: String, ubah: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(), akhiran: String? = null,
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = ubah,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        suffix = akhiran?.let { a -> @Composable { Text(a) } },
        modifier = modifier,
    )
}

@Composable
private fun KolomTeks(label: String, nilai: String, ubah: (String) -> Unit, modifier: Modifier = Modifier.fillMaxWidth()) {
    OutlinedTextField(value = nilai, onValueChange = ubah, label = { Text(label) }, singleLine = true, modifier = modifier)
}

@Composable
private fun BarisNilai(label: String, nilai: String, tebal: Boolean = false, warna: Color = Color.Unspecified) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, Modifier.weight(1f), fontWeight = if (tebal) FontWeight.Bold else FontWeight.Normal)
        Text(nilai, fontWeight = if (tebal) FontWeight.Bold else FontWeight.Normal, color = warna)
    }
}

private fun warnaLaba(d: Double) = if (d < 0) Merah else Hijau

// ---------- Layar Hitung ----------
@Composable
fun LayarHitung(vm: HppViewModel) {
    val ctx = LocalContext.current
    val hasil = Kalkulator.hitung(vm.input())

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (vm.idEdit != null) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Text("Sedang membuka batch ${fmtTanggal(vm.tanggalEdit)}", Modifier.padding(12.dp).fillMaxWidth())
            }
        }

        Bagian("1. Info batch") {
            KolomTeks("Catatan (supplier, kondisi bawang, dll)", vm.catatan, { vm.catatan = it })
        }

        Bagian("2. Bahan baku") {
            vm.bahan.forEach { b -> BarisBahan(b) { vm.bahan.remove(b) } }
            OutlinedButton(onClick = { vm.bahan.add(BahanForm()) }) {
                Icon(Icons.Default.Add, contentDescription = null); Spacer(Modifier.width(6.dp)); Text("Tambah bahan")
            }
            BarisNilai("Total bahan baku", Angka.rupiah(hasil.totalBahan), tebal = true)
        }

        Bagian("3. Rendemen (susut)") {
            KolomAngka("Berat bawang mentah", vm.beratMentah, { vm.beratMentah = it }, akhiran = "kg")
            KolomAngka("Berat bawang goreng matang", vm.beratMatang, { vm.beratMatang = it }, akhiran = "gram")
            Text("Desimal pakai koma, contoh 2,5", style = MaterialTheme.typography.bodySmall)
            BarisNilai("Rendemen", hasil.rendemenPersen?.let { Angka.desimal(it) + " %" } ?: "-", tebal = true)
        }

        Bagian("4. Gas, listrik & tenaga kerja (per batch)") {
            KolomAngka("Gas", vm.gas, { vm.gas = it }, akhiran = "Rp")
            KolomAngka("Listrik", vm.listrik, { vm.listrik = it }, akhiran = "Rp")
            KolomAngka("Tenaga kerja (kupas, iris, goreng)", vm.tenaga, { vm.tenaga = it }, akhiran = "Rp")
        }

        Bagian("5. Ukuran kemasan & harga jual") {
            vm.kemasan.forEach { k -> BarisKemasan(k) { vm.kemasan.remove(k) } }
            OutlinedButton(onClick = { vm.kemasan.add(KemasanForm()) }) {
                Icon(Icons.Default.Add, contentDescription = null); Spacer(Modifier.width(6.dp)); Text("Tambah ukuran")
            }
        }

        KartuHasil(hasil)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { toast(ctx, vm.simpanBatch(sebagaiBaru = false)) }, modifier = Modifier.weight(1f)) {
                Text(if (vm.idEdit != null) "Update batch" else "Simpan batch")
            }
            OutlinedButton(onClick = { bagikan(ctx, vm, hasil) }, modifier = Modifier.weight(1f)) { Text("Bagikan") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (vm.idEdit != null) {
                OutlinedButton(onClick = { toast(ctx, vm.simpanBatch(sebagaiBaru = true)) }, modifier = Modifier.weight(1f)) {
                    Text("Simpan sbg baru")
                }
            }
            OutlinedButton(onClick = { vm.formBaru(); toast(ctx, "Form baru siap") }, modifier = Modifier.weight(1f)) {
                Text("Form baru")
            }
        }
        Spacer(Modifier.padding(8.dp))
    }
}

@Composable
private fun BarisBahan(b: BahanForm, hapus: () -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                KolomTeks("Nama bahan", b.nama, { b.nama = it }, Modifier.weight(1f))
                IconButton(onClick = hapus) { Icon(Icons.Default.Delete, contentDescription = "Hapus bahan") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                KolomAngka("Jumlah", b.jumlah, { b.jumlah = it }, Modifier.weight(1f))
                KolomTeks("Satuan", b.satuan, { b.satuan = it }, Modifier.weight(1f))
            }
            KolomAngka("Harga per satuan", b.harga, { b.harga = it }, akhiran = "Rp")
            Text("Subtotal: ${Angka.rupiah(b.keBahan().total)}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun BarisKemasan(k: KemasanForm, hapus: () -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                KolomTeks("Nama", k.nama, { k.nama = it }, Modifier.weight(1f))
                KolomAngka("Isi", k.gram, { k.gram = it }, Modifier.weight(1f), akhiran = "g")
                IconButton(onClick = hapus) { Icon(Icons.Default.Delete, contentDescription = "Hapus ukuran") }
            }
            KolomAngka("Biaya kemasan + label + stiker per pack", k.biaya, { k.biaya = it }, akhiran = "Rp")
            KolomAngka("Harga jual di Shopee", k.shopee, { k.shopee = it }, akhiran = "Rp")
            KolomAngka("Harga pasar offline", k.offline, { k.offline = it }, akhiran = "Rp")
        }
    }
}

@Composable
private fun KartuHasil(h: HasilBatch) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(12.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("HASIL HPP", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Coklat)
            BarisNilai("Bahan baku", Angka.rupiah(h.totalBahan))
            BarisNilai("Gas & listrik", Angka.rupiah(h.biayaEnergi))
            BarisNilai("Tenaga kerja", Angka.rupiah(h.biayaTenaga))
            BarisNilai("Total biaya produksi", Angka.rupiah(h.biayaProduksi), tebal = true)
            BarisNilai("Rendemen", h.rendemenPersen?.let { Angka.desimal(it) + " %" } ?: "-")
            BarisNilai("HPP per gram", h.hppPerGram?.let { Angka.rupiah(it) } ?: "-", tebal = true)
            BarisNilai("HPP per kg (tanpa kemasan)", h.hppPerKg?.let { Angka.rupiah(it) } ?: "-", tebal = true)
            if (h.hppPerGram == null) {
                Text("Isi berat bawang goreng matang untuk melihat HPP per kemasan.", style = MaterialTheme.typography.bodySmall)
            }
            h.kemasan.forEach { k ->
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                Text("${k.nama} (${Angka.desimal(k.gram, "#,##0.#")} g) · cukup ±${k.jumlahPack} pack",
                    fontWeight = FontWeight.Bold)
                BarisNilai("HPP isi", Angka.rupiah(k.hppIsi))
                BarisNilai("Biaya kemasan", Angka.rupiah(k.biayaKemasan))
                BarisNilai("HPP per pack", Angka.rupiah(k.hppTotal), tebal = true)
                val s = k.shopee
                if (s != null) {
                    BarisNilai("Shopee: harga jual", Angka.rupiah(s.harga))
                    BarisNilai("Shopee: potongan", "- " + Angka.rupiah(s.potongan))
                    BarisNilai("Shopee: diterima", Angka.rupiah(s.bersih))
                    BarisNilai("Shopee: laba/pack", Angka.rupiah(s.laba) + " (" + Angka.desimal(s.marginPersen) + "%)",
                        tebal = true, warna = warnaLaba(s.laba))
                } else {
                    Text("Harga Shopee belum diisi", style = MaterialTheme.typography.bodySmall)
                }
                k.hargaMinShopee?.let { BarisNilai("Harga minimal Shopee (impas)", Angka.rupiah(it)) }
                val o = k.offline
                if (o != null) {
                    BarisNilai("Offline: harga pasar", Angka.rupiah(o.harga))
                    BarisNilai("Offline: laba/pack", Angka.rupiah(o.laba) + " (" + Angka.desimal(o.marginPersen) + "%)",
                        tebal = true, warna = warnaLaba(o.laba))
                }
            }
        }
    }
}

private fun ringkasan(vm: HppViewModel, h: HasilBatch): String = buildString {
    appendLine("*HPP Bawang Goreng Suliarti*")
    appendLine(fmtTanggal(if (vm.idEdit != null) vm.tanggalEdit else System.currentTimeMillis()))
    if (vm.catatan.isNotBlank()) appendLine("Catatan: ${vm.catatan.trim()}")
    appendLine()
    appendLine("Bahan baku: ${Angka.rupiah(h.totalBahan)}")
    appendLine("Gas & listrik: ${Angka.rupiah(h.biayaEnergi)}")
    appendLine("Tenaga kerja: ${Angka.rupiah(h.biayaTenaga)}")
    appendLine("Total produksi: ${Angka.rupiah(h.biayaProduksi)}")
    h.rendemenPersen?.let { appendLine("Rendemen: ${Angka.desimal(it)}%") }
    h.hppPerKg?.let { appendLine("HPP per kg: ${Angka.rupiah(it)}") }
    h.kemasan.forEach { k ->
        appendLine()
        appendLine("• ${k.nama}: HPP ${Angka.rupiah(k.hppTotal)}/pack")
        k.shopee?.let { appendLine("  Shopee ${Angka.rupiah(it.harga)} → laba ${Angka.rupiah(it.laba)}") }
        k.hargaMinShopee?.let { appendLine("  Harga min. Shopee ${Angka.rupiah(it)}") }
        k.offline?.let { appendLine("  Offline ${Angka.rupiah(it.harga)} → laba ${Angka.rupiah(it.laba)}") }
    }
}

private fun bagikan(ctx: Context, vm: HppViewModel, h: HasilBatch) {
    val kirim = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, ringkasan(vm, h))
    }
    ctx.startActivity(Intent.createChooser(kirim, "Bagikan HPP"))
}

// ---------- Layar Riwayat ----------
@Composable
fun LayarRiwayat(vm: HppViewModel, keHitung: () -> Unit) {
    var akanDihapus by remember { mutableStateOf<BatchTersimpan?>(null) }
    val urut = vm.riwayat.sortedByDescending { it.tanggal }

    if (urut.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text("Belum ada batch tersimpan.\nHitung di tab Hitung, lalu tekan Simpan batch.")
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(urut, key = { _, b -> b.id }) { idx, b ->
                val h = Kalkulator.hitung(b.input)
                val sebelumnya = urut.getOrNull(idx + 1)?.let { Kalkulator.hitung(it.input).hppPerGram }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(fmtTanggal(b.tanggal), fontWeight = FontWeight.Bold, color = Coklat)
                        if (b.catatan.isNotBlank()) Text(b.catatan, style = MaterialTheme.typography.bodySmall)
                        BarisNilai("Total produksi", Angka.rupiah(h.biayaProduksi))
                        BarisNilai("Rendemen", h.rendemenPersen?.let { Angka.desimal(it) + " %" } ?: "-")
                        BarisNilai("HPP per kg", h.hppPerKg?.let { Angka.rupiah(it) } ?: "-", tebal = true)
                        val kini = h.hppPerGram
                        if (kini != null && sebelumnya != null && sebelumnya > 0) {
                            val ubah = (kini - sebelumnya) / sebelumnya * 100.0
                            val teks = when {
                                ubah > 0.05 -> "▲ naik ${Angka.desimal(ubah)}% dari batch sebelumnya"
                                ubah < -0.05 -> "▼ turun ${Angka.desimal(-ubah)}% dari batch sebelumnya"
                                else -> "= sama dengan batch sebelumnya"
                            }
                            Text(teks, color = if (ubah > 0.05) Merah else Hijau, style = MaterialTheme.typography.bodySmall)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { vm.buka(b); keHitung() }) { Text("Buka") }
                            OutlinedButton(onClick = { akanDihapus = b }) { Text("Hapus") }
                        }
                    }
                }
            }
        }
    }

    akanDihapus?.let { b ->
        AlertDialog(
            onDismissRequest = { akanDihapus = null },
            title = { Text("Hapus batch?") },
            text = { Text("Batch ${fmtTanggal(b.tanggal)} akan dihapus permanen.") },
            confirmButton = { TextButton(onClick = { vm.hapus(b); akanDihapus = null }) { Text("Hapus", color = Merah) } },
            dismissButton = { TextButton(onClick = { akanDihapus = null }) { Text("Batal") } },
        )
    }
}

// ---------- Layar Pengaturan ----------
@Composable
fun LayarPengaturan(vm: HppViewModel) {
    val ctx = LocalContext.current
    var admin by remember { mutableStateOf(Angka.untukEdit(vm.tarif.adminPersen)) }
    var layanan by remember { mutableStateOf(Angka.untukEdit(vm.tarif.layananPersen)) }
    var perPesanan by remember { mutableStateOf(Angka.untukEdit(vm.tarif.biayaPerPesanan)) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Bagian("Potongan Shopee") {
            Text(
                "Tarif Shopee sering berubah dan beda per kategori/program (Gratis Ongkir XTRA, Promo XTRA, dll). " +
                    "Cek angka terbaru di Shopee Seller Centre → Keuangan / Rincian biaya pesanan, lalu isi di sini.",
                style = MaterialTheme.typography.bodySmall,
            )
            KolomAngka("Biaya administrasi", admin, { admin = it }, akhiran = "%")
            KolomAngka("Biaya layanan / program", layanan, { layanan = it }, akhiran = "%")
            KolomAngka("Biaya tetap per pesanan", perPesanan, { perPesanan = it }, akhiran = "Rp")
            Button(onClick = {
                vm.ubahTarif(TarifShopee(Angka.parse(admin), Angka.parse(layanan), Angka.parse(perPesanan)))
                toast(ctx, "Tarif Shopee disimpan")
            }) { Text("Simpan tarif") }
        }
        Bagian("Cara pakai singkat") {
            Text(
                "1. Tab Hitung: isi bahan, berat mentah & matang, gas/listrik/tenaga, ukuran kemasan & harga.\n" +
                    "2. Hasil HPP muncul otomatis di bawah.\n" +
                    "3. Tekan Simpan batch tiap selesai produksi.\n" +
                    "4. Tab Riwayat: lihat HPP naik/turun per batch, buka atau hapus.\n" +
                    "5. Form baru otomatis menyalin harga bahan & kemasan dari batch terakhir.\n\n" +
                    "Data tersimpan di HP ini saja (offline). Menghapus aplikasi = data ikut terhapus.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Text("Versi 1.0.0", style = MaterialTheme.typography.bodySmall)
    }
}
