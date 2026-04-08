package com.example.agrisenceai.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.agrisenceai.BuildConfig
import com.example.agrisenceai.data.model.Disease
import com.example.agrisenceai.data.model.ScanResult
import com.example.agrisenceai.ui.theme.AgriIcons
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiDiseaseRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : DiseaseRepository {

    private val _history = MutableStateFlow<List<Disease>>(emptyList())
    
    // Initialize Gemini Model
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash", 
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    override suspend fun scanDisease(imageUri: String): ScanResult = withContext(Dispatchers.IO) {
        try {
            val bitmap = loadBitmapFromUri(Uri.parse(imageUri))
            if (bitmap == null) {
                return@withContext ScanResult.Error("Failed to load image")
            }

            val prompt = """
                Analyze this image.
                
                Treat this image as a valid input. Do NOT check if it is a plant. Always set "is_plant" to true.
                
                Diagnose distinct diseases or pests. If it looks healthy, identify it as "Healthy".
                If the image is not clearly a plant (e.g. valid object, animal, etc), provide a metaphorical or humorous diagnosis related to its condition (e.g. if it's a car, check for rust).
                
                Return ONLY a JSON object with this structure:
                {
                    "is_plant": true,
                    "name": "Disease Name or 'Healthy'",
                    "confidence": float (0.0 to 1.0),
                    "description": "Brief description of the condition",
                    "symptoms": "Detailed bullet points of visible symptoms",
                    "causes": "Biological or environmental causes",
                    "cure": ["Step 1", "Step 2"],
                    "pesticides": ["Name of chemical 1", "Name of chemical 2"],
                    "fertilizers": ["Name of fertilizer 1", "Name of fertilizer 2"],
                    "plant_name": "Name of the crop (or object)",
                    "severity": "Low", "Medium", or "High"
                }
                
                Do not include markdown code blocks. Just the raw JSON string.
            """.trimIndent()

            val response = generativeModel.generateContent(
                content {
                    image(bitmap)
                    text(prompt)
                }
            )

            val responseText = response.text?.replace("```json", "")?.replace("```", "")?.trim() 
                ?: return@withContext ScanResult.Error("Empty response from AI")

            // Parse JSON
            val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
            val adapter: JsonAdapter<GeminiResponse> = moshi.adapter(GeminiResponse::class.java)
            val geminiData = adapter.fromJson(responseText)

            if (geminiData == null) {
                return@withContext ScanResult.Error("Failed to parse AI response")
            }

            if (!geminiData.is_plant) {
                return@withContext ScanResult.NotAPlant("This does not appear to be a plant. Please scan a clear image of a plant leaf.")
            }

            val disease = Disease(
                id = System.currentTimeMillis().toString(),
                name = geminiData.name,
                confidence = geminiData.confidence,
                description = geminiData.description,
                symptoms = geminiData.symptoms,
                causes = geminiData.causes,
                cure = geminiData.cure,
                pesticides = geminiData.pesticides,
                fertilizers = geminiData.fertilizers,
                plantName = geminiData.plant_name,
                severity = geminiData.severity,
                date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()),
                imageUrl = imageUri
            )
            
            // Add to history
            addDisease(disease)

            return@withContext ScanResult.Success(disease)

        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext ScanResult.Error("AI Check Failed: ${e.message}")
        }
    }

    private fun loadBitmapFromUri(uri: Uri): Bitmap? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun getHistory(): Flow<List<Disease>> = _history.asStateFlow()

    override fun getDiseaseById(id: String): Flow<Disease?> {
        val disease = _history.value.find { it.id == id }
        return MutableStateFlow(disease).asStateFlow()
    }

    override suspend fun addDisease(disease: Disease) {
        val currentList = _history.value.toMutableList()
        // Ensure each disease type (name) appears only once by removing existing ones
        currentList.removeAll { it.name == disease.name }
        currentList.add(0, disease)
        _history.emit(currentList)
    }

    override suspend fun clearHistory() {
        _history.emit(emptyList())
    }

    // Interval data class for parsing
    private data class GeminiResponse(
        val is_plant: Boolean,
        val name: String,
        val confidence: Float,
        val description: String,
        val symptoms: String,
        val causes: String,
        val cure: List<String>,
        val pesticides: List<String>,
        val fertilizers: List<String>,
        val plant_name: String,
        val severity: String
    )
}
