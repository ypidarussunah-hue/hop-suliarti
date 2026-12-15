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
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.AssistChip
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
import androidx.compose.ui.text.TextStyle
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

private fun angka(d: Double) = Angka.desimal(d)

// ---------- Kerangka ----------
private data class Tab(val judul: String, val ikon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AplikasiHpp(vm: HppViewModel = viewModel()) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val daftarTab = listOf(
        Tab("Hitung", Icons.Default.Home),
        Tab("Variabel", Icons.Default.Settings),
        Tab("Riwayat", Icons.Default.DateRange),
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
                1 -> LayarVariabel(vm)
                else -> LayarRiwayat(vm)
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
    gaya: TextStyle? = null,
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = ubah,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        suffix = akhiran?.let { a -> @Composable { Text(a) } },
        textStyle = gaya ?: MaterialTheme.typography.bodyLarge,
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

/** Kolom variabel yang langsung tersimpan saat diketik. */
@Composable
private fun Var(vm: HppViewModel, kunci: String, label: String, akhiran: String? = null) {
    KolomAngka(label, vm.nilai(kunci), { vm.ubah(kunci, it) }, akhiran = akhiran)
}

// ---------- Layar Hitung ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarHitung(vm: HppViewModel) {
    val ctx = LocalContext.current
    val r = vm.resep()
    val h = vm.hasil()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Berapa kg bawang kupas yang digoreng?", fontWeight = FontWeight.Bold, color = Coklat)
                KolomAngka("Bawang kupas", vm.kgKupas, { vm.ubahKg(it) }, akhiran = "kg",
                    gaya = MaterialTheme.typography.headlineMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("5", "10", "20", "50").forEach { k ->
                        AssistChip(onClick = { vm.ubahKg(k) }, label = { Text("$k kg") })
                    }
                }
            }
        }

        if (h.kgKupas <= 0) {
            Text("Ketik jumlah bawang kupas, hasil HPP langsung muncul.")
        } else {
            Bagian("Hasil gorengan") {
                Text("${angka(h.hasilGorengKg)} kg bawang goreng",
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                h.rendemenPersen?.let { Text("Rendemen ${angka(it)}% (dari variabel resep)", style = MaterialTheme.typography.bodySmall) }
            }

            Bagian("Kebutuhan & biaya produksi") {
                h.rincian.forEach { b ->
                    val qty = if (b.satuan == "x") "" else "${angka(b.jumlah)} ${b.satuan}"
                    Row(Modifier.fillMaxWidth()) {
                        Text(b.nama, Modifier.weight(1.2f))
                        Text(qty, Modifier.weight(0.9f))
                        Text(Angka.rupiah(b.biaya), Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }
                }
                HorizontalDivider()
                BarisNilai("Total biaya produksi", Angka.rupiah(h.totalBiaya), tebal = true)
                h.hppPerKg?.let {
                    BarisNilai("HPP per kg bawang goreng", Angka.rupiah(it), tebal = true, warna = Coklat)
                    BarisNilai("HPP per 100 gram", Angka.rupiah(it / 10.0))
                }
            }

            Bagian("Harga jual per kemasan (margin ${angka(r.marginPersen)}% dari HPP)") {
                if (h.kemasan.isEmpty()) Text("Belum ada kemasan. Tambahkan di tab Variabel.")
                h.kemasan.forEachIndexed { i, k ->
                    if (i > 0) HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    Text("${k.nama} · isi ${angka(k.isiGram)} g", fontWeight = FontWeight.Bold, color = Coklat)
                    BarisNilai("HPP isi", Angka.rupiah(k.hppIsi))
                    BarisNilai("Kemasan + label", Angka.rupiah(k.biayaKemasan))
                    BarisNilai("HPP per pcs", Angka.rupiah(k.hppPcs), tebal = true)
                    BarisNilai("HARGA JUAL", Angka.rupiah(k.hargaJual), tebal = true, warna = Hijau)
                    BarisNilai("Laba per pcs", Angka.rupiah(k.labaPcs) +
                        if (k.hppPcs > 0) " (${angka(k.labaPcs / k.hppPcs * 100)}%)" else "")
                    BarisNilai("Kalau semua dikemas ${k.nama}", "${k.jumlahPcs} pcs · laba ${Angka.rupiah(k.totalLaba)}")
                    k.hargaShopee?.let { BarisNilai("Harga jual di Shopee", Angka.rupiah(it), tebal = true) }
                    if (k.hargaPasarOffline > 0) {
                        val selisih = k.hargaPasarOffline - k.hargaJual
                        BarisNilai("Harga pasar offline", Angka.rupiah(k.hargaPasarOffline))
                        Text(
                            if (selisih >= 0) "Harga pasar lebih tinggi ${Angka.rupiah(selisih)} → masih bisa naik"
                            else "Harga pasar lebih rendah ${Angka.rupiah(-selisih)} → cek ulang biaya",
                            color = if (selisih >= 0) Hijau else Merah,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                if (r.pembulatan > 0) {
                    Text("Harga jual dibulatkan ke atas per ${Angka.rupiah(r.pembulatan)}, jadi margin ≥ ${angka(r.marginPersen)}%.",
                        style = MaterialTheme.typography.bodySmall)
                }
            }

            KolomTeks("Catatan batch (opsional)", vm.catatan, { vm.catatan = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { toast(ctx, vm.simpanBatch()) }, modifier = Modifier.weight(1f)) { Text("Simpan batch") }
                OutlinedButton(onClick = { bagikan(ctx, ringkasan(r, h)) }, modifier = Modifier.weight(1f)) { Text("Bagikan") }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

private fun ringkasan(r: Resep, h: HasilProduksi): String = buildString {
    appendLine("*HPP Bawang Goreng Suliarti*")
    appendLine(fmtTanggal(System.currentTimeMillis()))
    appendLine()
    appendLine("Bawang kupas: ${angka(h.kgKupas)} kg → hasil ${angka(h.hasilGorengKg)} kg")
    h.rincian.forEach {
        val qty = if (it.satuan == "x") "" else " (${angka(it.jumlah)} ${it.satuan})"
        appendLine("• ${it.nama}$qty: ${Angka.rupiah(it.biaya)}")
    }
    appendLine("Total biaya: ${Angka.rupiah(h.totalBiaya)}")
    h.hppPerKg?.let { appendLine("HPP/kg: ${Angka.rupiah(it)}") }
    appendLine()
    appendLine("Harga jual (margin ${angka(r.marginPersen)}% dari HPP):")
    h.kemasan.forEach {
        append("• ${it.nama} ${angka(it.isiGram)} g: HPP ${Angka.rupiah(it.hppPcs)} → jual ${Angka.rupiah(it.hargaJual)}")
        it.hargaShopee?.let { s -> append(" | Shopee ${Angka.rupiah(s)}") }
        appendLine()
    }
}

private fun bagikan(ctx: Context, teks: String) {
    val kirim = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, teks)
    }
    ctx.startActivity(Intent.createChooser(kirim, "Bagikan HPP"))
}

// ---------- Layar Variabel ----------
@Composable
fun LayarVariabel(vm: HppViewModel) {
    val ctx = LocalContext.current
    var konfirmasiReset by remember { mutableStateOf(false) }
    val basis = vm.nilai(HppViewModel.BASIS).ifBlank { "?" }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Semua isian tersimpan otomatis. Desimal pakai koma (1,7).", style = MaterialTheme.typography.bodySmall)

        Bagian("Resep produksi") {
            Var(vm, HppViewModel.BASIS, "Patokan bawang kupas", "kg")
            Text("Kebutuhan untuk setiap $basis kg bawang kupas:", style = MaterialTheme.typography.bodySmall)
            Var(vm, HppViewModel.MINYAK, "Minyak goreng", "liter")
            Var(vm, HppViewModel.GAS, "Gas", "kg")
            KolomTeks("Nama bahan tambahan", vm.nilai(HppViewModel.TAMBAHAN_NAMA), { vm.ubah(HppViewModel.TAMBAHAN_NAMA, it) })
            Var(vm, HppViewModel.TAMBAHAN_GRAM, "Jumlah bahan tambahan", "gram")
            Var(vm, HppViewModel.LISTRIK, "Listrik", "Rp")
            Var(vm, HppViewModel.UPAH, "Upah tenaga kerja", "Rp")
            Var(vm, HppViewModel.HASIL, "Hasil bawang goreng", "kg")
        }

        Bagian("Harga beli bahan") {
            Var(vm, HppViewModel.H_BAWANG, "Bawang kupas per kg", "Rp")
            Var(vm, HppViewModel.H_MINYAK, "Minyak goreng per liter", "Rp")
            Var(vm, HppViewModel.H_GAS, "Gas per kg (harga tabung ÷ isi kg)", "Rp")
            Var(vm, HppViewModel.H_TAMBAHAN, "${vm.nilai(HppViewModel.TAMBAHAN_NAMA).ifBlank { "Bahan tambahan" }} per kg", "Rp")
        }

        Bagian("Kemasan") {
            vm.kemasan.forEach { k ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KolomTeks("Nama kemasan", k.nama, { k.nama = it; vm.simpan() }, Modifier.weight(1f))
                            IconButton(onClick = { vm.hapusKemasan(k) }) { Icon(Icons.Default.Delete, contentDescription = "Hapus kemasan") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            KolomAngka("Isi", k.isi, { k.isi = it; vm.simpan() }, Modifier.weight(1f), akhiran = "g")
                            KolomAngka("Harga wadah", k.harga, { k.harga = it; vm.simpan() }, Modifier.weight(1.2f), akhiran = "Rp")
                        }
                        KolomAngka("Harga pasar offline (opsional, pembanding)", k.offline, { k.offline = it; vm.simpan() }, akhiran = "Rp")
                    }
                }
            }
            OutlinedButton(onClick = { vm.tambahKemasan() }) {
                Icon(Icons.Default.Add, contentDescription = null); Spacer(Modifier.width(6.dp)); Text("Tambah kemasan")
            }
            Var(vm, HppViewModel.LABEL, "Label/stiker per pcs (semua kemasan)", "Rp")
        }

        Bagian("Margin & harga jual") {
            Var(vm, HppViewModel.MARGIN, "Margin dari HPP", "%")
            Var(vm, HppViewModel.BULAT, "Bulatkan harga ke atas per (0 = tidak)", "Rp")
        }

        Bagian("Shopee (opsional)") {
            Text("Isi kalau mau harga Shopee yang tetap untung sesuai margin setelah dipotong Shopee. " +
                "Cek tarif terbaru di Seller Centre. Biarkan 0 kalau tidak dipakai.",
                style = MaterialTheme.typography.bodySmall)
            Var(vm, HppViewModel.SHOPEE_PERSEN, "Total potongan Shopee", "%")
            Var(vm, HppViewModel.SHOPEE_PESANAN, "Biaya tetap per pesanan", "Rp")
        }

        OutlinedButton(onClick = { konfirmasiReset = true }) { Text("Kembalikan ke angka awal") }
        Text("Versi 2.0.0", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(12.dp))
    }

    if (konfirmasiReset) {
        AlertDialog(
            onDismissRequest = { konfirmasiReset = false },
            title = { Text("Kembalikan ke angka awal?") },
            text = { Text("Semua variabel, harga, dan kemasan kembali ke angka awal. Riwayat tidak terhapus.") },
            confirmButton = {
                TextButton(onClick = { vm.isiDefault(); konfirmasiReset = false; toast(ctx, "Variabel dikembalikan") }) {
                    Text("Ya, kembalikan", color = Merah)
                }
            },
            dismissButton = { TextButton(onClick = { konfirmasiReset = false }) { Text("Batal") } },
        )
    }
}

// ---------- Layar Riwayat ----------
@Composable
fun LayarRiwayat(vm: HppViewModel) {
    var akanDihapus by remember { mutableStateOf<CatatanBatch?>(null) }
    val urut = vm.riwayat.sortedByDescending { it.id }

    if (urut.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text("Belum ada batch tersimpan.\nDi tab Hitung, tekan Simpan batch setiap selesai produksi.")
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(urut, key = { _, b -> b.id }) { idx, b ->
                val sebelumnya = urut.getOrNull(idx + 1)?.hppPerKg
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(fmtTanggal(b.id), Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Coklat)
                            IconButton(onClick = { akanDihapus = b }) { Icon(Icons.Default.Delete, contentDescription = "Hapus") }
                        }
                        if (b.catatan.isNotBlank()) Text(b.catatan, style = MaterialTheme.typography.bodySmall)
                        BarisNilai("Bawang kupas → hasil", "${angka(b.kgKupas)} kg → ${angka(b.hasilKg)} kg")
                        BarisNilai("Total biaya", Angka.rupiah(b.totalBiaya))
                        BarisNilai("HPP per kg", Angka.rupiah(b.hppPerKg), tebal = true)
                        if (sebelumnya != null && sebelumnya > 0) {
                            val ubah = (b.hppPerKg - sebelumnya) / sebelumnya * 100.0
                            Text(
                                when {
                                    ubah > 0.05 -> "▲ naik ${angka(ubah)}% dari batch sebelumnya"
                                    ubah < -0.05 -> "▼ turun ${angka(-ubah)}% dari batch sebelumnya"
                                    else -> "= sama dengan batch sebelumnya"
                                },
                                color = if (ubah > 0.05) Merah else Hijau,
                                style = MaterialTheme.typography.bodySmall,
                            )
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
            text = { Text("Batch ${fmtTanggal(b.id)} akan dihapus permanen.") },
            confirmButton = { TextButton(onClick = { vm.hapusBatch(b); akanDihapus = null }) { Text("Hapus", color = Merah) } },
            dismissButton = { TextButton(onClick = { akanDihapus = null }) { Text("Batal") } },
        )
    }
}
