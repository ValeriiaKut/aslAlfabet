package com.example.myapplication

import android.content.Context
import android.graphics.Bitmap
import androidx.core.graphics.get
import androidx.core.graphics.scale
import org.tensorflow.lite.Interpreter
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class TFLiteHelper(context: Context) {

    private val interpreter: Interpreter

    init {
        interpreter = Interpreter(loadModelFile(context))
    }

    private fun loadModelFile(context: Context): MappedByteBuffer {
        val fd = context.assets.openFd("model.tflite")
        val input = fd.createInputStream()
        val channel = input.channel
        return channel.map(
            FileChannel.MapMode.READ_ONLY,
            fd.startOffset,
            fd.declaredLength
        )
    }

    fun run(bitmap: Bitmap): FloatArray {

        val resized = bitmap.scale(96, 96)

        // input [1, 96, 96, 3]
        val input = Array(1) {
            Array(96) {
                Array(96) {
                    FloatArray(3)
                }
            }
        }

        for (y in 0 until 96) {
            for (x in 0 until 96) {
                val pixel = resized[x, y]


                input[0][y][x][0] = (android.graphics.Color.red(pixel) / 127.5f) - 1f
                input[0][y][x][1] = (android.graphics.Color.green(pixel) / 127.5f) - 1f
                input[0][y][x][2] = (android.graphics.Color.blue(pixel) / 127.5f) - 1f
            }
        }

        val output = Array(1) { FloatArray(25) }

        interpreter.run(input, output)

        return output[0]
    }
}

