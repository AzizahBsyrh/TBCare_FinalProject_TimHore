package id.ac.uii.finalproject_timhore.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import id.ac.uii.finalproject_timhore.TbCareApplication
import id.ac.uii.finalproject_timhore.data.TbCareRepository

/**
 * Dipakai di dalam initializer { } pada Factory setiap ViewModel.
 * Repository diambil dari lapisan aplikasi, bukan dibuat di ViewModel (materi P15, slide Factory).
 */
fun CreationExtras.repositoryTbCare(): TbCareRepository =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TbCareApplication).container.repository
