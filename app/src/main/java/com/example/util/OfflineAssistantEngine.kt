package com.example.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.model.AppLanguage
import com.example.data.model.CompanionGender
import com.example.data.model.RobotEmotion
import com.example.data.model.WeatherEffect
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AssistantActionResult(
    val reply: String,
    val emotion: RobotEmotion,
    val newWeather: WeatherEffect? = null,
    val requestUnlock: Boolean = false
)

class OfflineAssistantEngine(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var speechRecognizer: SpeechRecognizer? = null

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
            }
        } catch (_: Exception) {
            ttsReady = false
        }
    }

    fun speak(
        text: String,
        language: AppLanguage,
        enabled: Boolean,
        gender: CompanionGender = CompanionGender.FEMALE,
        onSpeakingChanged: (Boolean) -> Unit = {}
    ) {
        if (!enabled || !ttsReady) {
            onSpeakingChanged(false)
            return
        }
        try {
            val locale = if (language == AppLanguage.ARABIC) Locale("ar") else Locale.ENGLISH
            tts?.language = locale
            tts?.setSpeechRate(if (gender == CompanionGender.MALE) 0.92f else 0.96f)
            tts?.setPitch(if (gender == CompanionGender.MALE) 0.84f else 1.08f)
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = onSpeakingChanged(true)
                override fun onDone(utteranceId: String?) = onSpeakingChanged(false)
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) = onSpeakingChanged(false)
            })
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sukoon_noor_${System.currentTimeMillis()}")
        } catch (_: Exception) {
            onSpeakingChanged(false)
        }
    }

    fun startOfflineListening(
        language: AppLanguage,
        onPartialOrReady: () -> Unit,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError(
                if (language == AppLanguage.ARABIC)
                    "التعرف الصوتي غير متوفر على هذا المحاكي، جرّب الأوامر السريعة بالأسفل."
                else
                    "Voice recognition unavailable on this device. Tap a quick command below."
            )
            return
        }
        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) = onPartialOrReady()
                    override fun onBeginningOfSpeech() = Unit
                    override fun onRmsChanged(rmsdB: Float) = Unit
                    override fun onBufferReceived(buffer: ByteArray?) = Unit
                    override fun onEndOfSpeech() = Unit
                    override fun onError(error: Int) {
                        val msg = if (language == AppLanguage.ARABIC)
                            "لم أتمكن من سماع صوت واضح، حاول مجدداً أو استخدم الأزرار السريعة."
                        else
                            "Couldn't hear clearly offline. Try again or tap a command chip."
                        onError(msg)
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull().orEmpty()
                        if (text.isNotBlank()) onResult(text) else onError("")
                    }

                    override fun onPartialResults(partialResults: Bundle?) = Unit
                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                })
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    if (language == AppLanguage.ARABIC) "ar-SA" else "en-US"
                )
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            speechRecognizer?.startListening(intent)
        } catch (_: Exception) {
            onError(
                if (language == AppLanguage.ARABIC)
                    "تعذر تشغيل الميكروفون المحلي."
                else
                    "Unable to start offline microphone."
            )
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            speechRecognizer?.destroy()
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
    }

    fun processCommand(
        rawQuery: String,
        language: AppLanguage,
        batteryPercent: Int,
        isCharging: Boolean,
        isAutoConnected: Boolean,
        currentWeather: WeatherEffect
    ): AssistantActionResult {
        val q = rawQuery.lowercase(Locale.ROOT).trim()
        val isAr = language == AppLanguage.ARABIC

        val timeFmt = SimpleDateFormat("h:mm a", if (isAr) Locale("ar") else Locale.ENGLISH)
        val dateFmt = SimpleDateFormat("EEEE, d MMMM", if (isAr) Locale("ar") else Locale.ENGLISH)
        val now = Date()
        val timeStr = timeFmt.format(now)
        val dateStr = dateFmt.format(now)

        return when {
            q.containsAny("unlock", "open", "افتح", "فتح", "فك") -> AssistantActionResult(
                reply = if (isAr) "بكل سرور، أفتح لك القفل الآن بسلاسة." else "Certainly. Opening your lock screen seamlessly now.",
                emotion = RobotEmotion.CELEBRATORY,
                requestUnlock = true
            )

            q.containsAny("rain", "مطر", "ممطر") -> AssistantActionResult(
                reply = if (isAr) "فعّلت أجواء المطر الليلي الهادئ لأجلك." else "Switched the horizon to calm midnight rain.",
                emotion = RobotEmotion.CALM,
                newWeather = WeatherEffect.RAIN
            )

            q.containsAny("snow", "ثلج", "ثلوج") -> AssistantActionResult(
                reply = if (isAr) "الأجواء الآن تتساقط فيها الثلوج الساكنة." else "Soft snowfall activated across the dark sky.",
                emotion = RobotEmotion.HAPPY,
                newWeather = WeatherEffect.SNOW
            )

            q.containsAny("storm", "thunder", "عاصف", "رعد") -> AssistantActionResult(
                reply = if (isAr) "أجواء العاصفة الرعدية مفعلة، أنا متأهب معك." else "Thunderstorm atmosphere engaged. Staying watchful.",
                emotion = RobotEmotion.PROTECTIVE,
                newWeather = WeatherEffect.STORM
            )

            q.containsAny("desert", "sand", "dust", "صحراء", "غبار", "نسيم", "رمال") -> AssistantActionResult(
                reply = if (isAr) "نسيم الصحراء الذهبي يمر بهدوء عبر الشاشة." else "Golden desert breeze drifting across the horizon.",
                emotion = RobotEmotion.CURIOUS,
                newWeather = WeatherEffect.DESERT_WIND
            )

            q.containsAny("mist", "fog", "ضباب") -> AssistantActionResult(
                reply = if (isAr) "فعّلت طبقة الضباب الليلي المخملي." else "Velvet night mist rolled into view.",
                emotion = RobotEmotion.SLEEPY,
                newWeather = WeatherEffect.MIST
            )

            q.containsAny("clear", "star", "صافي", "نجوم") -> AssistantActionResult(
                reply = if (isAr) "سماء صافية مرصعة بالنجوم، ليلة هادئة." else "Clear starlight night restored. Calm skies ahead.",
                emotion = RobotEmotion.CALM,
                newWeather = WeatherEffect.CLEAR_NIGHT
            )

            q.containsAny("time", "clock", "ساعة", "الوقت", "كم الساعة", "date", "تاريخ") -> AssistantActionResult(
                reply = if (isAr) "الساعة الآن $timeStr، اليوم $dateStr." else "It is currently $timeStr on $dateStr.",
                emotion = RobotEmotion.CURIOUS
            )

            q.containsAny("weather", "طقس", "الجو") -> {
                val wLabel = stringsFor(language).weatherName(currentWeather)
                AssistantActionResult(
                    reply = if (isAr)
                        "الطقس المعروض حالياً هو $wLabel. قل «وضع المطر» أو «وضع الثلج» أو «نسيم الصحراء» لتغييره."
                    else
                        "Current atmosphere is $wLabel. Say rain mode, snow mode, storm, or desert breeze to shift it.",
                    emotion = RobotEmotion.CURIOUS
                )
            }

            q.containsAny("battery", "power", "بطاري", "شحن") -> AssistantActionResult(
                reply = if (isAr) {
                    val ch = if (isCharging) "والجهاز قيد الشحن الآن." else "وضع التوفير المحلي نشط."
                    "مستوى البطارية $batteryPercent٪ $ch"
                } else {
                    val ch = if (isCharging) "and currently charging." else "with offline battery saver ready."
                    "Battery is at $batteryPercent% $ch"
                },
                emotion = if (batteryPercent < 20) RobotEmotion.PROTECTIVE else RobotEmotion.HAPPY
            )

            q.containsAny("car", "auto", "سيار", "أوتو", "مركب") -> AssistantActionResult(
                reply = if (isAutoConnected) {
                    if (isAr) "أندرويد أوتو متصل الآن. الفتح التلقائي دون لمس جاهز."
                    else "Android Auto is linked. Hands-free unlock is armed and ready."
                } else {
                    if (isAr) "السيارة غير متصلة حالياً. البصمة والنمط جاهزان لحمايتك."
                    else "No vehicle linked right now. Biometric and pattern locks remain armed."
                },
                emotion = if (isAutoConnected) RobotEmotion.CELEBRATORY else RobotEmotion.PROTECTIVE
            )

            q.containsAny("wisdom", "quote", "fact", "حكمة", "مقولة", "نصيحة") -> {
                val arQuotes = listOf(
                    "الهدوء قوة لا يدركها إلا من اتزن قلبه قبل خطوته.",
                    "الخصوصية الحقيقية أن تبقى أسرارك في يدك دون سحابة خارجية.",
                    "الطريق الطويل يصبح أيسر حين تكون شاشتك صافية وروحك مطمئنة."
                )
                val enQuotes = listOf(
                    "Stillness is the sharpest luxury in a noisy world.",
                    "True privacy lives silently on your own device — zero cloud required.",
                    "Small intentional rituals make every drive calmer and safer."
                )
                val pick = (now.time % 3).toInt()
                AssistantActionResult(
                    reply = if (isAr) arQuotes[pick] else enQuotes[pick],
                    emotion = RobotEmotion.HAPPY
                )
            }

            q.containsAny("hello", "hi", "hey", "salam", "مرحبا", "سلام", "اهلا", "هلا", "أهلاً") -> AssistantActionResult(
                reply = if (isAr) "أهلاً بك، أنا نور مساعدك المحلي. أعمل دون إنترنت لحماية خصوصيتك."
                else "Hello. I am Noor, your offline companion — private, serene, and always ready.",
                emotion = RobotEmotion.HAPPY
            )

            else -> AssistantActionResult(
                reply = if (isAr)
                    "سمعتك جيداً دون اتصال. يمكنك سؤالي عن الساعة أو البطارية أو الطقس أو حالة السيارة أو فتح القفل."
                else
                    "I heard you offline. Ask me for the time, battery, weather, car status, wisdom, or say unlock.",
                emotion = RobotEmotion.THINKING
            )
        }
    }

    private fun String.containsAny(vararg keywords: String): Boolean =
        keywords.any { this.contains(it) }
}
