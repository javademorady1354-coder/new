package ir.saadat.threekeys

import android.content.SharedPreferences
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

@Composable
fun PrayerCitySettingsScreen(prefs: SharedPreferences) {
    var selectedCity by remember { mutableStateOf(prefs.getString("prayer_city", "قم") ?: "قم") }
    var search by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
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
            "توجه: این بخش در این مرحله شهر و مختصات را ذخیره می‌کند. محاسبه و نمایش زمان دقیق اذان، انتخاب روش محاسبه و اعلان‌های اذان در مرحله بعدی به آن متصل می‌شود.",
            color = Color(0xFF77718D), fontSize = 12.sp, lineHeight = 20.sp
        )
    }
}
