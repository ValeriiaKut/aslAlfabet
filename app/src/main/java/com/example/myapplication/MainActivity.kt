package com.example.myapplication

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val helper = TFLiteHelper(this)


        val bitmap = BitmapFactory.decodeResource(resources, R.drawable.test_image)

        val result = helper.run(bitmap)

        val maxIndex = result.indices.maxByOrNull { result[it] } ?: 0
        val letter = ('A' + maxIndex)

        Log.d("TFLite", "Prediction: $letter")
        requireNotNull(bitmap) { "Bitmap is NULL" }


        setContent {
            Text(text = "Prediction: $letter")
        }
    }
}
