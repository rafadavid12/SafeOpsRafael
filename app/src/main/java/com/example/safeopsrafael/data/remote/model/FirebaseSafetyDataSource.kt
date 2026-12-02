package com.example.safeopsrafael.data.remote.model

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class FirebaseSafetyDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    /**
     * Convierte la URI de la imagen en un String Base64 comprimido
     * para evitar superar el límite de 1MB por documento en Firestore.
     */
    suspend fun uriToBase64(context: Context, uriString: String): String = withContext(Dispatchers.IO) {
        try {
            val inputStream = if (uriString.startsWith("content://") || uriString.startsWith("file://")) {
                context.contentResolver.openInputStream(Uri.parse(uriString))
            } else {
                java.io.File(uriString).inputStream()
            }

            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            if (originalBitmap == null) return@withContext uriString

            // Redimensionar para no exceder límites de Firestore
            val maxDimension = 500
            val ratio = Math.min(
                maxDimension.toFloat() / originalBitmap.width,
                maxDimension.toFloat() / originalBitmap.height
            )
            val targetWidth = (originalBitmap.width * ratio).toInt()
            val targetHeight = (originalBitmap.height * ratio).toInt()
            val resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, targetWidth, targetHeight, true)

            val outputStream = ByteArrayOutputStream()
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)
            val byteArray = outputStream.toByteArray()

            Base64.encodeToString(byteArray, Base64.NO_WRAP)
        } catch (_: Exception) {
            uriString
        }
    }

    suspend fun saveOrUpdateIncidence(dto: IncidenceRemoteDto) {
        val collection = firestore.collection("inspections")
        val docId = if (dto.id.isNotBlank() && dto.id != "0") dto.id else collection.document().id
        collection.document(docId).set(dto.copy(id = docId)).await()
    }
}