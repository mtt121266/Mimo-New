package com.mimo.assistant

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var speech: TextToSpeech
    private lateinit var status: TextView
    private lateinit var orb: MimoOrbView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(20, 22, 35)
        window.navigationBarColor = Color.rgb(20, 22, 35)

        speech = TextToSpeech(this, this)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(30, 30, 30, 30)
        layout.setBackgroundColor(Color.rgb(20, 22, 35))

        val title = TextView(this)
        title.text = "M I M O"
        title.textSize = 34f
        title.setTextColor(Color.WHITE)
        title.gravity = Gravity.CENTER

        status = TextView(this)
        status.text = "سلام! من میمو هستم."
        status.textSize = 19f
        status.setTextColor(Color.WHITE)
        status.gravity = Gravity.CENTER

        orb = MimoOrbView(this)

        val orbSize = (260 * resources.displayMetrics.density).toInt()

        val button = Button(this)
        button.text = "صحبت با Mimo"
        button.textSize = 18f
        button.setOnClickListener {
            startListening()
        }

        layout.addView(title)
        layout.addView(orb, LinearLayout.LayoutParams(orbSize, orbSize))
        layout.addView(status)
        layout.addView(button)

        setContentView(layout)
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "تشخیص صدا در دسترس نیست."
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "با میمو صحبت کن")

        try {
            startActivityForResult(intent, 100)
            status.text = "دارم گوش می‌دم..."
        } catch (e: Exception) {
            status.text = "خطا در اجرای میکروفون"
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val results = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            val heard = results?.firstOrNull() ?: return

            status.text = "تو گفتی: $heard"
            respond(heard)
        }
    }

    private fun respond(text: String) {
        val answer = when {
            text.contains("سلام") ||
                    text.lowercase().contains("hello") ->
                "سلام! خوش اومدی. من میمو هستم."

            text.contains("اسمت") ||
                    text.lowercase().contains("your name") ->
                "اسم من میمو است."

            text.contains("خوبی") ||
                    text.lowercase().contains("how are you") ->
                "ممنون! آماده کمک هستم."

            else ->
                "متوجه شدم. هوش مصنوعی آنلاین من هنوز فعال نشده."
        }

        status.text = answer

        val language = if (text.any { it in 'آ'..'ی' }) {
            Locale("fa", "IR")
        } else {
            Locale.US
        }

        speech.language = language
        speech.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "mimo_reply")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            speech.language = Locale("fa", "IR")
        }
    }

    override fun onDestroy() {
        if (::speech.isInitialized) {
            speech.stop()
            speech.shutdown()
        }
        super.onDestroy()
    }
}
