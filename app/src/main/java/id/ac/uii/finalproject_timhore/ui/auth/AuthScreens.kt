package id.ac.uii.finalproject_timhore.ui.auth

import androidx.compose.ui.res.stringResource
import id.ac.uii.finalproject_timhore.ui.tampil
import id.ac.uii.finalproject_timhore.ui.Teks
import id.ac.uii.finalproject_timhore.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.uii.finalproject_timhore.data.UserRole
import id.ac.uii.finalproject_timhore.ui.components.PreviewTbCare
import id.ac.uii.finalproject_timhore.ui.components.TbCareLogo
import id.ac.uii.finalproject_timhore.ui.theme.FinalProject_TimHoreTheme
import id.ac.uii.finalproject_timhore.ui.theme.Jarak
import id.ac.uii.finalproject_timhore.ui.theme.Ukuran

// ===================== Splash =====================

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    // Kapan pindah layar ditentukan SplashViewModel (memeriksa sesi tersimpan), bukan oleh layar ini.
    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TbCareLogo(size = Ukuran.logoBesar)
            Spacer(Modifier.height(Jarak.besar))
            Text("TBCare", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onPrimary)
            Spacer(Modifier.height(Jarak.kecil))
            Text(
                "Pendamping Harian Pasien TBC\nHingga Sembuh Total",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ===================== Masuk =====================

private fun UserRole.ikon(): ImageVector = when (this) {
    UserRole.PASIEN -> Icons.Rounded.Person
    UserRole.PMO -> Icons.Rounded.Groups
    UserRole.PETUGAS -> Icons.Rounded.MedicalServices
}

/** Layar Masuk. Stateless: semua nilai dari uiState, semua kejadian lewat lambda. */
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onPeranBerubah: (UserRole) -> Unit,
    onIdentitasBerubah: (String) -> Unit,
    onKataSandiBerubah: (String) -> Unit,
    onTampilkanSandiDiubah: () -> Unit,
    onMasuk: () -> Unit,
    onDaftar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            Modifier
                .widthIn(max = Ukuran.lebarIsiMaks)
                .verticalScroll(rememberScrollState())
                .padding(Jarak.besar)
        ) {
            TbCareLogo(size = Ukuran.avatarBesar)
            Spacer(Modifier.height(Jarak.sedang))
            Text("Selamat datang di TBCare", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Teman setia menuntaskan pengobatan TBC.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(Jarak.besar))
            Text("Masuk sebagai", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Jarak.kecil))
            // selectableGroup: TalkBack membaca ketiga pilihan sebagai satu kelompok radio.
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Jarak.kecil)) {
                UserRole.entries.forEach { peran ->
                    PilihanPeran(
                        peran = peran,
                        terpilih = uiState.peran == peran,
                        onPilih = { onPeranBerubah(peran) }
                    )
                }
            }

            Spacer(Modifier.height(Jarak.besar))
            OutlinedTextField(
                value = uiState.identitas,
                onValueChange = onIdentitasBerubah,
                label = { Text(stringResource(uiState.labelIdentitas)) },
                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                singleLine = true,
                isError = uiState.pesanKesalahan != null && uiState.identitas.isBlank(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (uiState.peran == UserRole.PETUGAS) KeyboardType.Email else KeyboardType.Phone
                ),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(Jarak.kecil))
            OutlinedTextField(
                value = uiState.kataSandi,
                onValueChange = onKataSandiBerubah,
                label = { Text("Kata sandi") },
                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = onTampilkanSandiDiubah) {
                        Icon(
                            if (uiState.tampilkanSandi) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (uiState.tampilkanSandi) "Sembunyikan kata sandi" else "Tampilkan kata sandi"
                        )
                    }
                },
                visualTransformation = if (uiState.tampilkanSandi) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                isError = uiState.pesanKesalahan != null && uiState.identitas.isNotBlank(),
                supportingText = { Text(petunjukAkunDemo(uiState.peran)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            )
            // Pesan kesalahan tidak "disembunyikan": ia hanya ada bila state-nya tidak null.
            if (uiState.pesanKesalahan != null) {
                Text(
                    uiState.pesanKesalahan.tampil(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = Jarak.rapat)
                )
            }
            Text(
                "Lupa kata sandi? Hubungi petugas puskesmas untuk mengatur ulang.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = Jarak.kecil)
            )

            Spacer(Modifier.height(Jarak.kecil))
            // Hierarki tombol: aksi utama memakai Button (filled).
            Button(
                onClick = onMasuk,
                enabled = !uiState.sedangMasuk,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Ukuran.targetSentuh),
                shape = MaterialTheme.shapes.medium
            ) {
                if (uiState.sedangMasuk) {
                    CircularProgressIndicator(Modifier.size(Jarak.besar), strokeWidth = 2.dp)
                    Spacer(Modifier.width(Jarak.kecil))
                    Text("Memeriksa akun...")
                } else {
                    Text("Masuk")
                }
            }

            Spacer(Modifier.height(Jarak.kecil))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("Belum punya akun?", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onDaftar) { Text("Daftar") }
            }
        }
    }
}

