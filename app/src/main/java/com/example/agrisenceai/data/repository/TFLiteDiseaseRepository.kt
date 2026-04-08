package com.example.agrisenceai.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.agrisenceai.data.model.Disease
import com.example.agrisenceai.data.model.ScanResult
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import java.io.BufferedReader
import java.io.FileInputStream
import java.io.InputStreamReader
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import com.example.agrisenceai.data.network.BackendApiService
import com.example.agrisenceai.data.network.ScanRequest
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TFLiteDiseaseRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val backendApiService: BackendApiService,
    private val diseaseDao: com.example.agrisenceai.data.db.DiseaseDao,
    private val userDao: com.example.agrisenceai.data.db.UserDao
) : DiseaseRepository {

    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    override fun getHistory(): Flow<List<Disease>> = diseaseDao.getAllDiseases()

    override fun getDiseaseById(id: String): Flow<Disease?> {
        return diseaseDao.getDiseaseById(id)
    }

    override suspend fun addDisease(disease: Disease) {
        // Ensure each disease type (name) appears only once by removing existing ones before inserting
        diseaseDao.deleteByName(disease.name)
        diseaseDao.insertDisease(disease)
    }

    override suspend fun clearHistory() {
        diseaseDao.clearHistory()
    }
    private var interpreter: Interpreter? = null
    private var labels: List<String> = emptyList()
    private var diseaseMetadata: Map<String, DiseaseInfo> = emptyMap()
    
    // Model input dimensions (MobileNetV2 standard)
    private val inputSize = 224
    private val pixelSize = 3
    // Normalize to [-1, 1] for MobileNetV2
    private val imageMean = 127.5f
    private val imageStd = 127.5f
    
    init {
        try {
            loadModel()
            loadLabels()
            loadMetadata()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun loadModel() {
        val modelFile = loadModelFile("plant_disease_model.tflite")
        interpreter = Interpreter(modelFile)
    }
    
    private fun loadModelFile(modelName: String): MappedByteBuffer {
        val assetFileDescriptor = context.assets.openFd(modelName)
        val inputStream = FileInputStream(assetFileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = assetFileDescriptor.startOffset
        val declaredLength = assetFileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }
    
    private fun loadLabels() {
        val inputStream = context.assets.open("labels.txt")
        val reader = BufferedReader(InputStreamReader(inputStream))
        labels = reader.readLines()
        reader.close()
    }
    
    private fun loadMetadata() {
        val inputStream = context.assets.open("disease_metadata.json")
        val json = inputStream.bufferedReader().use { it.readText() }
        
        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        val type = Types.newParameterizedType(Map::class.java, String::class.java, DiseaseInfo::class.java)
        val adapter: JsonAdapter<Map<String, DiseaseInfo>> = moshi.adapter(type)
        diseaseMetadata = adapter.fromJson(json) ?: emptyMap()
    }

    override suspend fun scanDisease(imageUri: String): ScanResult = withContext(Dispatchers.IO) {
        try {
            if (interpreter == null) {
                return@withContext ScanResult.Error("Model not loaded. Please restart the app.")
            }
            
            val bitmap = loadBitmapFromUri(Uri.parse(imageUri))
            if (bitmap == null) {
                return@withContext ScanResult.Error("Failed to load image")
            }
            
            val permanentImageUri = saveImageToInternalStorage(bitmap) ?: imageUri
            val base64Image = getBase64Image(bitmap)
            
            // Preprocess image
            val resizedBitmap = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
            val inputBuffer = convertBitmapToByteBuffer(resizedBitmap)
            
            // Run inference
            val outputArray = Array(1) { FloatArray(labels.size) }
            interpreter?.run(inputBuffer, outputArray)
            
            // Get prediction
            val output = outputArray[0]
            val maxIndex = output.indices.maxByOrNull { output[it] } ?: 0
            val confidence = output[maxIndex]
            val predictedLabel = labels[maxIndex]
            
            // Confidence Threshold - Filter out non-plant images
            // Relaxed from 0.70 to 0.50 to avoid false negatives
            if (confidence < 0.50f) {
                return@withContext ScanResult.NotAPlant("Image is not a plant image (Confidence: ${(confidence * 100).toInt()}%)")
            }
            
            // Get metadata
            val info = diseaseMetadata[predictedLabel] ?: getDefaultInfo(predictedLabel)
            
            val disease = Disease(
                id = System.currentTimeMillis().toString(),
                name = info.name,
                confidence = confidence,
                description = "Detected ${info.name} in ${info.plant}",
                symptoms = info.symptoms,
                causes = info.causes,
                cure = info.cure,
                pesticides = info.pesticides,
                fertilizers = info.fertilizers,
                plantName = info.plant,
                severity = getSeverity(confidence),
                date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()),
                imageUrl = permanentImageUri
            )
            
            // Add to history
            addDisease(disease)
            
            // Sync with backend
            syncToBackend(disease, base64Image)
            
            return@withContext ScanResult.Success(disease)
            
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext ScanResult.Error("Analysis failed: ${e.message}")
        }
    }
    
    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(4 * inputSize * inputSize * pixelSize)
        byteBuffer.order(ByteOrder.nativeOrder())
        
        val intValues = IntArray(inputSize * inputSize)
        bitmap.getPixels(intValues, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        
        for (pixelValue in intValues) {
            // Normalize pixel values to [0, 1]
            byteBuffer.putFloat(((pixelValue shr 16 and 0xFF) - imageMean) / imageStd)
            byteBuffer.putFloat(((pixelValue shr 8 and 0xFF) - imageMean) / imageStd)
            byteBuffer.putFloat(((pixelValue and 0xFF) - imageMean) / imageStd)
        }
        
        return byteBuffer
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

    private fun saveImageToInternalStorage(bitmap: Bitmap): String? {
        return try {
            val file = java.io.File(context.filesDir, "scan_${System.currentTimeMillis()}.jpg")
            java.io.FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            Uri.fromFile(file).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun getBase64Image(bitmap: Bitmap): String {
        val byteArrayOutputStream = java.io.ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return "data:image/jpeg;base64," + android.util.Base64.encodeToString(byteArray, android.util.Base64.NO_WRAP)
    }
    
    private fun getSeverity(confidence: Float): String {
        return when {
            confidence >= 0.8f -> "High"
            confidence >= 0.5f -> "Medium"
            else -> "Low"
        }
    }

    private fun syncToBackend(disease: Disease, base64Image: String) {
        repositoryScope.launch {
            try {
                // Get the actual logged-in user ID from the database
                val user = userDao.getUserProfile().firstOrNull()
                val actualUserId = user?.userId ?: "1" // Fallback to 1 only if not found
                
                val request = ScanRequest(
                    userId = actualUserId,
                    plantName = disease.plantName,
                    diseaseName = disease.name,
                    confidence = disease.confidence,
                    description = disease.description,
                    cure = disease.cure.joinToString(", "),
                    imageUrl = base64Image
                )
                val response = backendApiService.saveScan(request)
                if (response.isSuccessful) {
                    Log.d("BackendSync", "Successfully saved to backend: code=${response.code()}")
                } else {
                    Log.e("BackendSync", "Failed to save: code=${response.code()}, error=${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("BackendSync", "Exception during backend sync: ${e.message}", e)
                e.printStackTrace()
            }
        }
    }
    
    private fun getDefaultInfo(label: String): DiseaseInfo {
        val parts = label.split("___")
        val plant = parts.getOrElse(0) { "Unknown" }.replace("_", " ")
        val disease = parts.getOrElse(1) { "Unknown" }.replace("_", " ")
        
        return DiseaseInfo(
            name = disease,
            plant = plant,
            symptoms = "Visible symptoms detected on plant leaves.",
            causes = "Environmental or pathogenic factors.",
            cure = listOf("Consult local agricultural expert"),
            pesticides = listOf("Consult expert for recommendations"),
            fertilizers = listOf("Balanced plant nutrition recommended")
        )
    }


    // Data class for JSON parsing
    data class DiseaseInfo(
        val name: String,
        val plant: String,
        val symptoms: String,
        val causes: String,
        val cure: List<String>,
        val pesticides: List<String>,
        val fertilizers: List<String>
    )
}
