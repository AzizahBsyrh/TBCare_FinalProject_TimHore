# TBCare: Catatan Frontend (versi 2, sesuai materi kuliah)

Frontend Jetpack Compose TBCare disusun ulang supaya mengikuti pola dari materi P3 s/d P15
dan modul Rekap TugasKu. Backend belum ada: data contoh ada di `data/DataAwal.kt` dan dibaca
lewat `TbCareRepositoryMemori`.

## Struktur (MVVM)
```
data/                     <- Model (tidak ada import Compose)
  Models.kt               data class + enum + extension (namaDepan)
  DataAwal.kt             data contoh (object singleton)
  TbCareRepository.kt     interface: APA yang bisa dilakukan
  TbCareRepositoryMemori.kt  implementasi di memori (toList(), copy())
  AppContainer.kt         repository dibuat satu kali untuk seluruh aplikasi
TbCareApplication.kt      pemilik AppContainer (android:name di Manifest)
ui/
  theme/                  Theme (terang+gelap), Color, Type, Dimens (object Jarak, Ukuran), Nada (peran warna status)
  components/             komponen stateless bersama + AdaptiveLayout (TbCareScaffold, TataLetakDuaKolom) + multipreview
  auth/                   LoginUiState/RegisterUiState, ViewModel, layar
  pasien/                 Beranda, Riwayat, Gejala (UiState, ViewModel, Screen) + PasienApp (penyambung)
  pmo/                    Dashboard PMO + PmoApp
  petugas/                Daftar pasien (list/grid), Keluhan, Detail + PetugasApp (list-detail)
  bersama/                Chat, Notifikasi, Profil, Edukasi
  navigation/             Routes, AppNavHost
```
Arah ketergantungan satu jalur: **Screen -> (uiState + lambda) <- *App/AppNavHost -> ViewModel -> Repository**.
Hanya `PasienApp.kt`, `PmoApp.kt`, `PetugasApp.kt`, dan `AppNavHost.kt` yang mengenal ViewModel.

## Pemetaan materi -> kode
| Materi | Diterapkan di |
| --- | --- |
| P3 OOP | `interface TbCareRepository` + `class TbCareRepositoryMemori`, `private set`, visibility, null safety (`Patient?`, `?.let`, `orEmpty()`) |
| P4 Data class, object, collection | semua model `data class` + `copy()`, `enum class` (UserRole, RiskLevel, ...), `object DataAwal/Jarak`, `companion object` (Factory, konstanta), extension (`Patient.namaDepan`, `RiskLevel.nada()`), destructuring (`{ (laporan, pasien) -> }`) |
| P5 Lambda | event sebagai lambda di semua layar, `SaringanPasien` menyimpan aturan `(Patient) -> Boolean`, `filter/map/sortedWith/count/any`, referensi fungsi `viewModel::kirim` |
| P7 Compose dasar & Button | Column/Row/Box/Modifier, hierarki tombol: `Button` (aksi utama), `FilledTonalButton` (pendamping), `OutlinedButton` (Keluar), `TextButton` (tersier) |
| P9/P10 State management | state hoisting (semua layar stateless), state vs event, draf vs data tersimpan (catatan gejala, draf chat), validasi + pesan kesalahan yang hilang saat mengetik, `rememberSaveable` untuk tab terpilih & pasien terpilih |
| P10 List, Grid, Material | `LazyColumn` dengan `key` stabil, `LazyRow` berisi `FilterChip`/`AssistChip`, `LazyVerticalGrid(GridCells.Adaptive(240.dp))` untuk tampilan petak pasien, Card M3, warna dari `colorScheme`, huruf dari `typography`, mode gelap |
| P11 UI/UX & adaptive | kebutuhan pengguna -> keputusan (tabel di bawah), skala `Jarak` 4/8/16/24/32, aksesibilitas (contentDescription, target 48 dp, `toggleable`/`selectable`, makna tidak hanya warna, tanpa tinggi teks yang dipaku), `WindowSizeClass`: Compact = bottom bar, Medium/Expanded = NavigationRail + dua kolom + list-detail petugas |
| P15 MVVM | `XUiState` (satu data class per layar, nilai turunan sebagai `get()`), `XViewModel(repository)` dengan `var uiState by mutableStateOf(...)` + `private set`, `Factory` lewat `viewModelFactory { initializer { } }`, preview tanpa ViewModel, unit test ViewModel |

## Kebutuhan pengguna -> keputusan rancangan (P11)
| Pengguna | Kebutuhan | Keputusan rancangan | Wujud di kode |
| --- | --- | --- | --- |
| Pasien | Tidak lupa minum obat, dibuka sekilas tiap pagi | Status hari ini & tombol konfirmasi paling atas | `BerandaScreen`: satu-satunya `Button` filled, lebar penuh, min 48 dp |
| Pasien | Memahami efek samping yang wajar | Setiap gejala langsung disertai tips & tingkat keparahan | `KartuGejala` + `PilKeparahan` (teks + warna) |
| Pasien lanjut usia | Huruf besar | Tinggi teks tidak dipaku | diuji dengan preview `fontScale = 2f` |
| PMO | Tahu pasien sudah minum tanpa mendampingi | Kepatuhan & dosis terlewat di atas, peringatan ramah | `DashboardPmoScreen` |
| PMO | Memberi semangat cepat | Template pesan sekali ketuk | `LazyRow` `AssistChip` |
| Petugas | Cepat tahu pasien berisiko putus obat | Diurutkan dari risiko tertinggi, saringan & cari, petak di layar lebar | `DaftarPasienUiState.pasienTampil`, `LazyVerticalGrid` |

## Daftar periksa aksesibilitas (sudah diterapkan)
- Ikon yang bisa ditekan punya `contentDescription`; ikon hiasan `null`.
- Ikon aksi memakai `IconButton` (target 48 dp); tombol utama `heightIn(min = 48.dp)`.
- Baris centang/sakelar/pilihan peran memakai `toggleable`/`selectable` sehingga seluruh baris bisa disentuh dan dibaca TalkBack sebagai checkbox/switch/radio.
- Status tidak hanya lewat warna: pil selalu berisi teks, tracker & kalender punya keterangan semantik.
- Preview `@PreviewTbCare` = Terang + Gelap + Huruf 2x; `@PreviewTablet` untuk layar lebar.

## Pengujian
`app/src/test/.../ViewModelTest.kt` berisi 23 unit test (validasi login/daftar, konfirmasi minum,
laporan gejala, saringan & urutan pasien, tanda perlu dihubungi, chat, notifikasi).
Jalankan: `./gradlew test`.

## Dependensi
- `navigation-compose 2.9.0`, `material-icons-extended 1.7.8`
- `lifecycle-viewmodel-compose` (versi sama dengan lifecycle, 2.11.1)
- `material3-window-size-class` (dari Compose BOM)

## Asumsi (bisa diubah)
- Login masih mode demo: cukup isi kolom (sandi min. 4 karakter).
- Logo sementara memakai ikon; kamera (foto blister), telepon, dan alarm masih placeholder.
- ViewModel memakai `mutableStateOf` sesuai P15; nanti bisa diganti `StateFlow` (P13/berikutnya).
