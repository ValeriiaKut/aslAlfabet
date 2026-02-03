package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.myapplication.ml.TFLiteHelper
import com.example.myapplication.screens.CameraScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tfliteHelper = TFLiteHelper(this)
        setContent {
            CameraScreen(tfliteHelper)
        }
    }
}