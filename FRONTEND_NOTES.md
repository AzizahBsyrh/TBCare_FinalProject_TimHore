# TBCare: Catatan Pengembangan (versi 5)

Aplikasi Jetpack Compose TBCare mengikuti pola materi P3 s/d P15, modul Rekap TugasKu, dan modul konsep
PAB sesi 1–25 (bahanajar.project-abc.cloud/mobileappcourse).
Versi 5 (27 Des 2026) menyelesaikan sisa penyesuaian modul: pesan ViewModel berupa id `strings.xml`,
JSON dengan kotlinx.serialization, repository dipecah menjadi `SumberLokal` + `SumberJauh`, animasi, dan ikon
aplikasi TBCare (rincian di tabel "Penyesuaian dengan modul PAB").
Versi 4 (25 Des 2026) menyesuaikan kode dengan modul sesi 13–25: ViewModel memakai StateFlow, Room dibaca
lewat Flow, sinkron latar belakang dengan WorkManager, pengaturan pengingat di DataStore, dan izin
notifikasi diminta saat dibutuhkan (rincian di bagian "Penyesuaian dengan modul PAB").
Versi 3 (21 Des 2026) menambahkan penyimpanan Room + server Supabase (Retrofit), login sungguhan,
keadaan memuat/gagal + "Coba lagi" di semua layar, alarm pengingat minum obat, foto blister
lewat kamera, dan telepon ke aplikasi dialer.

## Backend & data (F-03)
- **Room** (`data/lokal/`): tabel pasien, dosis, laporan_gejala, pesan, notifikasi, sesi. Layar selalu
  membaca dari Room lewat `Flow`, jadi tetap berisi saat offline dan langsung berubah saat data berubah.
  Setiap tulisan disimpan dulu dengan `tersinkron = false`, lalu WorkManager mengirimnya begitu ada internet.
- **Supabase lewat Retrofit** (`data/remote/SupabaseApi.kt`): REST (PostgREST), JSON dibaca kotlinx.serialization. `sinkronkan()` mengirim yang
  tertunda lalu mengambil data terbaru, sehingga PMO & petugas di HP lain melihat data pasien yang sama.
- **Login sungguhan**: fungsi RPC `masuk` / `daftar_pasien` di server memeriksa kata sandi (bcrypt).
  Tabel akun tidak bisa dibaca langsung (RLS). Sesi tersimpan di Room, jadi tidak perlu masuk ulang.
- `TbCareRepositoryRoom` (aplikasi) dan `TbCareRepositoryMemori` (test & preview) sama-sama mengikuti
  `interface TbCareRepository`; ViewModel tidak tahu bedanya. `TbCareRepositoryRoom` hanya berisi aturan
  (offline-first, konflik); penyimpanan ada di `SumberLokal` (Room) dan server di `SumberJauh` (Retrofit).
- Kepatuhan, hari ke-, fase, dan risiko **dihitung** dari catatan dosis (`data/Kepatuhan.kt`), bukan disimpan.

### Akun demo (kata sandi semua: `1234`)
| Peran | Identitas |
| --- | --- |
| Pasien (Agus) | 081234567890 |
| PMO (Ibu Siti, mendampingi Agus) | 081200001111 |
| Petugas (Bidan Rina) | rina@puskesmas.id atau NIP 198705122010012001 |

Data demo di server relatif terhadap hari diisi. Sebelum demo/ambil tangkapan layar, jalankan di
Supabase SQL Editor: `select public.reset_data_demo();` (project `tbcare`).

## Fitur tambahan
- **F-01 Alarm pengingat**: `data/pengingat/` (AlarmManager + notifikasi, dipasang ulang setelah HP restart).
  Dinyalakan pasien lewat sakelar di Profil; saat itulah izin `POST_NOTIFICATIONS` diminta. Bila izin ditolak,
  alarm tetap mati dan Profil menjelaskan alasannya (plus tombol "Buka Pengaturan" bila ditolak permanen).
  Status pengingat disimpan di DataStore. Notifikasi hanya muncul bila hari itu belum konfirmasi minum.
- **F-02 Foto blister**: kamera bawaan (`TakePicturePreview`), foto disimpan di penyimpanan internal
  (`PenyimpanFotoBlister`) dan sekaligus mencatat dosis hari ini bila belum dikonfirmasi.
- **Keadaan memuat/gagal**: `ui/components/KeadaanMuat.kt` (`IsiDenganStatus`): indikator saat memuat,
  layar "Gagal memuat + Coba lagi" bila belum ada data, atau pita peringatan bila data lama masih ada.
