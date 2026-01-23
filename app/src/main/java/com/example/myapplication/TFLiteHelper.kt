package com.example.myapplication

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import androidx.core.graphics.scale

class TFLiteHelper(context: Context) {

    private val interpreter: Interpreter

    init {
        val model = loadModelFile(context)
        interpreter = Interpreter(model)
    }

    private fun loadModelFile(context: Context): MappedByteBuffer {
        val fileDescriptor = context.assets.openFd("model.tflite")
        val inputStream = fileDescriptor.createInputStream()
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    fun run(bitmap: Bitmap): FloatArray {

        // 1) Resize to 96x96
        val resized = bitmap.scale(96, 96)

        // 2) Convert to TensorImage
        val tensorImage = TensorImage.fromBitmap(resized)

        // 3) Normalize to [-1, 1] (EfficientNet requirement)
        val floatArray = tensorImage.tensorBuffer.floatArray
        for (i in floatArray.indices) {
            floatArray[i] = (floatArray[i] / 127.5f) - 1f
        }

        val inputBuffer = TensorBuffer.createFixedSize(intArrayOf(1, 96, 96, 3), org.tensorflow.lite.DataType.FLOAT32)
        inputBuffer.loadArray(floatArray)

        val outputBuffer = TensorBuffer.createFixedSize(intArrayOf(1, 1), org.tensorflow.lite.DataType.FLOAT32)

        interpreter.run(inputBuffer.buffer, outputBuffer.buffer.rewind())

        return outputBuffer.floatArray
    }
}
