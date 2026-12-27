package id.ac.uii.finalproject_timhore

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * viewModelScope memakai Dispatchers.Main, yang tidak ada di unit test JVM (materi sesi 24).
 * Aturan ini menggantinya dengan StandardTestDispatcher sebelum setiap test, lalu mengembalikannya
 * sesudahnya agar test tidak saling bergantung urutan.
 *
 * StandardTestDispatcher TIDAK langsung menjalankan coroutine: test bisa memeriksa state sebelum
 * kerja selesai, lalu memanggil advanceUntilIdle() untuk menjalankan semuanya.
 * Pakai bersama runTest(mainDispatcherRule.dispatcher) { ... }.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = StandardTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}
