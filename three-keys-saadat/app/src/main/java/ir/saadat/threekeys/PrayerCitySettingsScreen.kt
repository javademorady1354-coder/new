package ir.saadat.threekeys

import android.content.SharedPreferences
import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.IBinder
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class PrayerCity(val name: String, val latitude: Double, val longitude: Double)

private val prayerCities = listOf(
    PrayerCity("قم", 34.6416, 50.8746),
    PrayerCity("تهران", 35.6892, 51.3890),
    PrayerCity("مشهد", 36.2605, 59.6168),
    PrayerCity("اصفهان", 32.6546, 51.6680),
    PrayerCity("شیراز", 29.5918, 52.5837),
    PrayerCity("تبریز", 38.0962, 46.2738),
    PrayerCity("اهواز", 31.3183, 48.6706),
    PrayerCity("کرمان", 30.2839, 57.0834),
    PrayerCity("یزد", 31.8974, 54.3569),
    PrayerCity("رشت", 37.2808, 49.5832),
    PrayerCity("ساری", 36.5633, 53.0601),
    PrayerCity("اراک", 34.0917, 49.6892),
    PrayerCity("همدان", 34.7992, 48.5146),
    PrayerCity("کرمانشاه", 34.3142, 47.0650),
    PrayerCity("ارومیه", 37.5527, 45.0761),
    PrayerCity("زاهدان", 29.4963, 60.8629),
    PrayerCity("بندرعباس", 27.1865, 56.2808),
    PrayerCity("سنندج", 35.3219, 46.9862),
    PrayerCity("زنجان", 36.6736, 48.4787),
    PrayerCity("بوشهر", 28.9234, 50.8203),
    PrayerCity("کرج", 35.8400, 50.9391),
    PrayerCity("قزوین", 36.2688, 50.0041),
    PrayerCity("کاشان", 33.9850, 51.4100)
)

private data class PrayerMethod(val title: String, val fajrAngle: Double, val ishaAngle: Double)
private val prayerMethods = listOf(PrayerMethod("مرکز ژئوفیزیک دانشگاه تهران", 17.7, 14.0), PrayerMethod("رابطة العالم الإسلامي", 18.0, 17.0), PrayerMethod("روش مصر", 19.5, 17.5))
private fun prayerClockTime(hour: Double): String {
    val total = (((hour * 60.0).toInt() % 1440) + 1440) % 1440
    return String.format(Locale.US, "%02d:%02d", total / 60, total % 60)
}
private fun calculatePrayerTimes(latitude: Double, longitude: Double, method: PrayerMethod, hanafi: Boolean, dateMillis: Long = System.currentTimeMillis()): List<Pair<String, String>> {
    val tz = TimeZone.getTimeZone("Asia/Tehran")
    val cal = Calendar.getInstance(tz).apply { timeInMillis = dateMillis }
    val day = cal.get(Calendar.DAY_OF_YEAR)
    val days = if (cal.getActualMaximum(Calendar.DAY_OF_YEAR) == 366) 366.0 else 365.0
    val gamma = 2.0 * Math.PI / days * (day - 1)
    val eq = 229.18 * (0.000075 + 0.001868 * kotlin.math.cos(gamma) - 0.032077 * kotlin.math.sin(gamma) - 0.014615 * kotlin.math.cos(2 * gamma) - 0.040849 * kotlin.math.sin(2 * gamma))
    val decl = 0.006918 - 0.399912 * kotlin.math.cos(gamma) + 0.070257 * kotlin.math.sin(gamma) - 0.006758 * kotlin.math.cos(2 * gamma) + 0.000907 * kotlin.math.sin(2 * gamma) - 0.002697 * kotlin.math.cos(3 * gamma) + 0.00148 * kotlin.math.sin(3 * gamma)
    val lat = Math.toRadians(latitude)
    val tzHours = tz.getOffset(cal.timeInMillis) / 3600000.0
    val noon = 12.0 + tzHours - longitude / 15.0 - eq / 60.0
    fun hourAngle(altitudeDegrees: Double): Double {
        val alt = Math.toRadians(altitudeDegrees)
        val cosH = (kotlin.math.sin(alt) - kotlin.math.sin(lat) * kotlin.math.sin(decl)) / (kotlin.math.cos(lat) * kotlin.math.cos(decl))
        return if (cosH < -1.0 || cosH > 1.0) Double.NaN else Math.toDegrees(kotlin.math.acos(cosH)) / 15.0
    }
    val fajrH = hourAngle(-method.fajrAngle)
    val sunriseH = hourAngle(-0.833)
    val sunsetH = hourAngle(-0.833)
    val maghribH = hourAngle(-4.5)
    val ishaH = hourAngle(-method.ishaAngle)
    val asrFactor = if (hanafi) 2.0 else 1.0
    val asrAltitude = Math.toDegrees(kotlin.math.atan(1.0 / (asrFactor + kotlin.math.tan(kotlin.math.abs(lat - decl)))))
    val asrH = hourAngle(asrAltitude)
    val maghrib = noon + maghribH
    return listOf("اذان صبح" to prayerClockTime(noon - fajrH), "طلوع آفتاب" to prayerClockTime(noon - sunriseH), "اذان ظهر" to prayerClockTime(noon), "عصر" to prayerClockTime(noon + asrH), "غروب آفتاب" to prayerClockTime(noon + sunsetH), "اذان مغرب" to prayerClockTime(maghrib), "اذان عشا" to prayerClockTime(noon + ishaH))
}

