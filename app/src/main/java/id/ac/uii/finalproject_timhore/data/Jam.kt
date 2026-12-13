package id.ac.uii.finalproject_timhore.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Jam sekarang dalam format "HH.mm". Dipisah agar ViewModel bisa diuji dengan jam palsu. */
fun jamSekarang(): String = SimpleDateFormat("HH.mm", Locale.forLanguageTag("id")).format(Date())
