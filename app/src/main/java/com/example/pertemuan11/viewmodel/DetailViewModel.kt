package com.example.pertemuan11.viewmodel


import android.annotation.SuppressLint
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.pertemuan11.modeldata.DataSiswa
import com.example.pertemuan11.repositori.RepositoryDataSiswa
import com.example.pertemuan11.uicontroller.route.DestinasiDetail
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface StatusUIDetail {
    data class Success(val satuSiswa: DataSiswa) : StatusUIDetail
    object Error : StatusUIDetail
    object Loading : StatusUIDetail
}
/** Memuat detail siswa dan menghapus data terpilih. */
class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val  repositoryDataSiswa: RepositoryDataSiswa): ViewModel() {
    private val idSiswa: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArgs])
    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    fun clearPesanError() {
        pesanError = null
    }

    init {
        getSatuSiswa()
    }

    fun getSatuSiswa() {
        viewModelScope.launch {
            statusUIDetail= StatusUIDetail.Loading
            statusUIDetail = try {
                StatusUIDetail.Success(satuSiswa = repositoryDataSiswa.getSatuSiswa(idSiswa))
            }
            catch (e: IOException) {
                println("Gagal memuat detail siswa: ${e.message}")
                StatusUIDetail.Error
            }
            catch (e: HttpException) {
                println("Server error detail siswa: ${e.code()}")
                StatusUIDetail.Error
            }
            catch (e: Exception) {
                println("Gagal memuat detail siswa: ${e.message}")
                StatusUIDetail.Error
            }
        }
    }

    suspend fun hapusSiswa(): Boolean {
        return try {
            val resp = repositoryDataSiswa.hapusSatuSiswa(idSiswa)
            if (resp.isSuccessful) {
                println("Sukses Hapus Data")
                true
            } else {
                println("Gagal Hapus Data : ${resp.errorBody()?.string()}")
                pesanError = "Gagal menghapus data (kode ${resp.code()})"
                false
            }
        } catch (e: Exception) {
            println("Gagal konek ke server: ${e.message}")
            pesanError = "Gagal konek ke server: ${e.message}"
            false
        }
    }
}