- **Telepon**: `rememberPembukaTelepon` membuka dialer (tanpa izin CALL_PHONE).
- **Keluar**: menghapus sesi tersimpan dan mematikan alarm.

## Penyesuaian dengan modul PAB (versi 4 & 5)
| Sesi | Yang diubah | Di mana |
| --- | --- | --- |
| 12 MVVM | ViewModel tanpa Context: pesan di UiState berupa `Teks(R.string.x, argumen)`, kalimatnya dibaca di layar dengan `stringResource` (`Teks.tampil()`); kalimat ada di `res/values/strings.xml` | `ui/Teks.kt`, semua `*ViewModels.kt` & `*UiState.kt` |
| 13 StateFlow & UDF | `private val _uiState = MutableStateFlow(...)` + `val uiState = _uiState.asStateFlow()`, semua perubahan lewat `_uiState.update { it.copy(...) }` (lambda tanpa efek samping), dibaca di *App/AppNavHost dengan `collectAsStateWithLifecycle()` | semua `*ViewModels.kt`, `*App.kt`, `AppNavHost.kt` |
| 17 Coroutine | hanya `IOException`/`ServerMenolakException` yang ditangkap (pembatalan tetap jalan), hitungan kepatuhan semua pasien di `Dispatchers.Default` | `ViewModelHelper.kt`, `TbCareRepositoryRoom.kt` |
| 18 REST | kotlinx.serialization (`@Serializable`, `@SerialName`, `Json { ignoreUnknownKeys = true }`) menggantikan Gson; 5xx = `ServerBermasalahException` (turunan `IOException`, boleh diulang), 4xx = `ServerMenolakException` (tidak diulang) | `SupabaseApi.kt`, `SumberJauhRetrofit`, `SerialisasiTest` |
| 19 Repository | repository (aturan) menerima `SumberLokal` (Room) & `SumberJauh` (Retrofit) dari luar, tanpa import Room/Retrofit/android; aturan sinkron diuji dengan server palsu sehat/mati; error JSON tidak disamarkan; AppContainer satu-satunya yang mengenal kelas konkret | `data/lokal/SumberLokal.kt`, `data/remote/SumberJauh.kt`, `RepositoryGabunganTest` |
| 20 Room | bacaan DAO berupa `Flow` (tanpa suspend), tidak ada lagi "simpan lalu muat ulang"; `fallbackToDestructiveMigration` dihapus | `TbCareDatabase.kt`, `TbCareRepository.kt` |
| 21 DataStore & offline-first | pengaturan pengingat pindah dari SharedPreferences ke DataStore (data lama dipindah otomatis); kebijakan segar & konflik ditulis di bawah | `PengaturanPengingat.kt` |
| 22 Izin | izin notifikasi diminta saat sakelar pengingat dinyalakan, dicek ulang setiap kali, ada jalan ke Pengaturan bila ditolak permanen | `PasienApp.kt`, `ProfilViewModel`, `ProfilScreen` |
| 23 WorkManager | `SinkronWorker` (CoroutineWorker): kirim data tertunda (unik, butuh internet, `APPEND_OR_REPLACE`) + sinkron berkala 15 menit (`KEEP`, butuh internet & baterai cukup); `success`/`retry`/`failure` | `data/sinkron/` |
| 24 Pengujian | `StandardTestDispatcher` + `runTest(dispatcher)` + `advanceUntilIdle()`; test bahwa teks exception mentah tidak tampil | `MainDispatcherRule.kt`, `ViewModelTest.kt` |
| 25 Pemolesan | `key` stabil di semua daftar; `Modifier.animateItem()` (daftar pasien, chat, notifikasi, peringatan gejala); `Crossfade` memuat/gagal/isi & status minum; `AnimatedVisibility` pita gagal & bukti foto; `animateFloatAsState` batang progres; `animateColorAsState` tracker 7 hari; durasi di `object Gerak` (200/300 ms); ikon aplikasi TBCare (perisai + kapsul); build release diuji | `KeadaanMuat.kt`, `Components.kt`, `BerandaScreen.kt`, `res/mipmap-*` |

### Kebijakan data (sesi 21)
- **Sumber kebenaran**: Room. Layar hanya membaca Room; jaringan hanya mengisi Room.
- **Kapan data disegarkan**: setiap layar/tab dibuka (`muatUlang()`), tombol "Coba lagi", dan sinkron
  berkala WorkManager tiap ±15 menit selama pengguna masuk. Data lama tetap tampil bila jaringan mati.
- **Konflik**: baris yang belum terkirim (`tersinkron = false`) tidak pernah ditimpa; dikirim dulu, lalu
  versi server dipakai ("server menang"). Foto blister hanya di HP pasien, jadi lokasinya dipertahankan.

