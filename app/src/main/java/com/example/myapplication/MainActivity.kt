package com.example.myapplication

import android.Manifest
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageProxy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.myapplication.camera.CameraPreview
import com.example.myapplication.ml.TFLiteHelper
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgproc.Imgproc
import java.nio.ByteBuffer
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {

    private val history = ArrayDeque<Int>()
    private val WINDOW = 15

    companion object {
        init {
            if (!OpenCVLoader.initDebug()) {
                Log.e("OpenCV", "Unable to load OpenCV")
            } else {
                Log.d("OpenCV", "OpenCV loaded")
            }
        }
    }

    private val labels = arrayOf(
        "A","B","C","D","E","F","G","H","I","J",
        "K","L","M","N","O","P","Q","R","S","T",
        "U","V","W","X","Y","Z"
    )

    private var prediction by mutableStateOf("Waiting...")
    private var lensFacing by mutableStateOf(CameraSelector.LENS_FACING_BACK)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val helper = TFLiteHelper(this)

        val requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            // handle permission
        }
        requestPermissionLauncher.launch(Manifest.permission.CAMERA)

        setContent {
            MyApplicationTheme {
                Box(modifier = Modifier.fillMaxSize()) {

                    CameraPreview(
                        lensFacing = lensFacing,
                        onSwitch = {
                            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK)
                                CameraSelector.LENS_FACING_FRONT
                            else
                                CameraSelector.LENS_FACING_BACK
                        }
                    ) { imageProxy ->
                        val mat = imageProxy.toMat()

                        val roiRect = detectHandROI(mat)

                        if (roiRect != null) {
                            val handMat = Mat(mat, roiRect)

                            val square = makeSquare(handMat)
                            val resized = Mat()
                            Imgproc.resize(square, resized, Size(96.0, 96.0))

                            val input = matToInput(resized)
                            val output = helper.run(input)

                            val best = output.indices.maxByOrNull { output[it] } ?: 0
                            val conf = output[best]

                            if (conf > 0.7f) {
                                val stable = smoothPrediction(best)
                                prediction = labels[stable]
                            }

                        } else {
                            prediction = "No hand"
                        }

                        imageProxy.close()
                    }

                    Text(
                        text = prediction,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }

    private fun smoothPrediction(newClass: Int): Int {
        history.addLast(newClass)
        if (history.size > WINDOW) history.removeFirst()
        return history.groupingBy { it }.eachCount().maxByOrNull { it.value }!!.key
    }

    private fun ImageProxy.toMat(): Mat {
        val yBuffer = planes[0].buffer
        val uBuffer = planes[1].buffer
        val vBuffer = planes[2].buffer

        val ySize = yBuffer.remaining()
        val uSize = uBuffer.remaining()
        val vSize = vBuffer.remaining()

        val nv21 = ByteArray(ySize + uSize + vSize)
        yBuffer.get(nv21, 0, ySize)
        vBuffer.get(nv21, ySize, vSize)
        uBuffer.get(nv21, ySize + vSize, uSize)

        val yuv = Mat(height + height / 2, width, CvType.CV_8UC1)
        yuv.put(0, 0, nv21)

        val rgb = Mat()
        Imgproc.cvtColor(yuv, rgb, Imgproc.COLOR_YUV2RGB_NV21, 3)
        return rgb
    }

    private fun detectHandROI(mat: Mat): Rect? {
        val blurred = Mat()
        Imgproc.GaussianBlur(mat, blurred, Size(5.0, 5.0), 0.0)

        val hsv = Mat()
        Imgproc.cvtColor(blurred, hsv, Imgproc.COLOR_RGB2HSV)

        val lower = Scalar(0.0, 30.0, 60.0)
        val upper = Scalar(20.0, 150.0, 255.0)

        val mask = Mat()
        Core.inRange(hsv, lower, upper, mask)

        Imgproc.erode(mask, mask, Mat(), Point(-1.0, -1.0), 2)
        Imgproc.dilate(mask, mask, Mat(), Point(-1.0, -1.0), 2)

        val contours = ArrayList<MatOfPoint>()
        Imgproc.findContours(mask, contours, Mat(), Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE)

        if (contours.isEmpty()) return null

        val maxContour = contours.maxByOrNull { Imgproc.contourArea(it) } ?: return null
        val rect = Imgproc.boundingRect(maxContour)

        return rect
    }

    private fun makeSquare(mat: Mat): Mat {
        val size = maxOf(mat.rows(), mat.cols())
        val square = Mat(Size(size.toDouble(), size.toDouble()), mat.type(), Scalar(0.0, 0.0, 0.0))
        val x = (size - mat.cols()) / 2
        val y = (size - mat.rows()) / 2
        mat.copyTo(square.submat(y, y + mat.rows(), x, x + mat.cols()))
        return square
    }

    private fun matToInput(mat: Mat): Array<Array<Array<FloatArray>>> {
        val bmp = Bitmap.createBitmap(mat.cols(), mat.rows(), Bitmap.Config.ARGB_8888)
        Utils.matToBitmap(mat, bmp)

        val input = Array(1) { Array(96) { Array(96) { FloatArray(3) } } }
        for (y in 0 until 96) {
            for (x in 0 until 96) {
                val pixel = bmp.getPixel(x, y)
                input[0][y][x][0] = ((pixel shr 16) and 0xFF) / 127.5f - 1f
                input[0][y][x][1] = ((pixel shr 8) and 0xFF) / 127.5f - 1f
                input[0][y][x][2] = (pixel and 0xFF) / 127.5f - 1f
            }
        }
        return input
    }
}