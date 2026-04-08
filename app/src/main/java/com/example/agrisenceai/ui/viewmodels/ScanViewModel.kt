package com.example.agrisenceai.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenceai.data.model.Disease
import com.example.agrisenceai.data.repository.DiseaseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val diseaseRepository: DiseaseRepository
) : ViewModel() {

    private val _scanResult = MutableStateFlow<com.example.agrisenceai.data.model.ScanResult?>(null)
    val scanResult = _scanResult.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()

    val history = diseaseRepository.getHistory()

    fun scanAndSave(imageUri: String) {
        viewModelScope.launch {
            _scanResult.value = null // Clear previous result
            _isScanning.value = true
            try {
                val result = diseaseRepository.scanDisease(imageUri)
                _scanResult.value = result
                
                // Only add to history if it's a successful plant disease detection
                if (result is com.example.agrisenceai.data.model.ScanResult.Success) {
                    diseaseRepository.addDisease(result.disease)
                }
            } catch (e: Exception) {
                _scanResult.value = com.example.agrisenceai.data.model.ScanResult.Error(
                    e.message ?: "Unknown error occurred"
                )
            } finally {
                _isScanning.value = false
            }
        }
    }
    
    fun clearResult() {
        _scanResult.value = null
    }

    fun loadHistoryResult(diseaseId: String) {
        viewModelScope.launch {
            diseaseRepository.getDiseaseById(diseaseId).collect { disease ->
                if (disease != null) {
                    _scanResult.value = com.example.agrisenceai.data.model.ScanResult.Success(disease)
                }
            }
        }
    }

    fun deleteHistory() {
        viewModelScope.launch {
            diseaseRepository.clearHistory()
        }
    }
}
