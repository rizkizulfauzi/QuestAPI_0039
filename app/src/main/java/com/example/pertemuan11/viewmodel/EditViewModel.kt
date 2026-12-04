package com.example.pertemuan11.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pertemuan11.repositori.RepositoryDataSiswa
import com.example.pertemuan11.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch

/** Memvalidasi lalu menyimpan perubahan siswa. */
class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataSiswa: RepositoryDataSiswa
): ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    fun clearPesanError() {
        pesanError = null
    }

    private val idSiswa: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArgs])

    init {
        viewModelScope.launch {
            uiStateSiswa = try {
                repositoryDataSiswa.getSatuSiswa(idSiswa).toUiStateSiswa(true)
            } catch (e: Exception) {
                println("Gagal memuat data siswa: ${e.message}")
                pesanError = "Gagal memuat data siswa: ${e.message}"
                UIStateSiswa()
            }
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa = UIStateSiswa(
            detailSiswa = detailSiswa,
            isEntryValid = validasiInput(detailSiswa)
        )
    }

    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    suspend fun editSatuSiswa(): Boolean {
        if (!validasiInput(uiStateSiswa.detailSiswa)) {
            pesanError = "Lengkapi semua data terlebih dahulu"
            return false
        }
        return try {
            val call = repositoryDataSiswa.editSatuSiswa(
                idSiswa,
                uiStateSiswa.detailSiswa.toDataSiswa()
            )
            if (call.isSuccessful) {
                println("Update Sukses")
                true
            } else {
                println("Update Error : ${call.errorBody()?.string()}")
                pesanError = "Gagal meng-update data (kode ${call.code()})"
                false
            }
        } catch (e: Exception) {
            println("Gagal konek ke server: ${e.message}")
            pesanError = "Gagal konek ke server: ${e.message}"
            false
        }
    }
}