private val adhanItems = listOf("اذان صبح", "اذان ظهر", "عصر", "اذان مغرب", "اذان عشا")
private const val ADHAN_CHANNEL_ID = "prayer_adhan"
private fun adhanRequestCode(dayOfYear: Int, index: Int) = dayOfYear * 10 + index
private fun adhanPendingIntent(context: Context, requestCode: Int, title: String): PendingIntent {
    val intent = Intent(context, AdhanAlarmReceiver::class.java).putExtra("title", title).putExtra("request_code", requestCode)
    return PendingIntent.getBroadcast(context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
}
private fun ensureAdhanChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(NotificationChannel(ADHAN_CHANNEL_ID, "یادآوری اوقات نماز", NotificationManager.IMPORTANCE_HIGH).apply { description = "اعلان زمان‌های نماز" })
    }
}
private fun scheduleAdhanForDate(context: Context, prefs: SharedPreferences, dateMillis: Long) {
    val cityName = prefs.getString("prayer_city", "قم") ?: "قم"
    val city = prayerCities.firstOrNull { it.name == cityName } ?: prayerCities.first()
    val methodTitle = prefs.getString("prayer_method", prayerMethods.first().title) ?: prayerMethods.first().title
    val method = prayerMethods.firstOrNull { it.title == methodTitle } ?: prayerMethods.first()
    val hanafi = prefs.getBoolean("prayer_hanafi", false)
    val times = calculatePrayerTimes(city.latitude, city.longitude, method, hanafi, dateMillis)
    val tz = TimeZone.getTimeZone("Asia/Tehran")
    val cal = Calendar.getInstance(tz).apply { timeInMillis = dateMillis }
    val day = cal.get(Calendar.DAY_OF_YEAR)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    adhanItems.forEachIndexed { index, title ->
        val time = times.firstOrNull { it.first == title }?.second ?: return@forEachIndexed
        val parts = time.split(":")
        val at = (cal.clone() as Calendar).apply { set(Calendar.HOUR_OF_DAY, parts[0].toInt()); set(Calendar.MINUTE, parts[1].toInt()); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
        val requestCode = adhanRequestCode(day, index)
        if (at.timeInMillis > System.currentTimeMillis()) {
            val pendingIntent = adhanPendingIntent(context, requestCode, title)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                try {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.timeInMillis, pendingIntent)
                } catch (_: SecurityException) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.timeInMillis, pendingIntent)
                }
            } else {
                // Graceful fallback when exact-alarm special access is unavailable.
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.timeInMillis, pendingIntent)
            }
        }
    }
}
private fun scheduleAdhan(context: Context, prefs: SharedPreferences) {
    ensureAdhanChannel(context)
    // Remove stale alarms first so changing city or calculation method cannot leave old prayer times queued.
    cancelAdhan(context)
    val now = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran"))
    scheduleAdhanForDate(context, prefs, now.timeInMillis)
    val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
    scheduleAdhanForDate(context, prefs, tomorrow.timeInMillis)
}
private fun cancelAdhan(context: Context) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val now = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran"))
    repeat(3) { offset ->
        val day = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }.get(Calendar.DAY_OF_YEAR)
        adhanItems.indices.forEach { index ->
            val code = adhanRequestCode(day, index)
            alarmManager.cancel(adhanPendingIntent(context, code, adhanItems[index]))
        }
    }
}
private fun postAdhanNotification(context: Context, title: String) {
    ensureAdhanChannel(context)
    if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
    val notification = NotificationCompat.Builder(context, ADHAN_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
        .setContentTitle("وقت نماز")
        .setContentText("اکنون زمان $title است.")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true).build()
    NotificationManagerCompat.from(context).notify((title.hashCode() and 0x7fffffff), notification)
}
class AdhanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("saadat_local", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("adhan_enabled", false)) return
        val prayerTitle = intent.getStringExtra("title") ?: "نماز"
        postAdhanNotification(context, prayerTitle)
        val audioUri = prefs.getString("adhan_audio_uri", null)
        if (!audioUri.isNullOrBlank()) {
            try {
                val playbackIntent = Intent(context, AdhanPlaybackService::class.java)
                    .setAction(AdhanPlaybackService.ACTION_PLAY)
                    .putExtra(AdhanPlaybackService.EXTRA_URI, audioUri)
                    .putExtra(AdhanPlaybackService.EXTRA_TITLE, prayerTitle)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(playbackIntent)
                else context.startService(playbackIntent)
            } catch (_: Exception) {
                android.util.Log.e("AdhanAlarmReceiver", "Unable to start adhan audio playback")
            }
        }
        val tomorrow = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran")).apply { add(Calendar.DAY_OF_YEAR, 1) }
        scheduleAdhanForDate(context, prefs, tomorrow.timeInMillis)
    }
}

