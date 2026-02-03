package com.example.myapplication.ml

import android.content.Context
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class TFLiteHelper(context: Context) {

    companion object {
        const val INPUT_SIZE = 96
        const val NUM_CHANNELS = 3
        const val NUM_CLASSES = 25
        private const val TAG = "TFLiteHelper"
    }

    private val interpreter: Interpreter

    init {
        val model = loadModelFile(context)
        val options = Interpreter.Options().apply {
            setNumThreads(4)
            setUseXNNPACK(true)
        }

        interpreter = Interpreter(model, options)
        Log.d(TAG, "TFLite interpreter initialized")
    }

    private fun loadModelFile(context: Context): MappedByteBuffer {
        val assetFileDescriptor = context.assets.openFd("model.tflite")
        val inputStream = FileInputStream(assetFileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = assetFileDescriptor.startOffset
        val declaredLength = assetFileDescriptor.declaredLength

        return fileChannel.map(
            FileChannel.MapMode.READ_ONLY,
            startOffset,
            declaredLength
        )
    }

    fun run(input: Array<Array<Array<FloatArray>>>): FloatArray {
        val output = Array(1) { FloatArray(NUM_CLASSES) }

        try {
            interpreter.run(input, output)
        } catch (e: Exception) {
            Log.e(TAG, "Error running inference: ${e.message}")
            return FloatArray(NUM_CLASSES) // Return empty array on error
        }

        return output[0]
    }

    fun close() {
        interpreter.close()
    }
}