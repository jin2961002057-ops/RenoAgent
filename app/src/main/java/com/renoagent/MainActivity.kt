
package com.renoagent

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions

class MainActivity : AppCompatActivity() {

    private lateinit var status: TextView
    private lateinit var content: TextView
    private lateinit var image: ImageView

    private val recognizer by lazy {
        TextRecognition.getClient(
            ChineseTextRecognizerOptions.Builder().build()
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildPage()
        handleShare(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShare(intent)
    }

    private fun buildPage() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
        }

        root.addView(TextView(this).apply {
            text = "RenoAgent"
            textSize = 28f
        })

        status = TextView(this).apply {
            text = "等待接收小布分享内容"
            textSize = 16f
            setPadding(0, 24, 0, 16)
        }
        root.addView(status)

        content = TextView(this).apply {
            text = "收到的文字或 OCR 识别结果会显示在这里"
            textSize = 17f
            setPadding(0, 12, 0, 12)
        }
        root.addView(content)

        image = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        root.addView(image)

        val clear = Button(this).apply {
            text = "清除接收内容"
            setOnClickListener {
                content.text = "收到的文字或 OCR 识别结果会显示在这里"
                image.setImageDrawable(null)
                status.text = "等待接收小布分享内容"
            }
        }
        root.addView(clear)

        setContentView(ScrollView(this).apply {
            addView(root)
        })
    }

    private fun handleShare(intent: Intent?) {
        if (intent == null) return

        when (intent.action) {
            Intent.ACTION_SEND -> {
                val text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
                val uri = getSharedUri(intent)

                if (!text.isNullOrBlank()) {
                    content.text = text
                    status.text = "已接收分享文字"
                } else if (uri != null) {
                    showImage(uri)
                } else {
                    status.text = "分享内容为空或暂不支持"
                }
            }
        }
    }

    private fun getSharedUri(intent: Intent): Uri? {
        return try {
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_STREAM)
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun showImage(uri: Uri) {
        try {
            image.setImageURI(uri)
            status.text = "图片接收成功，正在识别文字……"
            content.text = "正在进行中文 OCR 识别，请稍候……"

            val inputImage = InputImage.fromFilePath(this, uri)

            recognizer.process(inputImage)
                .addOnSuccessListener { result ->
                    val recognizedText = result.text

                    if (recognizedText.isBlank()) {
                        status.text = "识别完成，但没有找到文字"
                        content.text = "请尝试分享更清晰的截图。"
                    } else {
                        status.text = "中文 OCR 识别完成"
                        content.text = recognizedText
                    }
                }
                .addOnFailureListener { e ->
                    status.text = "文字识别失败"
                    content.text = e.message ?: "未知错误"
                }

        } catch (e: Exception) {
            status.text = "图片读取失败"
            content.text = e.message ?: "未知错误"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        recognizer.close()
    }
}