class AdhanPlaybackService : Service() {
    private var player: MediaPlayer? = null
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) { stopPlayback(); return START_NOT_STICKY }
        if (intent?.action != ACTION_PLAY) { stopSelf(startId); return START_NOT_STICKY }
        val uriText = intent.getStringExtra(EXTRA_URI)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "اذان"
        if (uriText.isNullOrBlank()) { stopSelf(startId); return START_NOT_STICKY }
        createPlaybackChannel()
        val stopIntent = PendingIntent.getService(this, 9402, Intent(this, AdhanPlaybackService::class.java).setAction(ACTION_STOP), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(this, PLAYBACK_CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("پخش صدای اذان")
            .setContentText("در حال پخش: " + title)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "توقف", stopIntent)
            .build()
        startForeground(9401, notification)
        stopPlayerOnly()
        try {
            val media = MediaPlayer()
            player = media
            media.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            media.setWakeMode(this, android.os.PowerManager.PARTIAL_WAKE_LOCK)
            media.setDataSource(this, android.net.Uri.parse(uriText))
            media.setOnPreparedListener { it.start() }
            media.setOnCompletionListener { stopPlayback() }
            media.setOnErrorListener { _, _, _ -> stopPlayback(); true }
            media.prepareAsync()
        } catch (_: Exception) { stopPlayback() }
        return START_NOT_STICKY
    }
    private fun createPlaybackChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(NotificationChannel(PLAYBACK_CHANNEL, "پخش صدای اذان", NotificationManager.IMPORTANCE_LOW))
        }
    }
    private fun stopPlayerOnly() {
        try { player?.setOnCompletionListener(null); player?.setOnErrorListener(null); player?.stop() } catch (_: Exception) { }
        try { player?.release() } catch (_: Exception) { }
        player = null
    }
    private fun stopPlayback() {
        stopPlayerOnly()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) stopForeground(STOP_FOREGROUND_REMOVE)
        else { @Suppress("DEPRECATION") stopForeground(true) }
        stopSelf()
    }
    override fun onDestroy() { stopPlayerOnly(); super.onDestroy() }
    companion object {
        const val ACTION_PLAY = "ir.saadat.threekeys.action.PLAY_ADHAN"
        const val ACTION_STOP = "ir.saadat.threekeys.action.STOP_ADHAN"
        const val EXTRA_URI = "audio_uri"
        const val EXTRA_TITLE = "prayer_title"
        private const val PLAYBACK_CHANNEL = "adhan_audio_playback"
    }
}

class AdhanBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = context.getSharedPreferences("saadat_local", Context.MODE_PRIVATE)
            if (prefs.getBoolean("adhan_enabled", false)) scheduleAdhan(context, prefs)
        }
    }
}


private data class AdhanVoice(val name: String, val sourceUrl: String, val note: String, val directAudioUrl: String? = null, val fileName: String? = null)
private val adhanVoices = listOf(
    AdhanVoice("آقاتی", "https://www.kazemian.net/زیباترین-اذان/", "محمد آقاتی", "https://www.kazemian.net/wp-content/uploads/2020/09/Azan.aghati_YasDL.com_.mp3", "azan_aghati.mp3"),
    AdhanVoice("مؤذن‌زاده اردبیلی", "https://www.kazemian.net/زیباترین-اذان/", "رحیم مؤذن‌زاده اردبیلی", "https://www.kazemian.net/wp-content/uploads/۲۰۲۰/۰۹/موذنزاده.mp3", "azan_moazenzadeh_ardabili.mp3"),
)

@Composable
private fun AdhanAudioSelection(prefs: SharedPreferences) {
    val context = LocalContext.current
    var audioUri by remember { mutableStateOf(prefs.getString("adhan_audio_uri", null)) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                audioUri = uri.toString()
                prefs.edit().putString("adhan_audio_uri", audioUri).apply()
                android.widget.Toast.makeText(context, "فایل صوتی برای یادآوری‌های بعدی انتخاب شد.", android.widget.Toast.LENGTH_LONG).show()
            } catch (_: Exception) {
                android.widget.Toast.makeText(context, "دسترسی پایدار به فایل داده نشد؛ فایل دیگری انتخاب کنید.", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF4FF))) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("انتخاب صدای اذان برای پخش خودکار", color = Color(0xFF174B78), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text("یک فایل صوتی از حافظه دستگاه انتخاب کنید. فایل باید در دستگاه باقی بماند و دسترسی آن برای برنامه حفظ شود.", color = Color(0xFF385A78), fontSize = 12.sp, lineHeight = 18.sp)
            Text(if (audioUri.isNullOrBlank()) "هنوز فایلی انتخاب نشده است؛ در این حالت فقط اعلان متنی ارسال می‌شود." else "فایل انتخاب‌شده: " + (android.net.Uri.parse(audioUri).lastPathSegment ?: "فایل صوتی"), color = Color(0xFF174B78), fontSize = 12.sp)
            OutlinedButton(onClick = { picker.launch(arrayOf("audio/*")) }, modifier = Modifier.fillMaxWidth()) { Text("انتخاب فایل صوتی از دستگاه") }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val uri = audioUri
                    if (!uri.isNullOrBlank()) {
                        val play = Intent(context, AdhanPlaybackService::class.java).setAction(AdhanPlaybackService.ACTION_PLAY)
                            .putExtra(AdhanPlaybackService.EXTRA_URI, uri).putExtra(AdhanPlaybackService.EXTRA_TITLE, "آزمایش صدا")
                        try { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(play) else context.startService(play) }
                        catch (_: Exception) { android.widget.Toast.makeText(context, "پخش آزمایشی آغاز نشد؛ فایل یا مجوز آن را بررسی کنید.", android.widget.Toast.LENGTH_LONG).show() }
                    }
                }, enabled = !audioUri.isNullOrBlank(), modifier = Modifier.weight(1f)) { Text("آزمایش پخش") }
                OutlinedButton(onClick = { context.startService(Intent(context, AdhanPlaybackService::class.java).setAction(AdhanPlaybackService.ACTION_STOP)) }, modifier = Modifier.weight(1f)) { Text("توقف صدا") }
            }
            TextButton(onClick = { audioUri = null; prefs.edit().remove("adhan_audio_uri").apply() }, enabled = !audioUri.isNullOrBlank(), modifier = Modifier.fillMaxWidth()) { Text("حذف فایل انتخاب‌شده") }
            Text("پخش خودکار فقط پس از انتخاب فایل فعال می‌شود. از فایل‌هایی استفاده کنید که مالک آن هستید یا اجازه استفاده از آن‌ها را دارید.", color = Color(0xFF795548), fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun AdhanVoiceDownloads() {
    val context = LocalContext.current
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF1EDFF))) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("دریافت صدای اذان", color = Color(0xFF443477), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text("در حال حاضر دو صدای آقاتی و مؤذن‌زاده اردبیلی در دسترس‌اند. گزینه‌هایی که مجوز معتبر استفاده از آن‌ها تأیید نشده بود، از فهرست حذف شدند.", color = Color(0xFF5D5575), fontSize = 12.sp, lineHeight = 18.sp)
            adhanVoices.forEach { voice ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(voice.name, color = Color(0xFF292443), fontWeight = FontWeight.Bold)
                            Text(voice.note, color = Color(0xFF6C6680), fontSize = 11.sp)
                        }
                        TextButton(onClick = {
                            if (voice.directAudioUrl != null && voice.fileName != null) {
                                try {
                                    val request = android.app.DownloadManager.Request(android.net.Uri.parse(voice.directAudioUrl))
                                        .setTitle("اذان ${voice.name}")
                                        .setDescription("دریافت فایل صوتی اذان")
                                        .setMimeType("audio/mpeg")
                                        .setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                        .setAllowedOverMetered(true)
                                        .setAllowedOverRoaming(false)
                                    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
                                    manager.enqueue(request)
                                    android.widget.Toast.makeText(context, "دانلود به صف دریافت‌ها اضافه شد.", android.widget.Toast.LENGTH_LONG).show()
                                } catch (_: Exception) {
                                    android.widget.Toast.makeText(context, "شروع دانلود ممکن نشد؛ صفحهٔ منبع باز می‌شود.", android.widget.Toast.LENGTH_LONG).show()
                                    context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(voice.sourceUrl)))
                                }
                            } else {
                                context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(voice.sourceUrl)))
                            }
                        }) { Text(if (voice.directAudioUrl != null) "دانلود فایل" else "بازکردن منبع") }
                    }
                }
            }
            Text("توجه: فایل‌ها در برنامه جاسازی نشده‌اند. دانلود با سرویس اندروید انجام می‌شود. پیش از استفاده یا بازنشر، شرایط مجوز و حقوق صاحب اثر را بررسی کنید.", color = Color(0xFF795548), fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
}
@Composable
fun PrayerCitySettingsScreen(prefs: SharedPreferences) {
    var selectedCity by remember { mutableStateOf(prefs.getString("prayer_city", "قم") ?: "قم") }
    var search by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var methodTitle by remember { mutableStateOf(prefs.getString("prayer_method", prayerMethods.first().title) ?: prayerMethods.first().title) }
    var methodExpanded by remember { mutableStateOf(false) }
    var hanafi by remember { mutableStateOf(prefs.getBoolean("prayer_hanafi", false)) }
    var adhanEnabled by remember { mutableStateOf(prefs.getBoolean("adhan_enabled", false)) }
    var permissionDenied by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) { adhanEnabled = true; prefs.edit().putBoolean("adhan_enabled", true).apply(); scheduleAdhan(context, prefs); permissionDenied = false }
        else permissionDenied = true
    }
    val city = prayerCities.firstOrNull { it.name == selectedCity } ?: prayerCities.first()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("تنظیمات شهر و اوقات شرعی", color = Color(0xFF6957D8), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFECE9FF))) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("شهر پیش‌فرض برنامه", fontWeight = FontWeight.Bold, color = Color(0xFF292443))
                Text("قم", color = Color(0xFF6957D8), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text("در نخستین اجرا، قم انتخاب می‌شود. انتخاب بعدی شما در دستگاه ذخیره خواهد شد.", color = Color(0xFF292443), fontSize = 12.sp)
            }
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it; expanded = true },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("جست‌وجوی شهر") },
            placeholder = { Text("نام شهر را بنویس...") },
            singleLine = true
        )
        OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
            Text("شهر انتخاب‌شده: $selectedCity  ▾")
        }
        if (expanded || search.isNotBlank()) {
            prayerCities.filter { it.name.contains(search.trim(), ignoreCase = true) }.forEach { item ->
                TextButton(
                    onClick = {
                        selectedCity = item.name
                        prefs.edit().putString("prayer_city", item.name).apply()
                        if (adhanEnabled) scheduleAdhan(context, prefs)
                        search = ""
                        expanded = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (item.name == selectedCity) "✓  ${item.name}" else item.name) }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("موقعیت ثبت‌شده", color = Color(0xFF292443), fontWeight = FontWeight.Bold)
                Text("عرض جغرافیایی: ${city.latitude}", color = Color(0xFF292443), fontSize = 13.sp)
                Text("طول جغرافیایی: ${city.longitude}", color = Color(0xFF292443), fontSize = 13.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5F2))) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("اوقات شرعی امروز", color = Color(0xFF174B43), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text("محاسبه بر پایه تاریخ جاری ایران و مختصات شهر انتخابی", color = Color(0xFF42665F), fontSize = 12.sp)
                OutlinedButton(onClick = { methodExpanded = !methodExpanded }, modifier = Modifier.fillMaxWidth()) { Text("روش محاسبه: $methodTitle  ▾") }
                if (methodExpanded) prayerMethods.forEach { method ->
                    TextButton(onClick = { methodTitle = method.title; prefs.edit().putString("prayer_method", method.title).apply(); if (adhanEnabled) scheduleAdhan(context, prefs); methodExpanded = false }, modifier = Modifier.fillMaxWidth()) { Text(if (method.title == methodTitle) "✓  ${method.title}" else method.title) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !hanafi, onClick = { hanafi = false; prefs.edit().putBoolean("prayer_hanafi", false).apply(); if (adhanEnabled) scheduleAdhan(context, prefs) }, label = { Text("عصر شافعی") })
                    FilterChip(selected = hanafi, onClick = { hanafi = true; prefs.edit().putBoolean("prayer_hanafi", true).apply(); if (adhanEnabled) scheduleAdhan(context, prefs) }, label = { Text("عصر حنفی") })
                }
                val chosenMethod = prayerMethods.firstOrNull { it.title == methodTitle } ?: prayerMethods.first()
                calculatePrayerTimes(city.latitude, city.longitude, chosenMethod, hanafi).forEach { item ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(item.first, color = Color(0xFF174B43), fontWeight = FontWeight.Medium); Text(item.second, color = Color(0xFF174B43), fontWeight = FontWeight.Bold) }
                }
                Text("این زمان‌ها برآورد نجومی‌اند و ممکن است با تقویم رسمی یا اعلام دفترهای محلی چند دقیقه اختلاف داشته باشند. برای برنامه عبادی، زمان اعلام‌شده مرجع محلی را ملاک قرار دهید.", color = Color(0xFF42665F), fontSize = 11.sp, lineHeight = 18.sp)
            }
        }
        AdhanAudioSelection(prefs)
        AdhanVoiceDownloads()
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("یادآوری زمان نماز", color = Color(0xFF68420A), fontWeight = FontWeight.Bold)
                        Text("اعلان متنی برای صبح، ظهر، عصر، مغرب و عشا", color = Color(0xFF765B32), fontSize = 12.sp)
                    }
                    Switch(checked = adhanEnabled, onCheckedChange = { enabled ->
                        if (!enabled) { adhanEnabled = false; prefs.edit().putBoolean("adhan_enabled", false).apply(); cancelAdhan(context); permissionDenied = false }
                        else if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                        else { adhanEnabled = true; prefs.edit().putBoolean("adhan_enabled", true).apply(); scheduleAdhan(context, prefs); permissionDenied = false }
                    })
                }
                if (permissionDenied) Text("مجوز اعلان داده نشد؛ از تنظیمات برنامه، اعلان‌ها را فعال کنید.", color = Color(0xFFB3261E), fontSize = 12.sp)
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                val exactAlarmAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !exactAlarmAllowed) {
                    Text("برای زمان‌بندی دقیق‌تر، دسترسی «هشدارها و یادآورهای دقیق» را در تنظیمات ویژه برنامه فعال کنید.", color = Color(0xFF9A5A00), fontSize = 12.sp, lineHeight = 18.sp)
                    OutlinedButton(onClick = {
                        try {
                            context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                data = android.net.Uri.parse("package:${context.packageName}")
                            })
                        } catch (_: Exception) {
                            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = android.net.Uri.parse("package:${context.packageName}")
                            })
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("بازکردن تنظیمات هشدار دقیق") }
                }
                OutlinedButton(onClick = {
                    if (adhanEnabled) {
                        scheduleAdhan(context, prefs)
                        android.widget.Toast.makeText(context, if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) "یادآوری‌ها با زمان‌بندی تقریبی ثبت شدند؛ دسترسی هشدار دقیق فعال نیست." else "زمان‌های یادآوری دوباره برنامه‌ریزی شدند.", android.widget.Toast.LENGTH_LONG).show()
                    }
                }, enabled = adhanEnabled, modifier = Modifier.fillMaxWidth()) { Text("برنامه‌ریزی دوباره یادآوری‌ها") }
                Text(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !exactAlarmAllowed) "بدون این دسترسی، اندروید ممکن است اعلان‌ها را با تأخیر ارسال کند. این قابلیت فعلاً اعلان متنی است و صدای اذان پخش نمی‌کند." else "این قابلیت فعلاً اعلان متنی است و صدای اذان پخش نمی‌کند. برای پایداری بیشتر، محدودیت‌های صرفه‌جویی باتری و اعلان‌های گوشی را نیز بررسی کنید.", color = Color(0xFF765B32), fontSize = 11.sp, lineHeight = 17.sp)
            }
        }
        OutlinedButton(
            onClick = {
                selectedCity = "قم"
                prefs.edit().putString("prayer_city", "قم").apply()
                if (adhanEnabled) scheduleAdhan(context, prefs)
                search = ""
                expanded = false
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("بازگرداندن شهر پیش‌فرض قم") }
        Text(
            "برای دریافت یادآوری، کلید «یادآوری زمان نماز» را روشن و مجوز اعلان‌های برنامه را فعال کنید. اعلان‌ها متنی‌اند و ممکن است به‌دلیل محدودیت باتری یا تنظیمات گوشی با تأخیر برسند. زمان‌های بالا محاسباتی‌اند و جایگزین تقویم رسمی نیستند.",
            color = Color(0xFF77718D), fontSize = 12.sp, lineHeight = 20.sp
        )
    }
}
