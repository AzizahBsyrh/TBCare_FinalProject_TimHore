package id.ac.uii.finalproject_timhore.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"

    const val PASIEN_MAIN = "pasien_main"
    const val PMO_MAIN = "pmo_main"
    const val PETUGAS_MAIN = "petugas_main"

    const val NOTIFICATIONS = "notifications"
    const val EDUCATION = "education"
    const val PATIENT_DETAIL = "patient_detail/{patientId}"
    const val CHAT = "chat/{patientId}"

    const val ARG_PATIENT_ID = "patientId"

    fun patientDetail(patientId: String) = "patient_detail/$patientId"
    fun chat(patientId: String) = "chat/$patientId"
}
