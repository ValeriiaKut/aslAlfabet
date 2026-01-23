package com.example.myapplication

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔥 1) Створюємо helper
        val helper = TFLiteHelper(this)

        // 🔥 2) Беремо тестове зображення з drawable
        val bitmap = BitmapFactory.decodeResource(resources, R.drawable.test_image)

        // 🔥 3) Запускаємо модель
        val result = helper.run(bitmap)

        // 🔥 4) Виводимо результат в Logcat
        Log.d("TFLite", "Result: ${result[0]}")

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Text(
                        text = "TFLite model loaded. Result: ${result[0]}",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