/** Akun demo yang sudah ada di server, ditampilkan agar dosen/penguji bisa langsung mencoba. */
private fun petunjukAkunDemo(peran: UserRole): String = when (peran) {
    UserRole.PASIEN -> "Akun demo: 081234567890, sandi 1234"
    UserRole.PMO -> "Akun demo: 081200001111, sandi 1234"
    UserRole.PETUGAS -> "Akun demo: rina@puskesmas.id, sandi 1234"
}

@Composable
private fun PilihanPeran(peran: UserRole, terpilih: Boolean, onPilih: () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (terpilih) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            contentColor = if (terpilih) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        ),
        border = BorderStroke(
            if (terpilih) 2.dp else 1.dp,
            if (terpilih) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = terpilih, onClick = onPilih, role = Role.RadioButton)
    ) {
        Row(Modifier.padding(Jarak.sedang), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(Ukuran.logo)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(peran.ikon(), contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
            Spacer(Modifier.width(Jarak.sedang))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Jarak.rapat)) {
                Text(peran.label, style = MaterialTheme.typography.titleSmall)
                Text(peran.description, style = MaterialTheme.typography.bodySmall)
            }
            // Makna "terpilih" tidak hanya lewat warna: ada RadioButton.
            RadioButton(selected = terpilih, onClick = null)
        }
    }
}

// ===================== Daftar =====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    uiState: RegisterUiState,
    onNamaBerubah: (String) -> Unit,
    onNomorHpBerubah: (String) -> Unit,
    onIdTbBerubah: (String) -> Unit,
    onKataSandiBerubah: (String) -> Unit,
    onSetujuDiubah: (Boolean) -> Unit,
    onDaftar: () -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Daftar Akun Pasien") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier
                    .widthIn(max = Ukuran.lebarIsiMaks)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Jarak.besar, vertical = Jarak.kecil),
                verticalArrangement = Arrangement.spacedBy(Jarak.sedang)
            ) {
                Text(
                    "Akun PMO dan petugas dibuat oleh puskesmas. Pasien dapat mendaftar dengan ID TB dari kartu pengobatan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                KolomIsian("Nama lengkap", uiState.nama, onNamaBerubah, Icons.Rounded.Person)
                KolomIsian("Nomor HP", uiState.nomorHp, onNomorHpBerubah, Icons.Rounded.Phone, KeyboardType.Phone)
                KolomIsian("ID TB (dari puskesmas)", uiState.idTb, onIdTbBerubah, Icons.Rounded.Badge)
                KolomIsian(
                    "Kata sandi (min. ${RegisterUiState.MIN_SANDI} karakter)", uiState.kataSandi, onKataSandiBerubah,
                    Icons.Rounded.Lock, KeyboardType.Password, sandi = true
                )
                // Seluruh baris bisa disentuh (target besar), bukan hanya kotak centangnya.
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = Ukuran.targetSentuh)
                        .toggleable(value = uiState.setuju, onValueChange = onSetujuDiubah, role = Role.Checkbox),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = uiState.setuju, onCheckedChange = null)
                    Spacer(Modifier.width(Jarak.kecil))
                    Text(
                        "Saya setuju data pengobatan dipantau oleh PMO dan petugas puskesmas.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (uiState.pesanKesalahan != null) {
                    Text(uiState.pesanKesalahan.tampil(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = onDaftar,
                    enabled = uiState.bisaDaftar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Ukuran.targetSentuh),
                    shape = MaterialTheme.shapes.medium
                ) { Text(if (uiState.sedangMengirim) "Mendaftarkan..." else "Daftar") }
            }
        }
    }
}

@Composable
private fun KolomIsian(
    label: String,
    nilai: String,
    onBerubah: (String) -> Unit,
    ikon: ImageVector,
    jenisKeyboard: KeyboardType = KeyboardType.Text,
    sandi: Boolean = false,
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onBerubah,
        label = { Text(label) },
        leadingIcon = { Icon(ikon, contentDescription = null) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = jenisKeyboard),
        visualTransformation = if (sandi) PasswordVisualTransformation() else VisualTransformation.None,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    )
}

// ===================== Preview (tanpa ViewModel) =====================

@PreviewTbCare
@Composable
private fun LoginPreview() {
    FinalProject_TimHoreTheme {
        LoginScreen(
            uiState = LoginUiState(peran = UserRole.PMO, identitas = "0812", pesanKesalahan = Teks(R.string.sandi_minimal, 4)),
            onPeranBerubah = {}, onIdentitasBerubah = {}, onKataSandiBerubah = {},
            onTampilkanSandiDiubah = {}, onMasuk = {}, onDaftar = {}
        )
    }
}

@PreviewTbCare
@Composable
private fun RegisterPreview() {
    FinalProject_TimHoreTheme {
        RegisterScreen(
            uiState = RegisterUiState(nama = "Agus Santoso", nomorHp = "0812345", setuju = true),
            onNamaBerubah = {}, onNomorHpBerubah = {}, onIdTbBerubah = {}, onKataSandiBerubah = {},
            onSetujuDiubah = {}, onDaftar = {}, onKembali = {}
        )
    }
}
