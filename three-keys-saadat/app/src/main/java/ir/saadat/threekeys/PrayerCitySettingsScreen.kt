package ir.saadat.threekeys

import android.content.SharedPreferences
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
private fun calculatePrayerTimes(latitude: Double, longitude: Double, method: PrayerMethod, hanafi: Boolean): List<Pair<String, String>> {
    val tz = TimeZone.getTimeZone("Asia/Tehran")
    val cal = Calendar.getInstance(tz)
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
@Composable
fun PrayerCitySettingsScreen(prefs: SharedPreferences) {
    var selectedCity by remember { mutableStateOf(prefs.getString("prayer_city", "قم") ?: "قم") }
    var search by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var methodTitle by remember { mutableStateOf(prefs.getString("prayer_method", prayerMethods.first().title) ?: prayerMethods.first().title) }
    var methodExpanded by remember { mutableStateOf(false) }
    var hanafi by remember { mutableStateOf(prefs.getBoolean("prayer_hanafi", false)) }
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
                    TextButton(onClick = { methodTitle = method.title; prefs.edit().putString("prayer_method", method.title).apply(); methodExpanded = false }, modifier = Modifier.fillMaxWidth()) { Text(if (method.title == methodTitle) "✓  ${method.title}" else method.title) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !hanafi, onClick = { hanafi = false; prefs.edit().putBoolean("prayer_hanafi", false).apply() }, label = { Text("عصر شافعی") })
                    FilterChip(selected = hanafi, onClick = { hanafi = true; prefs.edit().putBoolean("prayer_hanafi", true).apply() }, label = { Text("عصر حنفی") })
                }
                val chosenMethod = prayerMethods.firstOrNull { it.title == methodTitle } ?: prayerMethods.first()
                calculatePrayerTimes(city.latitude, city.longitude, chosenMethod, hanafi).forEach { item ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(item.first, color = Color(0xFF174B43), fontWeight = FontWeight.Medium); Text(item.second, color = Color(0xFF174B43), fontWeight = FontWeight.Bold) }
                }
                Text("این زمان‌ها برآورد نجومی‌اند و ممکن است با تقویم رسمی یا اعلام دفترهای محلی چند دقیقه اختلاف داشته باشند. برای برنامه عبادی، زمان اعلام‌شده مرجع محلی را ملاک قرار دهید.", color = Color(0xFF42665F), fontSize = 11.sp, lineHeight = 18.sp)
            }
        }
        OutlinedButton(
            onClick = {
                selectedCity = "قم"
                prefs.edit().putString("prayer_city", "قم").apply()
                search = ""
                expanded = false
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("بازگرداندن شهر پیش‌فرض قم") }
        Text(
            "یادآوری: اعلان خودکار اذان هنوز فعال نشده است. زمان‌های بالا محاسباتی‌اند و جایگزین تقویم رسمی نیستند.",
            color = Color(0xFF77718D), fontSize = 12.sp, lineHeight = 20.sp
        )
    }
}