## Struktur (MVVM)
```
data/                     <- Model (tidak ada import Compose)
  Models.kt               data class + enum + extension (namaDepan)
  DataAwal.kt             data contoh (object singleton)
  TbCareRepository.kt     interface: APA yang bisa dilakukan
  TbCareRepositoryMemori.kt  implementasi palsu di memori (MutableStateFlow), untuk test & preview
  TbCareRepositoryRoom.kt    implementasi sungguhan: Room + Supabase
  lokal/ remote/          Room (entitas, DAO) dan Retrofit (DTO, API)
  lokal/SumberLokal.kt    sumber lokal (interface) + SumberLokalRoom
  remote/SumberJauh.kt    sumber jauh (interface) + SumberJauhRetrofit
  sinkron/                PenjadwalSinkron + SinkronWorker (WorkManager)
  pengingat/              alarm pengingat + PengaturanPengingat (DataStore)
  AppContainer.kt         dependensi dibuat satu kali untuk seluruh aplikasi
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
| P15 MVVM | `XUiState` (satu data class per layar, nilai turunan sebagai `get()`), `XViewModel(repository)` dengan StateFlow (versi 4; sebelumnya `mutableStateOf` + `private set`), `Factory` lewat `viewModelFactory { initializer { } }`, preview tanpa ViewModel, unit test ViewModel |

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
- `ViewModelTest.kt`: unit test ViewModel (login ke server, daftar, konfirmasi minum, foto blister,
  keadaan gagal + Coba lagi, gejala & notifikasi petugas, saringan pasien, chat, alarm & izin, keluar),
  termasuk test bahwa layar yang sudah terbuka ikut berubah lewat Flow tanpa dimuat ulang.
  `MainDispatcherRule` memasang `StandardTestDispatcher`; setiap test memakai `runTest` + `advanceUntilIdle()`.
- `KepatuhanTest.kt`: 6 test aturan kepatuhan, tanggal, dan jadwal alarm.
- `RepositoryGabunganTest.kt`: 4 test aturan offline-first dengan sumber lokal di memori dan server palsu
  (sehat, mati, 5xx/4xx), tanpa emulator.
- `SerialisasiTest.kt`: 4 test JSON (snake_case, kolom baru dilewati, kolom wajib hilang, null tetap dikirim).
- `SupabaseApiIntegrasiTest.kt`: 3 test ke server sungguhan, hanya bila `TBCARE_UJI_SERVER=1`.
Jalankan: `./gradlew test` (57 test lulus per 27 Des 2026, plus 3 uji server; APK debug & release berhasil dibuat).

## Dependensi
- Room 2.8.4 (+ KSP 2.3.4), Retrofit 2.11.0 + converter-kotlinx-serialization, kotlinx-serialization-json 1.9.0
  (plugin `org.jetbrains.kotlin.plugin.serialization`), OkHttp 4.12.0, kotlinx-coroutines-test 1.10.2
- WorkManager 2.12.0 (`work-runtime-ktx`), DataStore 1.3.0 (`datastore-preferences`),
  `lifecycle-runtime-compose` 2.11.1 (`collectAsStateWithLifecycle`)
- `navigation-compose 2.9.0`, `material-icons-extended 1.7.8`
- `lifecycle-viewmodel-compose` (versi sama dengan lifecycle, 2.11.1)
- `material3-window-size-class` (dari Compose BOM)

## Batasan yang diketahui
- Notifikasi dari HP lain (mis. pesan PMO) baru terlihat saat aplikasi dibuka/dimuat ulang; belum ada push (FCM).
- Foto blister hanya tersimpan di HP pasien (server hanya mencatat `ada_foto`).
- Kunci Supabase di aplikasi adalah kunci publik; tabel data boleh dibaca/ditulis aplikasi (tanpa hapus),
  cukup untuk prototipe kuliah, belum untuk data pasien sungguhan.
- Teks yang disusun ViewModel sudah di `strings.xml`; teks tetap di dalam layar (judul, label tombol) masih
  ditulis langsung di composable. Modul tidak mewajibkannya; baru perlu bila aplikasi diterjemahkan.
- Tab tiap peran disimpan di `rememberSaveable`, bukan di back stack (sesi 16). Aman karena tab berganti di
  dalam satu layar tanpa NavHost sendiri, jadi tumpukan tidak bisa membengkak.
- Pengingat memakai AlarmManager, bukan WorkManager: modul sesi 23 menyebut WorkManager tidak cocok untuk
  kerja yang harus tepat waktu.
