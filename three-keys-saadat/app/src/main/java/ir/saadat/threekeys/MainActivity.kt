package ir.saadat.threekeys

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection

private val Navy = Color(0xFF17313B)
private val Gold = Color(0xFFC69B45)
private val Cream = Color(0xFFF7F3E9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("saadat_local", MODE_PRIVATE)
        setContent {
            var page by remember { mutableStateOf("home") }
            var note by remember { mutableStateOf(prefs.getString("note", "") ?: "") }
            var selected by remember { mutableIntStateOf(-1) }
            var answered by remember { mutableStateOf(false) }
            var done by remember { mutableStateOf((0..2).map { prefs.getBoolean("task_$it", false) }) }
            MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Gold, background = Cream)) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(Modifier.fillMaxSize(), color = Cream) {
                        Column(Modifier.fillMaxSize()) {
                            if (page != "home") TextButton(onClick = { page = "home" }) { Text("بازگشت به صفحه اصلی") }
                            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                when(page) {
                                    "home" -> {
                                        Card(colors = CardDefaults.cardColors(containerColor = Navy)) {
                                            Column(Modifier.fillMaxWidth().padding(22.dp)) {
                                                Text("سه کلید سعادت", color = Color(0xFFE9D6A5), fontSize = 29.sp, fontWeight = FontWeight.Bold)
                                                Text("با الهام از حدیث امام جواد علیه‌السلام", color = Color.White)
                                                Spacer(Modifier.height(18.dp))
                                                Text("المُؤمِنُ یَحتاجُ إلی ثَلاثِ خِصال", color = Color.White, fontSize = 20.sp, textAlign = TextAlign.Center)
                                                Text("توفیق الهی • واعظ درونی • پذیرش نصیحت", color = Color(0xFFE9D6A5))
                                            }
                                        }
                                        listOf("حدیث و ترجمه" to "hadith", "شرح و تفسیر" to "explain", "سه مهارت مؤمن" to "skills", "تمرین روزانه" to "practice", "آزمون شناخت حدیث" to "quiz", "دفتر محاسبه نفس" to "journal").forEach { (label,target) ->
                                            Card(onClick = { page = target }, colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                                Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(label, color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                                    Text("‹", color = Gold, fontSize = 24.sp)
                                                }
                                            }
                                        }
                                    }
                                    "hadith" -> {
                                        Heading("حدیث و ترجمه")
                                        Text("قالَ الإمامُ مُحَمَّدُ بنُ عَلِیٍّ الجَوادُ علیه‌السلام", color = Navy)
                                        Text("المُؤمِنُ یَحتاجُ إلی ثَلاثِ خِصالٍ: تَوْفیقٍ مِنَ اللهِ عَزَّ وَجَلَّ، وَواعِظٍ مِنْ نَفْسِهِ، وَقَبولٍ مِمَّنْ یَنْصَحُهُ.", fontSize = 21.sp, lineHeight = 36.sp, color = Navy)
                                        Text("مؤمن به سه خصلت نیاز دارد: توفیق از جانب خداوند، واعظی از درون خود و پذیرش نصیحت کسی که او را راهنمایی می‌کند.", fontSize = 16.sp, lineHeight = 29.sp)
                                        Text("منبع ذکرشده: بحارالأنوار، جلد ۷۲، صفحه ۶۵، حدیث ۳.", color = Color.Gray)
                                    }
                                    "explain" -> {
                                        Heading("شرح و تفسیر")
                                        Explain("۱. توفیق الهی", "توفیق یعنی فراهم‌شدن زمینه خیر با یاری خداوند. انسان باید دعا کند، اما دعا را جایگزین تلاش نکند.")
                                        Explain("۲. واعظی از درون خود", "یعنی پیش از آنکه دیگران اشتباه انسان را یادآوری کنند، خودش رفتار و نیتش را بررسی کند و مسئولیت اصلاح را بپذیرد.")
                                        Explain("۳. پذیرش نصیحت", "یعنی سخن خیرخواهانه دیگران را با آرامش بشنود و منصفانه بسنجد. حق‌پذیری به معنای قبول بی‌چون‌وچرای هر حرفی نیست.")
                                        Text("این سه خصلت، رابطه انسان با خدا، خودش و دیگران را سامان می‌دهند.", fontWeight = FontWeight.Bold, color = Navy)
                                    }
                                    "skills" -> {
                                        Heading("سه مهارت مؤمن")
                                        Explain("کلید اول: پیوند با خدا", "برای کار خیر دعا کن، شکرگزار باش و در کنار توکل، برنامه‌ریزی و تلاش را فراموش نکن.")
                                        Explain("کلید دوم: مراقبت از خویش", "پیش از واکنش در عصبانیت مکث کن؛ رفتار و نیت خود را بررسی کن و اشتباه را جبران کن.")
                                        Explain("کلید سوم: حق‌پذیری", "به سخن دیگران گوش بده، محتوای تذکر را منصفانه بسنج و اگر درست بود از اصلاح خود استقبال کن.")
                                    }
                                    "practice" -> {
                                        Heading("تمرین روزانه")
                                        Text("پس از انجام هر تمرین، آن را علامت بزن. وضعیت روی همین گوشی ذخیره می‌شود.")
                                        val tasks = listOf("برای یک کار خیر دعا کردم و قدمی عملی برداشتم.", "رفتار و تصمیم‌های امروز خود را بررسی کردم.", "به یک تذکر یا دیدگاه متفاوت با دقت گوش دادم.")
                                        tasks.forEachIndexed { i,t ->
                                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                                Checkbox(done[i], onCheckedChange = { v -> done = done.toMutableList().also { it[i]=v }; prefs.edit().putBoolean("task_$i",v).apply() })
                                                Text(t, modifier = Modifier.weight(1f), lineHeight = 24.sp)
                                            }
                                        }
                                        Text("پیشرفت امروز: ${done.count { it }} از ۳")
                                        LinearProgressIndicator(progress = { done.count { it } / 3f }, modifier = Modifier.fillMaxWidth())
                                    }
                                    "quiz" -> {
                                        Heading("آزمون شناخت حدیث")
                                        Text("کدام گزینه سه خصلت حدیث را درست بیان می‌کند؟")
                                        listOf("ثروت، شهرت و قدرت", "توفیق الهی، واعظ درونی و پذیرش نصیحت", "سکوت، تنهایی و کناره‌گیری").forEachIndexed { i,s ->
                                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                                RadioButton(selected == i, onClick = { if(!answered) selected=i })
                                                Text(s)
                                            }
                                        }
                                        Button(onClick = { answered=true }) { Text("بررسی پاسخ") }
                                        if(answered) Text(if(selected==1) "آفرین؛ پاسخ درست است." else "پاسخ درست گزینه دوم است.", color = if(selected==1) Color(0xFF287A42) else Color.Red)
                                    }
                                    "journal" -> {
                                        Heading("دفتر محاسبه نفس")
                                        Text("امروز کجا به یاری خدا نیاز داشتم؟ کدام رفتارم نیازمند اصلاح است؟ از تجربه و نصیحت چه کسی می‌توانم استفاده کنم؟", lineHeight = 27.sp)
                                        OutlinedTextField(note, { note=it; prefs.edit().putString("note",it).apply() }, modifier=Modifier.fillMaxWidth().height(220.dp), label={ Text("یادداشت‌های من") })
                                        Text("یادداشت‌ها به‌صورت محلی ذخیره می‌شوند.", color=Color.Gray, fontSize=12.sp)
                                    }
                                }
                            }
                            Text("سه کلید سعادت • نسخه ۱.۰", modifier=Modifier.fillMaxWidth().padding(10.dp), color=Color.Gray, textAlign=TextAlign.Center, fontSize=11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun Heading(s:String) { Text(s, color=Navy, fontSize=23.sp, fontWeight=FontWeight.Bold) }
@Composable private fun Explain(t:String,b:String) {
    Card(colors=CardDefaults.cardColors(containerColor=Color.White)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(t, color=Navy, fontSize=18.sp, fontWeight=FontWeight.Bold)
            Text(b, fontSize=15.sp, lineHeight=27.sp)
        }
    }
}
