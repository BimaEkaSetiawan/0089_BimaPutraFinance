package com.example.bimaputrafinance.ui.pembelian

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bimaputrafinance.data.remote.Pembelian
import com.example.bimaputrafinance.data.remote.Petani
import com.example.bimaputrafinance.data.remote.Produk
import com.example.bimaputrafinance.data.repository.PembelianRepository
import com.example.bimaputrafinance.data.repository.PetaniRepository
import com.example.bimaputrafinance.data.repository.ProdukRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class PembelianFormUiState(
    val id: String? = null,
    val tanggal: LocalDate = LocalDate.now(),
    val petaniId: String = "",
    val produkId: String = "",
    val jumlah: String = "",
    val harga: String = "",
    val statusBayar: String = "LUNAS",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap(),
    // Data master untuk dropdown
    val petaniList: List<Petani> = emptyList(),
    val produkList: List<Produk> = emptyList(),
    val isMasterDataLoading: Boolean = false
)

class PembelianFormViewModel(
    private val pembelianRepo: PembelianRepository,
    private val petaniRepo: PetaniRepository,
    private val produkRepo: ProdukRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PembelianFormUiState())
    val uiState: StateFlow<PembelianFormUiState> = _uiState.asStateFlow()

    init {
        loadMasterData()
    }

    private fun loadMasterData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isMasterDataLoading = true) }
            val resultPetani = petaniRepo.getPetani()
            val resultProduk = produkRepo.getProduk()

            if (resultPetani.isSuccess && resultProduk.isSuccess) {
                _uiState.update {
                    it.copy(
                        petaniList = resultPetani.getOrNull() ?: emptyList(),
                        produkList = resultProduk.getOrNull() ?: emptyList(),
                        isMasterDataLoading = false
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isMasterDataLoading = false,
                        errorMessage = "Gagal memuat data master (Petani/Produk)"
                    )
                }
            }
        }
    }

    fun loadPembelian(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = pembelianRepo.getPembelianById(id)
            result.onSuccess { data ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        id = data.id,
                        tanggal = LocalDate.parse(data.tanggal),
                        petaniId = data.petaniId,
                        produkId = data.produkId,
                        jumlah = data.jumlah.toString(),
                        harga = data.harga.toString(),
                        statusBayar = data.statusBayar
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun updateField(field: String, value: Any) {
        _uiState.update { state ->
            when (field) {
                "tanggal" -> state.copy(tanggal = value as LocalDate)
                "petaniId" -> state.copy(petaniId = value as String)
                "produkId" -> {
                    // Jika produk berubah, otomatis set harga beli default
                    val selectedProduk = state.produkList.find { it.id == value }
                    val defaultHarga = selectedProduk?.hargaBeli?.toString() ?: state.harga
                    state.copy(produkId = value as String, harga = defaultHarga)
                }
                "jumlah" -> state.copy(jumlah = value as String)
                "harga" -> state.copy(harga = value as String)
                "statusBayar" -> state.copy(statusBayar = value as String)
                else -> state
            }
        }
    }

    fun savePembelian() {
        val state = _uiState.value
        if (state.isLoading) return
        
        val errors = mutableMapOf<String, String>()

        if (state.petaniId.isBlank()) errors["petaniId"] = "Petani harus dipilih"
        if (state.produkId.isBlank()) errors["produkId"] = "Produk harus dipilih"
        
        val jumlahDouble = state.jumlah.toDoubleOrNull()
        if (state.jumlah.isBlank() || jumlahDouble == null || jumlahDouble <= 0) {
            errors["jumlah"] = "Jumlah harus lebih dari 0"
        }

        val hargaLong = state.harga.toLongOrNull()
        if (state.harga.isBlank() || hargaLong == null || hargaLong < 0) {
            errors["harga"] = "Harga tidak boleh negatif"
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        val pembelian = Pembelian(
            id = state.id ?: "",
            tanggal = state.tanggal.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            petaniId = state.petaniId,
            petaniNama = "", // Server akan mengisi ini
            produkId = state.produkId,
            produkNama = "", // Server akan mengisi ini
            jumlah = jumlahDouble!!,
            harga = hargaLong!!,
            total = 0L, // Server akan menghitung
            statusBayar = state.statusBayar,
            fotoNota = null // Akan ditangani di A09
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
            val result = if (state.id == null) {
                pembelianRepo.createPembelian(pembelian)
            } else {
                pembelianRepo.updatePembelian(state.id, pembelian)
            }

            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }
    
    fun resetState() {
        val currentPetaniList = _uiState.value.petaniList
        val currentProdukList = _uiState.value.produkList
        
        _uiState.update { 
            PembelianFormUiState(
                petaniList = currentPetaniList,
                produkList = currentProdukList
            ) 
        }
    }
}
