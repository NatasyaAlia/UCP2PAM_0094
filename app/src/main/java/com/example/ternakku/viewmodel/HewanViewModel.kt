package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.model.Hewan
import com.example.ternakku.model.HewanRequest
import com.example.ternakku.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanUiState(
    val isLoading: Boolean = false,
    val allHewan: List<Hewan> = emptyList(),
    val filteredHewan: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,
    val searchQuery: String = "",
    val selectedStatusFilter: String = "semua", // "semua", "tersedia", "terjual"
    val error: String? = null,
    val actionSuccessMessage: String? = null
)

class HewanViewModel(private val repository: TernakRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    fun loadAllHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.getAllHewan().fold(
                onSuccess = { list ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            allHewan = list,
                            filteredHewan = applyFilters(list, state.searchQuery, state.selectedStatusFilter)
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Gagal memuat katalog ternak"
                        )
                    }
                }
            )
        }
    }

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, selectedHewan = null) }
            repository.getHewanById(id).fold(
                onSuccess = { hewan ->
                    _uiState.update { it.copy(isLoading = false, selectedHewan = hewan) }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Detail hewan tidak ditemukan"
                        )
                    }
                }
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredHewan = applyFilters(state.allHewan, query, state.selectedStatusFilter)
            )
        }
    }

    fun onStatusFilterChange(status: String) {
        _uiState.update { state ->
            state.copy(
                selectedStatusFilter = status,
                filteredHewan = applyFilters(state.allHewan, state.searchQuery, status)
            )
        }
    }

    private fun applyFilters(list: List<Hewan>, query: String, statusFilter: String): List<Hewan> {
        return list.filter { hewan ->
            val matchesQuery = query.isBlank() ||
                    hewan.nama.contains(query, ignoreCase = true) ||
                    hewan.jenis.contains(query, ignoreCase = true)
            val matchesStatus = statusFilter == "semua" ||
                    hewan.status.equals(statusFilter, ignoreCase = true)
            matchesQuery && matchesStatus
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validationError = validateInput(nama, jenis, tanggalLahir, hargaText)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim(),
            harga = hargaText.trim().toInt(),
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.createHewan(request).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            actionSuccessMessage = "Data hewan berhasil ditambahkan"
                        )
                    }
                    loadAllHewan()
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Gagal menambahkan data"
                        )
                    }
                }
            )
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validationError = validateInput(nama, jenis, tanggalLahir, hargaText)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim(),
            harga = hargaText.trim().toInt(),
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.updateHewan(id, request).fold(
                onSuccess = { updated ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedHewan = updated,
                            actionSuccessMessage = "Data hewan berhasil diperbarui"
                        )
                    }
                    loadAllHewan()
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Gagal memperbarui data"
                        )
                    }
                }
            )
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.deleteHewan(id).fold(
                onSuccess = { msg ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedHewan = null,
                            actionSuccessMessage = msg
                        )
                    }
                    loadAllHewan()
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Gagal menghapus data"
                        )
                    }
                }
            )
        }
    }

    private fun validateInput(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String
    ): String? {
        if (nama.isBlank()) return "Nama hewan wajib diisi"
        if (jenis.isBlank()) return "Jenis hewan wajib diisi"
        val dateRegex = Regex("""^\d{4}-\d{2}-\d{2}$""")
        if (!dateRegex.matches(tanggalLahir.trim())) {
            return "Format tanggal lahir harus YYYY-MM-DD (contoh: 2025-05-20)"
        }
        val harga = hargaText.trim().toIntOrNull()
        if (harga == null || harga <= 0) {
            return "Harga harus berupa angka lebih dari 0"
        }
        return null
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, actionSuccessMessage = null) }
    }
}