package com.example.bimaputrafinance.ui.penjualan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bimaputrafinance.data.remote.ApiException
import com.example.bimaputrafinance.data.remote.Pelanggan
import com.example.bimaputrafinance.data.remote.Penjualan
import com.example.bimaputrafinance.data.remote.Produk
import com.example.bimaputrafinance.data.repository.PelangganRepository
import com.example.bimaputrafinance.data.repository.PenjualanRepository
import com.example.bimaputrafinance.data.repository.ProdukRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class PenjualanFormUiState(
    val id: String? = null,
    val tanggal: LocalDate = LocalDate.now(),
    val pelangganId: String = "",
    val produkId: String = "",
    val jumlah: String = "",
    val harga: String = "",
    val statusBayar: String = "LUNAS",
    val fotoNota: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap(),
    // Data master
    val pelangganList: List<Pelanggan> = emptyList(),
    val produkList: List<Produk> = emptyList(),
    val isMasterDataLoading: Boolean = false
)

class PenjualanFormViewModel(
    private val penjualanRepo: PenjualanRepository,
    private val pelangganRepo: PelangganRepository,
    private val produkRepo: ProdukRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PenjualanFormUiState())
    val uiState: StateFlow<PenjualanFormUiState> = _uiState.asStateFlow()

    init {
        loadMasterData()
    }

    private fun loadMasterData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isMasterDataLoading = true) }
            val resultPelanggan = pelangganRepo.getPelanggan()
            val resultProduk = produkRepo.getProduk()

            if (resultPelanggan.isSuccess && resultProduk.isSuccess) {
                _uiState.update {
                    it.copy(
                        pelangganList = resultPelanggan.getOrNull() ?: emptyList(),
                        produkList = resultProduk.getOrNull() ?: emptyList(),
                        isMasterDataLoading = false
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isMasterDataLoading = false,
                        errorMessage = "Gagal memuat data master"
                    )
                }
            }
        }
    }

    fun loadPenjualan(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = penjualanRepo.getPenjualanById(id)
            result.onSuccess { data ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        id = data.id,
                        tanggal = LocalDate.parse(data.tanggal),
                        pelangganId = data.pelangganId,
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

    fun updateField(field: String, value: Any?) {
        _uiState.update { state ->
            when (field) {
                "tanggal" -> state.copy(tanggal = value as LocalDate)
                "pelangganId" -> state.copy(pelangganId = value as String)
                "produkId" -> {
                    // Jika produk berubah, set harga jual default
                    val selectedProduk = state.produkList.find { it.id == value }
                    val defaultHarga = selectedProduk?.hargaJual?.toString() ?: state.harga
                    state.copy(produkId = value as String, harga = defaultHarga)
                }
                "jumlah" -> state.copy(jumlah = value as String)
                "harga" -> state.copy(harga = value as String)
                "statusBayar" -> state.copy(statusBayar = value as String)
                "fotoNota" -> state.copy(fotoNota = value as String?)
                else -> state
            }
        }
    }

    fun savePenjualan() {
        val state = _uiState.value
        if (state.isLoading) return
        
        val errors = mutableMapOf<String, String>()

        if (state.pelangganId.isBlank()) errors["pelangganId"] = "Pelanggan harus dipilih"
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

        val penjualan = Penjualan(
            id = state.id ?: "",
            tanggal = state.tanggal.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            pelangganId = state.pelangganId,
            pelangganNama = "",
            produkId = state.produkId,
            produkNama = "",
            jumlah = jumlahDouble!!,
            harga = hargaLong!!,
            total = 0L,
            statusBayar = state.statusBayar,
            fotoNota = null
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
            val result = if (state.id == null) {
                penjualanRepo.createPenjualan(penjualan)
            } else {
                penjualanRepo.updatePenjualan(state.id, penjualan)
            }

            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { e ->
                var errorMsg = e.message
                val fieldErrors = if (e is ApiException) {
                    if (e.errorCode == "422" || e.errorCode == "STOK_KURANG") {
                        val tersedia = e.errorDetails?.get("tersedia")
                        if (tersedia != null) {
                            errorMsg = "Stok tidak cukup, tersedia $tersedia kg"
                        }
                    }
                    e.errorDetails ?: emptyMap()
                } else {
                    emptyMap()
                }
                _uiState.update { it.copy(isLoading = false, errorMessage = errorMsg, fieldErrors = fieldErrors) }
            }
        }
    }
    
    fun resetState() {
        val currentPelangganList = _uiState.value.pelangganList
        val currentProdukList = _uiState.value.produkList
        
        _uiState.update { 
            PenjualanFormUiState(
                pelangganList = currentPelangganList,
                produkList = currentProdukList
            ) 
        }
    }
}
