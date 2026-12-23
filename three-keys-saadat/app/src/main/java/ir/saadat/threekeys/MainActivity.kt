package ir.saadat.threekeys

import android.os.Bundle
import android.media.AudioManager
import android.media.ToneGenerator
import android.content.SharedPreferences
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color(0xFF292443)
private val Purple = Color(0xFF6957D8)
private val Teal = Color(0xFF159D91)
private val Coral = Color(0xFFE96D83)
private val Amber = Color(0xFFF0A83C)
private val Blue = Color(0xFF4388CF)
private val Page = Color(0xFFF6F5FC)
private val SoftPurple = Color(0xFFECE9FF)
private val SoftTeal = Color(0xFFE3F5F0)
private val SoftCoral = Color(0xFFFFE9EE)
private val SoftAmber = Color(0xFFFFF2DC)
private val SoftBlue = Color(0xFFE7F1FC)

private object MessengerLinkLauncher {
    lateinit var appContext: android.content.Context
    fun open(url: String) {
        runCatching {
            appContext.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("saadat_local", MODE_PRIVATE)
        MessengerLinkLauncher.appContext = applicationContext
        setContent {
            var page by remember { mutableStateOf("home") }
            var weekNotes by remember { mutableStateOf((0..6).map { prefs.getString("week_note_$it", "") ?: "" }) }
            var missionDone by remember { mutableStateOf(prefs.getBoolean("mission_${currentDateKey()}", false)) }
            var tasks by remember { mutableStateOf((0..2).map { prefs.getBoolean("task_$it", false) }) }
            var week by remember { mutableStateOf((0..6).map { prefs.getBoolean("week_$it", false) }) }
            var completedStories by remember { mutableIntStateOf(prefs.getInt("stories_done", 0)) }
            var completedQuizzes by remember { mutableIntStateOf(prefs.getInt("quizzes_done", 0)) }
            var selectedTab by remember { mutableStateOf("home") }

            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Purple, secondary = Teal, tertiary = Coral,
                    background = Page, surface = Color.White, onPrimary = Color.White,
                    onBackground = Ink, onSurface = Ink
                )
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(Modifier.fillMaxSize(), color = Page) {
                        Column(Modifier.fillMaxSize()) {
                            if (page != "home") {
                                Row(
                                    Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 14.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { page = "home"; selectedTab = "home" }) { Text("خانه") }
                                    Spacer(Modifier.weight(1f))
                                    Text("سه کلید سعادت", color = Purple, fontWeight = FontWeight.Bold)
                                }
                            }
                            Column(
                                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GlobalSearchPanel(prefs = prefs, currentPage = page, onOpen = { target -> page = target; selectedTab = target })
                                when (page) {
                                    "home" -> HomeScreen(
                                        prefs = prefs,
                                        missionDone = missionDone,
                                        progress = (tasks.count { it } + week.count { it } + if (missionDone) 1 else 0),
                                        onOpen = { page = it; selectedTab = it }
                                    )
                                    "hadith" -> HadithScreen()
                                    "detail" -> ExpandedDetailScreen()
                                    "path" -> PathScreen()
                                    "mission" -> MissionScreen(
                                        done = missionDone,
                                        onToggle = {
                                            missionDone = it
                                            prefs.edit().putBoolean("mission_${currentDateKey()}", it).apply()
                                        }
                                    )
                                    "story" -> ExpandedStoryScreen()
                                    "quiz" -> ExpandedQuizHubScreen(
                                        onFocusGame = { page = "focus"; selectedTab = "quiz" },
                                        onCorrect = { completedQuizzes++; prefs.edit().putInt("quizzes_done", completedQuizzes).apply() }
                                    )
                                    "focus" -> FocusGameScreen()
                                    "settings" -> PrayerCitySettingsScreen(prefs)
                                    "appSettings" -> AppSettingsScreen(onOpen = { page = it })
                                    "update" -> UpdateScreen()
                                    "tools" -> TimeToolsScreen()
                                    "contribution" -> ContributionScreen()
                                    "calendar" -> TripleCalendarScreen()
                                    "wisdom" -> DailyWisdomScreen()
                                    "journal" -> JournalScreen(prefs)
                                    "week" -> ExpandedWeekScreen(
                                        checked = week, notes = weekNotes,
                                        onToggle = { i, v -> week = week.toMutableList().also { it[i] = v }; prefs.edit().putBoolean("week_$i", v).apply() },
                                        onNote = { i, v -> weekNotes = weekNotes.toMutableList().also { it[i] = v } },
                                        onSave = { i -> prefs.edit().putString("week_note_$i", weekNotes[i]).apply() }
                                    )
                                    "badges" -> BadgesScreen(
                                        tasksDone = tasks.count { it },
                                        weekDone = week.count { it },
                                        missionDone = missionDone,
                                        stories = completedStories,
                                        quizzes = completedQuizzes
                                    )
                                    "practice" -> PracticeScreen(prefs)
                                    else -> HomeScreen(prefs, missionDone, 0) { page = it }
                                }
                            }
                            if (page == "home") {
                                NavigationBar(containerColor = Color.White) {
                                    NavigationBarItem(selected = selectedTab == "home", onClick = { page = "home"; selectedTab = "home" }, icon = { Text("🏠") }, label = { Text("خانه") })
                                    NavigationBarItem(selected = selectedTab == "path", onClick = { page = "path"; selectedTab = "path" }, icon = { Text("🗝️") }, label = { Text("مسیر من") })
                                    NavigationBarItem(selected = selectedTab == "quiz", onClick = { page = "quiz"; selectedTab = "quiz" }, icon = { Text("🎮") }, label = { Text("بازی‌ها") })
                                    NavigationBarItem(selected = selectedTab == "badges", onClick = { page = "badges"; selectedTab = "badges" }, icon = { Text("🏅") }, label = { Text("نشان‌ها") })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(prefs: SharedPreferences, missionDone: Boolean, progress: Int, onOpen: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("سلام! به دنیای رشد خوش آمدی", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("هر روز یک قدم به سوی انسان بهتر", color = Color(0xFF77718D), fontSize = 12.sp)
                Text("تولیدکننده: جواد مرادی طیولا", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Text("✨", fontSize = 34.sp)
        }
        Card(colors = CardDefaults.cardColors(containerColor = Purple), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("سه کلید سعادت", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Text("با الهام از سخن ارزشمند امام محمدتقی جواد علیه‌السلام", color = Color(0xFFF1EDFF), fontSize = 12.sp)
                Text("توفیق الهی  •  واعظ درونی  •  پذیرش نصیحت", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("مسیر رشد تو", color = Color.White, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    Text("$progress فعالیت ثبت‌شده", color = Color.White, fontSize = 11.sp)
                }
                LinearProgressIndicator(
                    progress = { (progress.coerceAtMost(13) / 13f) },
                    modifier = Modifier.fillMaxWidth().height(7.dp),
                    color = Color(0xFFFFD166),
                    trackColor = Color(0xFF8879E0)
                )
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = if (missionDone) SoftTeal else SoftAmber), shape = RoundedCornerShape(20.dp), onClick = { onOpen("mission") }) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (missionDone) "✅" else "🎯", fontSize = 32.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (missionDone) "مأموریت امروز انجام شد" else "مأموریت امروز", color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("امروز به یک نصیحت خوب با دقت گوش بده و درباره‌اش فکر کن.", color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                }
                Text("‹", color = Purple, fontSize = 25.sp)
            }
        }
        Text("دنیای سه کلید", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("📖", "حدیث و حکمت", "متن و ترجمه", SoftBlue, Modifier.weight(1f)) { onOpen("hadith") }
            FeatureCard("📚", "توضیح حدیث", "شرح و بررسی سه خصلت", SoftTeal, Modifier.weight(1f)) { onOpen("detail") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("🎮", "بازی و آزمون", "یادگیری با تعامل", SoftCoral, Modifier.weight(1f)) { onOpen("quiz") }
            FeatureCard("📚", "داستان‌های کوتاه", "حکایت‌های متنوع و آموزنده", SoftAmber, Modifier.weight(1f)) { onOpen("story") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("✍️", "دفتر رشد", "یادداشت خصوصی", SoftPurple, Modifier.weight(1f)) { onOpen("journal") }
            FeatureCard("🌱", "چالش هفت‌روزه", "قدم‌های کوچک", SoftTeal, Modifier.weight(1f)) { onOpen("week") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("🏅", "نشان‌های من", "دستاوردهای مثبت", SoftAmber, Modifier.weight(1f)) { onOpen("badges") }
            FeatureCard("☀️", "تمرین روزانه", "سه گام ساده", SoftBlue, Modifier.weight(1f)) { onOpen("practice") }
        }
        FeatureCard("⚙️", "تنظیمات شهر و اوقات شرعی", "انتخاب شهر و مشاهده زمان نمازها", SoftPurple, Modifier.fillMaxWidth()) { onOpen("settings") }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("⚙️", "تنظیمات برنامه", "اطلاعات و تنظیمات", SoftPurple, Modifier.weight(1f)) { onOpen("appSettings") }
            FeatureCard("🔄", "بروزرسانی برنامه", "دریافت نسخهٔ تازه", SoftBlue, Modifier.weight(1f)) { onOpen("update") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("📅", "تقویم سه‌گانه", "شمسی، میلادی و قمری", SoftAmber, Modifier.weight(1f)) { onOpen("calendar") }
            FeatureCard("📜", "حکمت روز", "حدیث و منبع", SoftTeal, Modifier.weight(1f)) { onOpen("wisdom") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("⏱️", "کرنومتر و تایمر", "ابزار مدیریت زمان", SoftBlue, Modifier.weight(1f)) { onOpen("tools") }
            FeatureCard("🤝", "مشارکت مردمی", "حمایت از تولید محتوای فرهنگی", SoftTeal, Modifier.weight(1f)) { onOpen("contribution") }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("📚 کتاب‌هایتان منتظر مانده‌اند؟", color = Purple, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Text("صفحه را می‌خوانید و آخرش یادتان نیست چه خواندید؟ اسم‌ها و نکته‌ها زود از ذهنتان می‌پرند؟", color = Ink, fontSize = 14.sp, lineHeight = 23.sp)
                Divider(color = SoftPurple)
                Text("🚀 دورهٔ تندخوانی و تقویت حافظه", color = Purple, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Text("هوشمندتر بخوانید، بهتر به خاطر بسپارید!", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("«چشم بخواند و ذهن بفهمد»", color = Purple, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Text("✅ افزایش سرعت مطالعه همراه با توجه به درک مطلب\n✅ تکنیک‌های کاربردی حافظه: قصر ذهن، تصویرسازی و مرور فاصله‌دار\n✅ تمرین تمرکز و خلاصه‌برداری\n✅ سنجش سرعت و درک مطلب در ابتدا و پایان دوره", color = Ink, fontSize = 13.sp, lineHeight = 22.sp)
                Text("🎯 مناسب دانش‌آموزان، دانشجویان، داوطلبان آزمون، کارمندان و علاقه‌مندان به کتاب و دانش", color = Ink, fontSize = 13.sp, lineHeight = 22.sp)
                Text("🎁 جلسهٔ اول رایگان  |  ظرفیت محدود", color = Purple, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Divider(color = SoftPurple)
                Text("📞 ثبت‌نام و تماس: ۰۹۳۵۴۱۷۴۹۳۷", color = Purple, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Text("ارسال پیام در پیام‌رسان بله: @Yafatematozzahraeshfaeelana", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { MessengerLinkLauncher.open("https://ble.ir/Yafatematozzahraeshfaeelana") })
                Text("ارسال پیام در پیام‌رسان ایتا: @Yafatematozzahraeshfaeelana", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { MessengerLinkLauncher.open("https://eitaa.com/Yafatematozzahraeshfaeelana") })
            }
        }
        Text("«مؤمن به سه خصلت نیاز دارد...»", color = Purple, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
    }
}

@Composable
private fun FeatureCard(emoji: String, title: String, subtitle: String, tint: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier = modifier, onClick = onClick, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.fillMaxWidth().background(tint.copy(alpha = 0.35f)).padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(emoji, fontSize = 27.sp)
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = Color(0xFF77718D), fontSize = 10.sp)
        }
    }
}

@Composable
private fun PageTitle(title: String, subtitle: String = "") {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = Purple, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
        if (subtitle.isNotBlank()) Text(subtitle, color = Color(0xFF77718D), fontSize = 12.sp, lineHeight = 19.sp)
    }
}

@Composable
private fun InfoCard(title: String, body: String, tint: Color = Color.White, emoji: String = "💡") {
    Card(colors = CardDefaults.cardColors(containerColor = tint), shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("$emoji  $title", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(body, color = Ink, fontSize = 13.sp, lineHeight = 23.sp)
        }
    }
}

@Composable
private fun HadithScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("حدیث و حکمت", "سخنی کوتاه با سه پیام بزرگ برای زندگی")
        Card(colors = CardDefaults.cardColors(containerColor = Purple), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("قالَ الإمامُ مُحَمَّدُ بنُ عَلِیٍّ الجَوادُ علیه‌السلام", color = Color(0xFFE8E2FF), fontSize = 13.sp)
                Text("المُؤمِنُ یَحتاجُ إلی ثَلاثِ خِصالٍ: تَوْفیقٍ مِنَ اللهِ عَزَّ وَجَلَّ، وَواعِظٍ مِنْ نَفْسِهِ، وَقَبولٍ مِمَّنْ یَنْصَحُهُ.", color = Color.White, fontSize = 19.sp, lineHeight = 34.sp, textAlign = TextAlign.Center)
                Divider(color = Color(0xFF9C91E9))
                Text("مؤمن به سه خصلت نیاز دارد: توفیق از جانب خداوند، واعظی از درون خود و پذیرش نصیحت کسی که او را راهنمایی می‌کند.", color = Color.White, fontSize = 14.sp, lineHeight = 26.sp)
            }
        }
        InfoCard("منبع حدیث", "بحارالأنوار، جلد ۷۲، صفحه ۶۵، حدیث ۳. متن و نشانی منبع همان ارجاع ثبت‌شده در نسخه پیشین برنامه است.", SoftBlue, "📚")
        InfoCard("پیام اصلی", "زندگی خوب تنها با دانستن خوبی‌ها ساخته نمی‌شود؛ باید از خدا یاری خواست، خود را بررسی کرد و حقیقت را از زبان خیرخواهان پذیرفت.", SoftTeal, "🌱")
        InfoCard("سه رابطه مهم", "با خدا: دعا و تلاش. با خود: خودشناسی و اصلاح. با دیگران: شنیدن سخن درست و احترام به خیرخواهی.", SoftAmber, "🔑")
    }
}

@Composable
private fun DetailScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("توضیح حدیث", "سه خصلت در کنار هم، الگویی برای رشد ایمانی و اخلاقی")
        InfoCard("۱. توفیق الهی؛ یاری خواستن و حرکت کردن", "توفیق الهی یعنی از خدا برای پیمودن راه درست یاری بخواهیم و خود نیز از فرصت‌ها درست استفاده کنیم. دعا جای تلاش را نمی‌گیرد؛ به تلاش جهت، امید و معنا می‌دهد. کسی که می‌خواهد راستگوتر باشد، هم از خدا کمک می‌خواهد و هم در موقعیت‌های واقعی راستگویی را تمرین می‌کند.", SoftBlue, "🤲")
        InfoCard("نمونه‌های روزمره", "پیش از شروع درس یا کار نیت خوب داشته باشیم؛ برای تصمیم دشوار دعا کنیم؛ از تنبلی فاصله بگیریم؛ و فرصت کمک به دیگران را غنیمت بشماریم.", Color.White, "🌱")
        InfoCard("۲. واعظ درونی؛ وجدان بیدار و محاسبه نفس", "واعظ درونی انسان را به انصاف، مسئولیت‌پذیری و اصلاح دعوت می‌کند. این صدا نباید به سرزنش و ناامیدی تبدیل شود. هدف آن دیدن واقعیت، پذیرفتن سهم خود و پیدا کردن راه جبران است.", SoftTeal, "🪞")
        InfoCard("چگونه آن را تقویت کنیم؟", "هر شب بپرسیم: کجا درست عمل کردم؟ کجا می‌توانستم بهتر باشم؟ فردا چه قدم کوچکی برمی‌دارم؟ درباره رفتارمان داوری کنیم، نه درباره ارزش وجودی خودمان.", Color.White, "🧭")
        InfoCard("۳. پذیرش نصیحت؛ فروتنی همراه با خرد", "پذیرش نصیحت یعنی سخن خیرخواهانه را بشنویم و پیش از پاسخ، بررسی کنیم. هر سخنی درست نیست؛ پس باید دلیل و محتوای حرف را سنجید. اگر نکته‌ای درست بود، حتی اگر شنیدنش دشوار باشد، آن را بپذیریم.", SoftCoral, "👂")
        InfoCard("راهکار عملی", "حرف طرف مقابل را قطع نکنیم؛ برای روشن شدن موضوع سؤال بپرسیم؛ درباره دلیل او فکر کنیم؛ و اگر حق با او بود، محترمانه اصلاح کنیم.", Color.White, "💬")
        InfoCard("پیوند سه کلید", "توفیق الهی به حرکت ما برکت می‌دهد؛ واعظ درونی مسیرمان را بررسی می‌کند؛ و نصیحت خیرخواهان زاویه دید تازه‌ای می‌دهد. این سه خصلت در کنار هم راه رشد پیوسته را می‌سازند.", SoftAmber, "🔑")
    }
}

@Composable
private fun PathScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("مسیر سه کلید", "سه مهارت که در کنار هم مسیر رشد را می‌سازند")
        InfoCard("کلید اول: توفیق الهی", "برای کار خوب از خدا کمک بخواه؛ سپس قدم عملی بردار. توکل به معنای کنار گذاشتن تلاش و برنامه‌ریزی نیست.", SoftBlue, "🤲")
        InfoCard("تمرین کلید اول", "پیش از شروع یک کار ارزشمند، نیتت را روشن کن، دعا کن و اولین قدم ممکن را انجام بده.", Color.White, "✨")
        InfoCard("کلید دوم: واعظ درونی", "هر روز با مهربانی و صداقت رفتار خود را مرور کن. اگر اشتباهی دیدی، به‌جای سرزنش خود، راه جبران را پیدا کن.", SoftTeal, "🪞")
        InfoCard("تمرین کلید دوم", "پیش از خواب از خودت بپرس: امروز چه کار خوبی انجام دادم؟ چه چیزی را می‌توانم بهتر کنم؟", Color.White, "🌿")
        InfoCard("کلید سوم: پذیرش نصیحت", "به سخن خیرخواهانه گوش بده، درباره درستی آن فکر کن و اگر درست بود بپذیر. پذیرش نصیحت به معنای قبول هر حرفی بدون بررسی نیست.", SoftCoral, "👂")
        InfoCard("تمرین کلید سوم", "وقتی کسی دیدگاه متفاوتی دارد، ابتدا حرفش را کامل بشنو؛ سپس محترمانه سؤال کن و منصفانه تصمیم بگیر.", Color.White, "💬")
    }
}

@Composable
private fun MissionScreen(done: Boolean, onToggle: (Boolean) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("مأموریت امروز", "یک کار کوچک، فرصتی برای تمرین یک خصلت بزرگ")
        InfoCard("مأموریت امروز", "امروز به یک نصیحت خوب با دقت گوش بده. پیش از پاسخ دادن، کمی فکر کن و اگر نکته درستی در آن بود، برای به‌کاربستن آن تصمیم بگیر.", SoftAmber, "🎯")
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = done, onCheckedChange = onToggle)
                    Text("این مأموریت را انجام دادم.", fontWeight = FontWeight.Bold, color = Ink)
                }
                Text(if (done) "آفرین! این تجربه را در ذهن نگه دار و در زندگی به کار ببر." else "وقتی انجامش دادی، اینجا علامت بزن. عجله‌ای نیست.", color = Color(0xFF77718D), fontSize = 12.sp)
            }
        }
        InfoCard("برای فکر کردن", "آیا شنیدن این نصیحت آسان بود؟ چه چیزی از آن آموختم؟ آیا لازم است درباره‌اش بیشتر تحقیق کنم؟", SoftPurple, "🧠")
    }
}


@Composable
private fun StoryScreen() {
    val stories = listOf(
        "فرصت دوباره" to "دانش‌آموزی در امتحان نتیجه دلخواهش را نگرفت. به‌جای مقصر دانستن دیگران، از معلم راهنمایی خواست و برنامه مطالعه‌اش را اصلاح کرد. پیام: پذیرش راهنمایی و بررسی سهم خود، آغاز پیشرفت است.",
        "بذر کوچک" to "کشاورزی هر روز دانه‌ای می‌کاشت و از خدا باران می‌خواست. او می‌دانست دعا ارزشمند است، اما زمین را هم آماده می‌کرد و از رسیدگی دست نمی‌کشید. پیام: توکل با تلاش همراه است.",
        "آینه مهربان" to "پسری فهمید هنگام خستگی با خواهرش تند صحبت می‌کند. شب رفتارش را مرور کرد، عذرخواهی کرد و تصمیم گرفت هنگام عصبانیت مکث کند. پیام: واعظ درونی ما را به جبران دعوت می‌کند، نه ناامیدی.",
        "حرف دوست" to "دوستی با احترام گفت شوخی همکلاسی‌اش ممکن است دیگری را ناراحت کند. او ابتدا تعجب کرد، اما بعد فکر کرد و شوخی‌هایش را مهربانانه‌تر کرد. پیام: نصیحت خیرخواهانه را بشنویم و بسنجیم.",
        "چراغ راه" to "دختری برای انتخاب یک فعالیت گروهی مردد بود. دعا کرد، از تجربه خانواده کمک گرفت و سپس با بررسی توانایی‌ها و زمانش انتخاب کرد. پیام: دعا، مشورت و تصمیم سنجیده کنار هم‌اند.",
        "یک قدم بهتر" to "مردی هر شب می‌پرسید: امروز چه چیزی را می‌توانستم بهتر انجام دهم؟ پاسخ را می‌نوشت و روز بعد یک تغییر کوچک را تمرین می‌کرد. پیام: خودارزیابی پیوسته به رشد کمک می‌کند.",
        "شنونده خردمند" to "در جلسه‌ای، همکار جوانی پیشنهادی متفاوت داد. مسئول گروه به‌جای رد فوری، دلیلش را شنید و فهمید پیشنهاد کار را بهتر می‌کند. پیام: دلیل سخن را بررسی کنیم، نه فقط جایگاه گوینده را.",
        "سپاس و کوشش" to "دانشجویی پس از موفقیت از خدا سپاسگزاری کرد و سهم استادان و خانواده‌اش را هم دید. سپس دانسته‌هایش را برای کمک به دیگران به کار برد. پیام: شکر توفیق با استفاده درست از آن کامل می‌شود."
    )
    var index by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("داستان‌های کوتاه", "حکایت‌های گوناگون درباره سه کلید سعادت")
        Text("داستان ${index + 1} از ${stories.size}", color = Purple, fontWeight = FontWeight.Bold)
        InfoCard(stories[index].first, stories[index].second, SoftBlue, "📖")
        OutlinedButton(onClick = { index = (index - 1 + stories.size) % stories.size }, modifier = Modifier.fillMaxWidth()) { Text("داستان قبلی") }
        Button(onClick = { index = (index + 1) % stories.size }, modifier = Modifier.fillMaxWidth()) { Text("داستان بعدی") }
    }
}

@Composable
private fun QuizScreen(onFocusGame: () -> Unit, onCorrect: () -> Unit) {
    data class Q(val text: String, val options: List<String>, val answer: Int, val why: String)
    val qs = listOf(
        Q("طبق حدیث، مؤمن به کدام سه خصلت نیاز دارد؟", listOf("ثروت، شهرت و قدرت", "توفیق الهی، واعظ درونی و پذیرش نصیحت", "سکوت و کناره‌گیری", "سرعت و رقابت"), 1, "این سه خصلت محور اصلی حدیث هستند."),
        Q("توفیق‌خواهی با کدام رفتار همراه است؟", listOf("کنار گذاشتن تلاش", "انتظار بدون برنامه", "دعا همراه با اقدام", "سرزنش دیگران"), 2, "دعا و توکل با تلاش مسئولانه همراه‌اند."),
        Q("واعظ درونی چه کمکی می‌کند؟", listOf("توجیه اشتباه", "مرور رفتار و پیدا کردن راه اصلاح", "مقایسه با دیگران", "ناامیدی"), 1, "خودارزیابی باید به جبران و اصلاح برسد."),
        Q("در برابر نصیحت خیرخواهانه چه کنیم؟", listOf("فوراً رد کنیم", "بدون بررسی بپذیریم", "گوش دهیم و درستی آن را بسنجیم", "بحث را ترک کنیم"), 2, "پذیرش خردمندانه یعنی شنیدن و بررسی کردن."),
        Q("اگر اشتباه کردیم، چه بهتر است؟", listOf("پنهانش کنیم", "خود را سرزنش کنیم", "بپذیریم و جبران کنیم", "دیگران را مقصر بدانیم"), 2, "اشتباه فرصتی برای یادگیری و جبران است."),
        Q("آیا هر نصیحتی را باید بی‌فکر پذیرفت؟", listOf("بله", "نه؛ باید دلیلش را سنجید", "فقط از دوستان", "فقط از بزرگ‌ترها"), 1, "احترام به نصیحت با بررسی عقلانی همراه است."),
        Q("کدام نمونه به واعظ درونی نزدیک‌تر است؟", listOf("نادیده گرفتن حق دیگران", "مرور رفتار و تصمیم برای بهتر شدن", "توجیه اشتباه", "مقایسه دائمی"), 1, "وجدان بیدار ما را به اصلاح رفتار دعوت می‌کند."),
        Q("سه خصلت حدیث چه نسبتی دارند؟", listOf("جدا از هم‌اند", "در کنار هم مسیر رشد را کامل‌تر می‌کنند", "جایگزین تلاش‌اند", "فقط برای سختی‌اند"), 1, "این سه خصلت یکدیگر را تکمیل می‌کنند.")
    )
    var i by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var checked by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    val q = qs[i]
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("بازی و آزمون", "هشت پرسش متنوع برای مرور آموخته‌ها")
        Text("پرسش ${i + 1} از ${qs.size}  •  امتیاز: $score", color = Purple, fontWeight = FontWeight.Bold)
        InfoCard("پرسش", q.text, SoftPurple, "❔")
        q.options.forEachIndexed { n, opt ->
            Card(onClick = { if (!checked) selected = n }, colors = CardDefaults.cardColors(containerColor = if (selected == n) SoftBlue else Color.White), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected == n, onClick = { if (!checked) selected = n }, enabled = !checked)
                    Text(opt, color = Ink, fontSize = 13.sp)
                }
            }
        }
        if (!checked) Button(onClick = { if (selected >= 0) { checked = true; if (selected == q.answer) { score++; onCorrect() } } }, enabled = selected >= 0, modifier = Modifier.fillMaxWidth()) { Text("ثبت پاسخ") }
        else {
            InfoCard(if (selected == q.answer) "پاسخ درست است" else "پاسخ صحیح", q.why, if (selected == q.answer) SoftTeal else SoftAmber, "💡")
            Button(onClick = { if (i == qs.lastIndex) { i = 0; score = 0 } else i++; selected = -1; checked = false }, modifier = Modifier.fillMaxWidth()) { Text(if (i == qs.lastIndex) "شروع دور تازه" else "پرسش بعدی") }
        }
        OutlinedButton(onClick = onFocusGame, modifier = Modifier.fillMaxWidth()) { Text("🎯 بازی تمرکز دیداری") }
    }
}

private fun gregorianJdn(y: Int, m: Int, d: Int): Int {
    val a = (14 - m) / 12
    val yy = y + 4800 - a
    val mm = m + 12 * a - 3
    return d + (153 * mm + 2) / 5 + 365 * yy + yy / 4 - yy / 100 + yy / 400 - 32045
}

private fun jalaliDate(y: Int, m: Int, d: Int): String {
    val gdm = intArrayOf(0,31,59,90,120,151,181,212,243,273,304,334)
    val gy2 = if (m > 2) y + 1 else y
    var days = 355666 + 365 * y + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 + d + gdm[m - 1]
    var jy = -1595 + 33 * (days / 12053)
    days %= 12053
    jy += 4 * (days / 1461); days %= 1461
    if (days > 365) { jy += (days - 1) / 365; days = (days - 1) % 365 }
    val jm = if (days < 186) 1 + days / 31 else 7 + (days - 186) / 30
    val jd = if (days < 186) 1 + days % 31 else 1 + (days - 186) % 30
    val names = listOf("", "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور", "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند")
    return "$jd ${names[jm]} $jy"
}

private fun islamicCivilDate(y: Int, m: Int, d: Int): String {
    val jd = gregorianJdn(y, m, d)
    var l = jd - 1948440 + 10632
    val n = (l - 1) / 10631
    l = l - 10631 * n + 354
    val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
    l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
    val month = (24 * l) / 709
    val day = l - (709 * month) / 24
    val year = 30 * n + j - 30
    val names = listOf("", "محرم", "صفر", "ربیع‌الاول", "ربیع‌الثانی", "جمادی‌الاول", "جمادی‌الثانی", "رجب", "شعبان", "رمضان", "شوال", "ذی‌القعده", "ذی‌الحجه")
    return "$day ${names[month]} $year"
}

@Composable
private fun TripleCalendarScreen() {
    val today = remember { java.util.Calendar.getInstance() }
    val y = today.get(java.util.Calendar.YEAR)
    val m = today.get(java.util.Calendar.MONTH) + 1
    val d = today.get(java.util.Calendar.DAY_OF_MONTH)
    val gregorian = remember { SimpleDateFormat("d MMMM yyyy", Locale("fa")).format(today.time) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("تقویم سه‌گانه", "تاریخ امروز در سه گاه‌شمار؛ تاریخ قمری این بخش محاسباتی و تقریبی است.")
        InfoCard("تاریخ شمسی", jalaliDate(y, m, d), SoftTeal, "🌱")
        InfoCard("تاریخ میلادی", gregorian, SoftBlue, "🌍")
        InfoCard("تاریخ قمری محاسباتی", islamicCivilDate(y, m, d), SoftAmber, "🌙")
        InfoCard("توضیح مهم", "تاریخ قمری نمایش‌داده‌شده بر پایه تقویم حسابی است و ممکن است با تقویم رسمی محل زندگی یا رؤیت هلال یک روز تفاوت داشته باشد. برای مناسبت‌های شرعی، تقویم معتبر محلی را ملاک قرار بده.", SoftPurple, "ℹ️")
        Text("مناسبت‌های ملی و تاریخی", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "۱ فروردین  •  نوروز و آغاز سال نو",
                    "۱۲ فروردین  •  روز جمهوری اسلامی ایران",
                    "۱۳ فروردین  •  روز طبیعت",
                    "۱۴ خرداد  •  سالگرد رحلت امام خمینی (ره)",
                    "۲۲ بهمن  •  سالروز پیروزی انقلاب اسلامی",
                    "۲۹ اسفند  •  روز ملی شدن صنعت نفت"
                ).forEach { Text("•  $it", color = Ink, fontSize = 13.sp) }
            }
        }
        Text("مناسبت‌های مذهبی قمری", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = SoftAmber), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "۹ ذی‌الحجه  •  روز عرفه",
                    "۱۰ ذی‌الحجه  •  عید قربان",
                    "۱۸ ذی‌الحجه  •  عید غدیر خم",
                    "۱ محرم  •  آغاز سال قمری",
                    "۱۰ محرم  •  عاشورای حسینی",
                    "۲۰ صفر  •  اربعین حسینی",
                    "۱۷ ربیع‌الاول  •  ولادت پیامبر اکرم (ص)",
                    "۲۷ رجب  •  عید مبعث",
                    "۱۵ شعبان  •  ولادت امام مهدی (عج)",
                    "۱۹، ۲۱ و ۲۳ رمضان  •  شب‌های قدر",
                    "۱ شوال  •  عید سعید فطر"
                ).forEach { Text("•  $it", color = Ink, fontSize = 13.sp) }
            }
        }
        Text("یادآوری: تاریخ مناسبت‌های قمری در تقویم حسابی تقریبی است و ممکن است با تقویم رسمی یک روز اختلاف داشته باشد.", color = Color(0xFF77718D), fontSize = 11.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun DailyWisdomScreen() {
    // فقط روایت‌هایی در این فهرست قرار می‌گیرند که برای مضمون آن‌ها
    // شاهد قابل ارجاع در منابع حدیثی شیعه و اهل‌سنت ثبت شده باشد.
    val items = listOf(
        Triple(
            "إِنَّ الرِّفْقَ لَا يَكُونُ فِي شَيْءٍ إِلَّا زَانَهُ، وَلَا يُنْزَعُ مِنْ شَيْءٍ إِلَّا شَانَهُ",
            "مدارا و نرم‌خویی در هر کاری باشد، آن را زیبا می‌کند و از هر کاری برداشته شود، آن را ناپسند می‌سازد.",
            Pair(
                "منابع شیعه: الکافی، ج ۲، کتاب ایمان و کفر، باب الرفق، ح ۶؛ نیز وسائل الشیعة، ج ۱۲، باب استحباب الرفق.",
                "منابع اهل‌سنت: صحیح مسلم، کتاب البر والصلة والآداب، باب فضل الرفق، ح ۲۵۹۴؛ سنن ابی‌داود، ح ۲۴۷۸."
            )
        ),
        Triple(
            "إِنَّ اللهَ رَفِيقٌ يُحِبُّ الرِّفْقَ",
            "خداوند اهل مدارا و مهربانی است و مدارا را دوست دارد.",
            Pair(
                "منابع شیعه: الکافی، ج ۲، کتاب ایمان و کفر، باب الرفق، ح ۳؛ در این نقل از امام صادق علیه‌السلام روایت شده است.",
                "منابع اهل‌سنت: صحیح مسلم، کتاب البر والصلة والآداب، باب فضل الرفق، ح ۲۵۹۳؛ صحیح بخاری، ح ۶۹۲۷، با ادامه و سیاق متفاوت."
            )
        )
    )
    val dayIndex = remember { (java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR) - 1) % items.size }
    val item = items[dayIndex]
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("حکمت روز", "روایت‌هایی با شاهد و نشانی منبع در میراث حدیثی شیعه و اهل‌سنت.")
        Card(colors = CardDefaults.cardColors(containerColor = SoftPurple), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("روایت امروز", color = Purple, fontWeight = FontWeight.Bold)
                Text(item.first, color = Ink, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Divider(color = Purple.copy(alpha = 0.25f))
                Text(item.second, color = Ink, fontSize = 17.sp, lineHeight = 29.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
        InfoCard("منبع در منابع شیعه", item.third.first, SoftBlue, "📚")
        InfoCard("منبع در منابع اهل‌سنت", item.third.second, SoftTeal, "📚")
        Text("توجه: ثبت روایت در دو سنت حدیثی لزوماً به معنای یکسان‌بودن همه الفاظ، راویان یا ارزیابی سند آن نیست؛ در موارد اختلاف، تفاوت نقل و انتساب جداگانه رعایت شده است.", color = Color(0xFF77718D), fontSize = 12.sp, lineHeight = 21.sp)
    }
}

@Composable
private fun TimeToolsScreen() {
    var mode by remember { mutableStateOf("stopwatch") }
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableStateOf(0L) }
    var timerMinutes by remember { mutableIntStateOf(5) }
    var remaining by remember { mutableStateOf(300L) }
    val alarmTone = remember { ToneGenerator(AudioManager.STREAM_ALARM, 100) }
    DisposableEffect(alarmTone) { onDispose { alarmTone.release() } }
    LaunchedEffect(running, mode) {
        while (running) {
            kotlinx.coroutines.delay(if (mode == "stopwatch") 100L else 1000L)
            if (mode == "stopwatch") elapsed += 100L
            else if (remaining > 1L) remaining -= 1L
            else {
                remaining = 0L
                running = false
                alarmTone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 2500)
            }
        }
    }
    fun clock(ms: Long): String {
        val total = ms.coerceAtLeast(0L)
        val hours = total / 3600000L
        val minutes = (total / 60000L) % 60L
        val seconds = (total / 1000L) % 60L
        val tenths = (total / 100L) % 10L
        return if (mode == "stopwatch") String.format(Locale.US, "%02d:%02d:%02d.%d", hours, minutes, seconds, tenths)
        else String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("کرنومتر و تایمر", "برای مدیریت زمان مطالعه، تمرین و استراحت.")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = mode == "stopwatch", onClick = { running = false; mode = "stopwatch" }, label = { Text("کرنومتر") })
            FilterChip(selected = mode == "timer", onClick = { running = false; mode = "timer"; remaining = timerMinutes * 60L }, label = { Text("تایمر") })
        }
        Card(colors = CardDefaults.cardColors(containerColor = SoftPurple), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (mode == "stopwatch") "زمان سپری‌شده" else "زمان باقی‌مانده", color = Ink, fontWeight = FontWeight.Bold)
                Text(clock(if (mode == "stopwatch") elapsed else remaining * 1000L), color = Purple, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                if (mode == "timer" && remaining == 0L) Text("زمان به پایان رسید.", color = Coral, fontWeight = FontWeight.Bold)
            }
        }
        if (mode == "timer") {
            Text("مدت تایمر", color = Ink, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1, 5, 10, 15, 25).forEach { mins ->
                    FilterChip(selected = timerMinutes == mins, onClick = { if (!running) { timerMinutes = mins; remaining = mins * 60L } }, label = { Text("$mins دقیقه") })
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { if (!running) { if (mode == "timer" && remaining == 0L) remaining = timerMinutes * 60L; running = true } }, enabled = !running, modifier = Modifier.weight(1f)) { Text("شروع") }
            OutlinedButton(onClick = { running = false }, enabled = running, modifier = Modifier.weight(1f)) { Text("توقف") }
            OutlinedButton(onClick = { running = false; if (mode == "stopwatch") elapsed = 0L else remaining = timerMinutes * 60L }, modifier = Modifier.weight(1f)) { Text("بازنشانی") }
        }
    }
}

@Composable
private fun ContributionScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("مشارکت مردمی", "برای پشتیبانی از ادامه فعالیت‌ها و تولید برنامه‌های فرهنگی، در صورت تمایل می‌توانی از راه زیر مشارکت کنی.")
        Card(colors = CardDefaults.cardColors(containerColor = SoftTeal), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("اطلاعات کارت", color = Ink, fontWeight = FontWeight.Bold)
                Text("۶۲۱۹۸۶۱۸۳۱۷۱۲۲۱۰", color = Purple, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text("به نام: جواد مرادی", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Button(onClick = {
                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("شماره کارت مشارکت", "6219861831712210"))
                    android.widget.Toast.makeText(context, "شماره کارت کپی شد.", android.widget.Toast.LENGTH_SHORT).show()
                }, modifier = Modifier.fillMaxWidth()) { Text("کپی شماره کارت") }
            }
        }
        Text("مشارکت کاملاً اختیاری است. پیش از هر واریز، مشخصات گیرنده را در برنامه بانکی خود بررسی کن. این برنامه هیچ پرداختی را خودکار انجام نمی‌دهد.", color = Color(0xFF77718D), fontSize = 12.sp, lineHeight = 21.sp)
    }
}

@Composable
private fun FocusGameScreen() {
    val symbols = listOf("●", "◆", "▲", "■", "★", "♥")
    var target by remember { mutableStateOf("★") }
    var tiles by remember { mutableStateOf(List(16) { symbols.random() }) }
    var score by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("مدت بازی را انتخاب کن و شروع کن.") }
    var selectedDuration by remember { mutableIntStateOf(60) }
    var remainingSeconds by remember { mutableIntStateOf(60) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running, remainingSeconds) {
        if (running && remainingSeconds > 0) {
            kotlinx.coroutines.delay(1000)
            remainingSeconds -= 1
        } else if (running && remainingSeconds == 0) {
            running = false
            message = "زمان بازی تمام شد؛ امتیاز نهایی تو $score است."
        }
    }
    fun next() {
        target = symbols.random()
        val items = MutableList(16) { symbols.filter { it != target }.random() }
        items[(0..15).random()] = target
        tiles = items.shuffled()
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("بازی تمرکز دیداری", "نماد هدف را از میان شکل‌های مشابه پیدا کن؛ زمان بازی را خودت تعیین کن.")
        Text("مدت بازی", color = Ink, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf(30, 60, 90, 120).forEach { seconds ->
                FilterChip(
                    selected = selectedDuration == seconds,
                    onClick = { if (!running) { selectedDuration = seconds; remainingSeconds = seconds } },
                    label = { Text(if (seconds < 60) "$seconds ثانیه" else "${seconds / 60} دقیقه") }
                )
            }
        }
        InfoCard("زمان باقی‌مانده: $remainingSeconds ثانیه", "نماد هدف را پیدا کن. با پایان زمان، بازی متوقف می‌شود.", SoftAmber, "⏱️")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { if (!running) { remainingSeconds = selectedDuration; score = 0; next(); running = true; message = "بازی شروع شد؛ با دقت ادامه بده." } }, modifier = Modifier.weight(1f), enabled = !running) { Text("شروع بازی") }
            OutlinedButton(onClick = { running = false; remainingSeconds = selectedDuration; score = 0; next(); message = "بازی از نو آماده است." }, modifier = Modifier.weight(1f)) { Text("شروع دوباره") }
        }
        InfoCard("نماد هدف: $target", "فقط روی شکلی بزن که با نماد هدف یکسان است.", SoftAmber, "🎯")
        Text("امتیاز: $score", color = Purple, fontWeight = FontWeight.Bold)
        tiles.chunked(4).forEach { rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                rowItems.forEach { symbol ->
                    Card(modifier = Modifier.weight(1f), onClick = { if (running) { if (symbol == target) { score++; next() } else message = "این شکل هدف نبود؛ دوباره دقت کن." } }, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(13.dp)) {
                        Box(Modifier.fillMaxWidth().height(62.dp), contentAlignment = Alignment.Center) { Text(symbol, color = Purple, fontSize = 27.sp) }
                    }
                }
            }
        }
        Text(message, color = Teal, fontWeight = FontWeight.Bold)
    }
}


private fun normalizePersianSearch(value: String): String =
    value.lowercase(Locale.ROOT)
        .replace('ي', 'ی').replace('ى', 'ی').replace('ك', 'ک')
        .replace("\u200c", " ").trim()

private data class GlobalSearchResult(val page: String, val title: String, val address: String, val count: Int, val excerpt: String)

@Composable
private fun GlobalSearchPanel(prefs: SharedPreferences, currentPage: String, onOpen: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    val sections = listOf(
        Triple("home", "صفحه اصلی", "سه کلید سعادت توفیق الهی واعظ درونی پذیرش نصیحت تولیدکننده"),
        Triple("hadith", "حدیث و حکمت", "مؤمن يحتاج إلى ثلاث خصال توفیق من الله واعظ من نفسه قبول ممن ينصحه ترجمه حدیث امام محمدتقی جواد"),
        Triple("detail", "توضیح حدیث", "شرح مفصل توفیق الهی واعظ درونی پذیرش نصیحت ایمان عمل اخلاق"),
        Triple("path", "مسیر من", "مسیر رشد خودسازی هدف تمرین پیشرفت"),
        Triple("mission", "مأموریت امروز", "نصیحت گوش دادن فکر کردن انجام مأموریت"),
        Triple("story", "داستان‌های کوتاه", "داستان حکایت آموزنده توفیق نصیحت"),
        Triple("quiz", "بازی و آزمون", "بازی آزمون پرسش پاسخ تمرکز حافظه ذهن"),
        Triple("focus", "بازی تمرکز", "تمرکز زمان بازی ذهن"),
        Triple("calendar", "تقویم سه‌گانه", "تقویم شمسی میلادی قمری مناسبت نوروز عاشورا غدیر عید فطر"),
        Triple("wisdom", "حکمت روز", "حدیث روایت منبع مدارا رفق اخلاق"),
        Triple("tools", "کرنومتر و تایمر", "زمان سنج کرنومتر تایمر آلارم"),
        Triple("contribution", "مشارکت مردمی", "مشارکت حمایت فرهنگی"),
        Triple("journal", "دفتر اندیشه‌ها", "یادداشت روزانه تاریخ شمسی ذخیره ویرایش حذف قفل"),
        Triple("week", "چالش هفت‌روزه", "چالش هفت روز تمرین شکرگزاری توکل محاسبه نفس"),
        Triple("badges", "نشان‌های من", "نشان دستاورد پیشرفت"),
        Triple("practice", "تمرین روزانه", "تمرین روزانه افزودن ویرایش ذخیره"),
        Triple("settings", "تنظیمات شهر", "استان شهر قم اوقات شرعی اذان"),
        Triple("appSettings", "تنظیمات برنامه", "نسخه برنامه تنظیمات"),
        Triple("update", "بروزرسانی برنامه", "بروزرسانی دریافت نسخه تازه فایل نصب")
    )
    val results = remember(query, refresh) {
        val q = normalizePersianSearch(query)
        if (q.isBlank()) emptyList() else {
            fun matches(source: String): Int {
                val normalized = normalizePersianSearch(source)
                var from = 0
                var count = 0
                while (true) {
                    val at = normalized.indexOf(q, from)
                    if (at < 0) break
                    count++
                    from = at + q.length.coerceAtLeast(1)
                }
                return count
            }
            val staticResults = sections.mapNotNull { (page, title, body) ->
                val source = "$title $body"
                val count = matches(source)
                if (count == 0) null else GlobalSearchResult(page, title, "بخش: $title", count, source)
            }
            val journalResults = prefs.all.keys.filter { it.startsWith("journal_entry:") && it.endsWith(":text") }
                .mapNotNull { key ->
                    val date = key.removePrefix("journal_entry:").substringBefore(":")
                    val content = prefs.getString(key, null) ?: return@mapNotNull null
                    val count = matches(content)
                    if (count == 0) null else GlobalSearchResult("journal", "دفتر اندیشه‌ها", "یادداشت ${toJalaliDisplay(date)}", count, content)
                }
            val legacyResults = prefs.all.keys.filter { it.startsWith("journal_") && !it.startsWith("journal_entry:") }
                .mapNotNull { key ->
                    val date = key.removePrefix("journal_")
                    if (!date.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) return@mapNotNull null
                    val content = prefs.getString(key, null) ?: return@mapNotNull null
                    val count = matches(content)
                    if (count == 0) null else GlobalSearchResult("journal", "دفتر اندیشه‌ها", "یادداشت ${toJalaliDisplay(date)}", count, content)
                }
            val savedContentResults = prefs.all.entries
                .filter { (key, value) -> value is String && !key.startsWith("journal_") }
                .flatMap { (key, rawValue) ->
                    val value = rawValue as? String ?: return@flatMap emptyList()
                    val parts = if (key == "practice_texts") value.split("\\u001F") else listOf(value)
                    parts.mapIndexedNotNull { index, content ->
                        val count = matches(content)
                        if (count == 0) null else {
                            val page = when {
                                key.startsWith("week_note_") || key.startsWith("week_") -> "week"
                                key.startsWith("practice_") -> "practice"
                                key.contains("city", ignoreCase = true) || key.contains("province", ignoreCase = true) -> "settings"
                                else -> "appSettings"
                            }
                            val title = when (page) {
                                "week" -> "چالش هفت‌روزه"
                                "practice" -> "تمرین روزانه"
                                "settings" -> "تنظیمات شهر"
                                else -> "اطلاعات ذخیره‌شده برنامه"
                            }
                            val address = when {
                                key.startsWith("week_note_") -> "یادداشت روز ${key.substringAfterLast("_")}"
                                key == "practice_texts" -> "تمرین شخصی شماره ${index + 1}"
                                else -> "مورد ذخیره‌شده: $key"
                            }
                            GlobalSearchResult(page, title, address, count, content)
                        }
                    }
                }
            (staticResults + journalResults + legacyResults + savedContentResults)
                .distinctBy { "${it.page}|${it.address}|${normalizePersianSearch(it.excerpt)}" }
                .sortedBy { it.title + it.address }
        }
    }
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("جست‌وجوی سراسری برنامه", color = Purple, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            OutlinedTextField(
                value = query, onValueChange = { query = it; refresh++ },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("جست‌وجو در همه بخش‌ها و یادداشت‌ها") },
                placeholder = { Text("کلمه یا عبارت را بنویس...") },
                shape = RoundedCornerShape(14.dp)
            )
            if (query.isNotBlank()) {
                Text("تعداد محل‌های یافت‌شده: ${results.size}  •  مجموع تکرارها: ${results.sumOf { it.count }}", color = Purple, fontWeight = FontWeight.SemiBold)
                if (results.isEmpty()) Text("نتیجه‌ای پیدا نشد.", color = Color.Gray)
                results.forEach { result ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (result.page == currentPage) SoftTeal else SoftPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().clickable { onOpen(result.page) }
                    ) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(result.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${result.address}  •  ${result.count} بار", color = Purple, fontSize = 11.sp)
                            Text(result.excerpt.take(150), color = Ink, fontSize = 12.sp, maxLines = 2)
                            Text("برای رفتن به این بخش لمس کن", color = Color(0xFF77718D), fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

private data class JournalEntry(val id: String, val text: String, val locked: Boolean)

@Composable
private fun JournalScreen(prefs: SharedPreferences) {
    var selectedDate by remember { mutableStateOf(currentDateKey()) }
    var draft by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }
    var editDraft by remember { mutableStateOf("") }
    var pendingNavigation by remember { mutableStateOf<String?>(null) }
    var deleteCandidate by remember { mutableStateOf<JournalEntry?>(null) }
    var refresh by remember { mutableIntStateOf(0) }

    val datePrefix = "journal_entry:$selectedDate:"
    val savedDates = remember(refresh) {
        (prefs.all.keys.filter { it.startsWith("journal_entry:") }.mapNotNull { key ->
            key.removePrefix("journal_entry:").substringBefore(":").takeIf { it.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) }
        } + prefs.all.keys.filter { it.startsWith("journal_") && !it.startsWith("journal_entry:") }
            .map { it.removePrefix("journal_") }.filter { it.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) })
            .distinct().sortedDescending()
    }
    val entries = remember(selectedDate, refresh) {
        val found = prefs.all.keys.filter { it.startsWith(datePrefix) && it.endsWith(":text") }
            .mapNotNull { key ->
                val id = key.removePrefix(datePrefix).removeSuffix(":text")
                val value = prefs.getString(key, null) ?: return@mapNotNull null
                JournalEntry(id, value, prefs.getBoolean("$datePrefix$id:locked", false))
            }.sortedBy { it.id }
        val legacy = prefs.getString("journal_$selectedDate", null)
        if (!legacy.isNullOrBlank()) listOf(JournalEntry("legacy", legacy, false)) + found else found
    }
    val matchingDates = remember(searchQuery, refresh, savedDates) {
        val query = normalizePersianSearch(searchQuery)
        if (query.isBlank()) emptyList() else savedDates.filter { day ->
            val prefix = "journal_entry:$day:"
            val hasMatch = prefs.all.keys.filter { it.startsWith(prefix) && it.endsWith(":text") }
                .any { key -> normalizePersianSearch(prefs.getString(key, "") ?: "").contains(query) }
            hasMatch || (prefs.getString("journal_$day", null)?.let { normalizePersianSearch(it).contains(query) } == true)
        }
    }

    val requestNavigation: (String) -> Unit = { action ->
        if (draft.isNotBlank() || editingId != null) {
            pendingNavigation = action
        } else {
            if (action == "today") selectedDate = currentDateKey()
            draft = ""
            editingId = null
            editDraft = ""
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("دفتر اندیشه‌ها", "یادداشت‌های روزانه‌ات را در تقویم ببین، جست‌وجو کن، ویرایش کن و با خیال آسوده نگه دار.")
        InfoCard("سه پرسش برای امروز", "۱. امروز چه کار خوبی انجام دادم؟\\n۲. چه چیزی یاد گرفتم؟\\n۳. فردا چه رفتاری را بهتر می‌کنم؟", SoftTeal, "✍️")
        Text("تاریخ انتخاب‌شده: ${toJalaliDisplay(selectedDate)}", color = Purple, fontWeight = FontWeight.Bold)
        JournalWeekCalendar(selectedDate) { selectedDate = it; draft = ""; editingId = null; editDraft = "" }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { requestNavigation("today") }, modifier = Modifier.weight(1f)) { Text("رفتن به امروز") }
            OutlinedButton(onClick = { requestNavigation("new") }, modifier = Modifier.weight(1f)) { Text("یادداشت تازه") }
        }
        OutlinedTextField(
            value = searchQuery, onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("جست‌وجو در یادداشت‌های ذخیره‌شده") },
            placeholder = { Text("کلمه‌ای از متن یادداشت را بنویس...") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )
        if (searchQuery.isNotBlank()) {
            Text("نتایج جست‌وجو در روزهای گذشته:", color = Ink, fontWeight = FontWeight.Bold)
            if (matchingDates.isEmpty()) Text("یادداشتی با این عبارت پیدا نشد.", color = Color.Gray)
            matchingDates.forEach { day ->
                OutlinedButton(
                    onClick = { selectedDate = day; draft = ""; editingId = null },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("مشاهده یادداشت‌های ${toJalaliDisplay(day)}") }
            }
        }
        OutlinedTextField(
            value = draft, onValueChange = { draft = it },
            modifier = Modifier.fillMaxWidth().height(150.dp),
            label = { Text("متن یادداشت تازه") },
            placeholder = { Text("یک فکر، تجربه یا تصمیم را بنویس...") },
            shape = RoundedCornerShape(16.dp)
        )
        Button(
            onClick = {
                if (draft.isNotBlank()) {
                    val id = System.currentTimeMillis().toString()
                    prefs.edit().putString("$datePrefix$id:text", draft.trim()).putBoolean("$datePrefix$id:locked", false).apply()
                    draft = ""
                    refresh++
                }
            },
            enabled = draft.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("ذخیره یادداشت جدید") }
        Text("یادداشت‌های این روز: ${entries.size}", color = Ink, fontWeight = FontWeight.Bold)
        if (entries.isEmpty()) Text("برای این روز هنوز یادداشتی ثبت نشده است.", color = Color.Gray)
        entries.forEach { entry ->
            Card(colors = CardDefaults.cardColors(containerColor = if (entry.locked) SoftAmber else Color.White), shape = RoundedCornerShape(15.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (editingId == entry.id) {
                        OutlinedTextField(
                            value = editDraft, onValueChange = { editDraft = it },
                            modifier = Modifier.fillMaxWidth().height(130.dp),
                            label = { Text("ویرایش یادداشت") }
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (editDraft.isNotBlank()) {
                                        if (entry.id == "legacy") {
                                            prefs.edit().putString("journal_$selectedDate", editDraft.trim()).apply()
                                        } else {
                                            prefs.edit().putString("$datePrefix${entry.id}:text", editDraft.trim()).apply()
                                        }
                                        editingId = null
                                        editDraft = ""
                                        refresh++
                                    }
                                },
                                enabled = editDraft.isNotBlank(),
                                modifier = Modifier.weight(1f)
                            ) { Text("ذخیره ویرایش") }
                            OutlinedButton(onClick = { editingId = null; editDraft = "" }, modifier = Modifier.weight(1f)) { Text("انصراف") }
                        }
                    } else {
                        Text(entry.text, color = Ink, fontSize = 14.sp, lineHeight = 23.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (!entry.locked && editingId != entry.id) {
                            OutlinedButton(
                                onClick = { editingId = entry.id; editDraft = entry.text },
                                modifier = Modifier.weight(1f)
                            ) { Text("ویرایش") }
                        }
                        OutlinedButton(
                            onClick = {
                                if (entry.id == "legacy") {
                                    prefs.edit().remove("journal_$selectedDate").apply()
                                    val id = System.currentTimeMillis().toString()
                                    prefs.edit().putString("$datePrefix$id:text", entry.text).putBoolean("$datePrefix$id:locked", true).apply()
                                } else {
                                    prefs.edit().putBoolean("$datePrefix${entry.id}:locked", !entry.locked).apply()
                                }
                                editingId = null
                                refresh++
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text(if (entry.locked) "🔓 بازکردن قفل" else "🔒 قفل یادداشت") }
                        OutlinedButton(
                            onClick = { if (!entry.locked) deleteCandidate = entry },
                            enabled = !entry.locked,
                            modifier = Modifier.weight(1f)
                        ) { Text("حذف") }
                    }
                }
            }
        }
        Text("روزهای دارای یادداشت:", color = Ink, fontWeight = FontWeight.Bold)
        if (savedDates.isEmpty()) Text("هنوز روز دیگری ثبت نشده است.", color = Color.Gray)
        savedDates.forEach { day ->
            OutlinedButton(onClick = { selectedDate = day; draft = ""; editingId = null }, modifier = Modifier.fillMaxWidth()) {
                Text(if (day == selectedDate) "● ${toJalaliDisplay(day)} (انتخاب‌شده)" else "○ ${toJalaliDisplay(day)}")
            }
        }
        if (deleteCandidate != null) {
            AlertDialog(
                onDismissRequest = { deleteCandidate = null },
                title = { Text("حذف یادداشت؟") },
                text = { Text("این یادداشت پس از تأیید حذف خواهد شد. آیا مطمئنی؟") },
                confirmButton = {
                    TextButton(onClick = {
                        val target = deleteCandidate
                        if (target != null) {
                            if (target.id == "legacy") prefs.edit().remove("journal_$selectedDate").apply()
                            else prefs.edit().remove("$datePrefix${target.id}:text").remove("$datePrefix${target.id}:locked").apply()
                        }
                        deleteCandidate = null
                        editingId = null
                        refresh++
                    }) { Text("حذف", color = Coral) }
                },
                dismissButton = { TextButton(onClick = { deleteCandidate = null }) { Text("انصراف") } }
            )
        }
        if (pendingNavigation != null) {
            AlertDialog(
                onDismissRequest = { pendingNavigation = null },
                title = { Text("یادداشت ذخیره نشده است") },
                text = { Text("متن فعلی هنوز ذخیره نشده است. اگر ادامه بدهید، این نوشته از بین می‌رود. آیا می‌خواهید بدون ذخیره ادامه دهید؟") },
                confirmButton = {
                    TextButton(onClick = {
                        if (pendingNavigation == "today") selectedDate = currentDateKey()
                        draft = ""
                        editingId = null
                        editDraft = ""
                        pendingNavigation = null
                    }) { Text("ادامه بدون ذخیره") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingNavigation = null }) { Text("بازگشت به یادداشت") }
                }
            )
        }
    }
}

@Composable
private fun JournalWeekCalendar(selectedDate: String, onSelect: (String) -> Unit) {
    val days = remember(selectedDate) {
        val parts = selectedDate.split("-")
        val cal = java.util.Calendar.getInstance().apply {
            set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt(), 12, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val offset = cal.get(java.util.Calendar.DAY_OF_WEEK) % 7
        cal.add(java.util.Calendar.DAY_OF_MONTH, -offset)
        val names = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")
        (0..6).map { i ->
            val key = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
            val day = toJalaliDisplay(key).substringBefore(" ")
            val item = Triple(names[i], day, key)
            cal.add(java.util.Calendar.DAY_OF_MONTH, 1)
            item
        }
    }
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("تقویم هفتگی", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { onSelect(currentDateKey()) }) { Text("امروز") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                days.forEach { (name, number, key) ->
                    val active = key == selectedDate
                    Column(
                        Modifier.weight(1f).background(
                            if (active) Purple else Page,
                            RoundedCornerShape(13.dp)
                        ).clickable { onSelect(key) }.padding(vertical = 10.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(name.take(2), color = if (active) Color.White else Color(0xFF77718D), fontSize = 10.sp)
                        Text(number, color = if (active) Color.White else Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text("برای دیدن یا ثبت یادداشت هر روز، روز موردنظر را انتخاب کن.", color = Color(0xFF77718D), fontSize = 11.sp)
        }
    }
}

private fun toJalaliDisplay(dateKey: String): String {
    return try {
        val parts = dateKey.split("-")
        val gy = parts[0].toInt()
        val gm = parts[1].toInt()
        val gd = parts[2].toInt()
        val gdm = intArrayOf(0,31,59,90,120,151,181,212,243,273,304,334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 + gd + gdm[gm - 1]
        var jy = -1595 + 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) { jy += (days - 1) / 365; days = (days - 1) % 365 }
        val jm = if (days < 186) 1 + days / 31 else 7 + (days - 186) / 30
        val jd = if (days < 186) 1 + days % 31 else 1 + (days - 186) % 30
        val months = listOf("", "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور", "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند")
        "$jd ${months[jm]} $jy"
    } catch (_: Exception) { dateKey }
}

@Composable
private fun WeekScreen(checked: List<Boolean>, notes: List<String>, onToggle: (Int, Boolean) -> Unit, onNote: (Int, String) -> Unit, onSave: (Int) -> Unit) {
    val titles = listOf("آشنایی با توفیق الهی", "تمرین شکرگزاری", "تلاش همراه با توکل", "شناخت یک نقطه قوت", "محاسبه نفس با مهربانی", "شنیدن یک نصیحت خوب", "مرور آموخته‌ها")
    val details = listOf("برای یک کار خوب دعا کن و قدمی عملی بردار.", "سه نعمت امروز را به یاد بیاور.", "یک کار ارزشمند را به قدم‌های کوچک تقسیم کن.", "یکی از توانایی‌هایت را برای کار خوب به کار ببر.", "رفتار امروزت را مرور کن و راه جبران را بیاب.", "به سخن خیرخواهانه گوش بده و درستی آن را بسنج.", "سه کلید را مرور و یک عادت خوب انتخاب کن.")
    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        PageTitle("چالش هفت‌روزه", "برای هر روز تمرین را انجام بده، یادداشت بنویس و ذخیره کن.")
        Text("پیشرفت: ${checked.count { it }} از ۷ روز", color = Purple, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(progress = { checked.count { it } / 7f }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Teal)
        titles.forEachIndexed { i, title ->
            Card(colors = CardDefaults.cardColors(containerColor = if (checked[i]) SoftTeal else Color.White), shape = RoundedCornerShape(15.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked[i], onCheckedChange = { onToggle(i, it) })
                        Column(Modifier.weight(1f)) {
                            Text("روز ${i + 1}: $title", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(details[i], color = Color(0xFF77718D), fontSize = 11.sp, lineHeight = 18.sp)
                        }
                    }
                    OutlinedTextField(value = notes[i], onValueChange = { onNote(i, it) }, modifier = Modifier.fillMaxWidth().height(105.dp), label = { Text("یادداشت روز ${i + 1}") }, placeholder = { Text("تجربه، آموخته یا تصمیم امروزت را بنویس...") })
                    Button(onClick = { onSave(i) }, modifier = Modifier.fillMaxWidth()) { Text("ذخیره یادداشت روز ${i + 1}") }
                }
            }
        }
    }
}

@Composable
private fun PracticeScreen(prefs: SharedPreferences) {
    val defaults = listOf(
        "برای یک کار خیر دعا کردم و قدمی عملی برداشتم.",
        "رفتار و تصمیم‌های امروز خود را بدون سرزنش بررسی کردم.",
        "به یک تذکر یا دیدگاه متفاوت با دقت گوش دادم."
    )
    var refresh by remember { mutableIntStateOf(0) }
    val tasks = remember(refresh) {
        val stored = prefs.getString("practice_texts", null)
        if (stored == null) defaults else stored.split("\u001F").filter { it.isNotBlank() }
    }
    var draft by remember { mutableStateOf("") }
    var editingIndex by remember { mutableIntStateOf(-1) }
    var editText by remember { mutableStateOf("") }
    val doneCount = tasks.indices.count { prefs.getBoolean("practice_done_$it", false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("تمرین روزانه", "سه تمرین پیشنهادی آماده است؛ می‌توانی آن‌ها را ویرایش کنی یا تمرین تازه‌ای بیفزایی.")
        tasks.forEachIndexed { i, task ->
            Card(colors = CardDefaults.cardColors(containerColor = if (prefs.getBoolean("practice_done_$i", prefs.getBoolean("task_$i", false))) SoftTeal else Color.White), shape = RoundedCornerShape(15.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = prefs.getBoolean("practice_done_$i", false),
                            onCheckedChange = { prefs.edit().putBoolean("practice_done_$i", it).apply(); refresh++ }
                        )
                        Text(task, color = Ink, fontSize = 13.sp, lineHeight = 21.sp, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { editingIndex = i; editText = task }, modifier = Modifier.weight(1f)) { Text("ویرایش") }
                        OutlinedButton(
                            onClick = {
                                val updated = tasks.toMutableList().also { it.removeAt(i) }
                                prefs.edit().putString("practice_texts", updated.joinToString("\u001F")).apply()
                                refresh++
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("حذف") }
                    }
                }
            }
        }
        Text("تمرین‌های انجام‌شده: $doneCount از ${tasks.size}", color = Purple, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(progress = { if (tasks.isEmpty()) 0f else doneCount.toFloat() / tasks.size }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Teal)
        if (editingIndex >= 0) {
            OutlinedTextField(value = editText, onValueChange = { editText = it }, modifier = Modifier.fillMaxWidth(), label = { Text("ویرایش تمرین") })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val updated = tasks.toMutableList()
                        if (editingIndex in updated.indices && editText.isNotBlank()) updated[editingIndex] = editText.trim()
                        prefs.edit().putString("practice_texts", updated.joinToString("\u001F")).apply()
                        editingIndex = -1
                        refresh++
                    },
                    enabled = editText.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) { Text("ذخیره ویرایش") }
                OutlinedButton(onClick = { editingIndex = -1 }, modifier = Modifier.weight(1f)) { Text("انصراف") }
            }
        }
        OutlinedTextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.fillMaxWidth(), label = { Text("نوشتن تمرین جدید") })
        Button(
            onClick = {
                val updated = (tasks + draft.trim()).filter { it.isNotBlank() }
                prefs.edit().putString("practice_texts", updated.joinToString("\u001F")).apply()
                draft = ""
                refresh++
            },
            enabled = draft.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("افزودن تمرین") }
        Text("تمرین‌ها برای یادگیری و رشد هستند؛ می‌توانی آن‌ها را متناسب با هدف خودت تنظیم کنی.", color = Color(0xFF77718D), fontSize = 11.sp)
    }
}

@Composable
private fun BadgesScreen(tasksDone: Int, weekDone: Int, missionDone: Boolean, stories: Int, quizzes: Int) {
    val badges = listOf(
        Triple("🌱", "آغازگر رشد", tasksDone >= 1),
        Triple("🪞", "اهل خوداندیشی", tasksDone >= 2),
        Triple("🤲", "همراه توکل", tasksDone >= 1),
        Triple("👂", "شنونده خردمند", missionDone || stories > 0),
        Triple("📅", "پایبند به تمرین", weekDone >= 3),
        Triple("🧠", "جوینده حکمت", quizzes > 0),
        Triple("📖", "داستان‌آموز", stories > 0)
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("نشان‌های من", "نشان‌ها با تمرین و یادگیری فعال می‌شوند؛ هر قدم ارزشمند است.")
        Text("${badges.count { it.third }} از ${badges.size} نشان فعال شده", color = Purple, fontWeight = FontWeight.Bold)
        badges.forEach { (emoji, title, unlocked) ->
            Card(colors = CardDefaults.cardColors(containerColor = if (unlocked) SoftAmber else Color.White), shape = RoundedCornerShape(15.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(emoji, fontSize = 28.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(title, color = Ink, fontWeight = FontWeight.Bold)
                        Text(if (unlocked) "فعال شد؛ آفرین!" else "با تمرین و یادگیری فعال می‌شود.", color = Color(0xFF77718D), fontSize = 11.sp)
                    }
                    Text(if (unlocked) "✓" else "🔒", color = if (unlocked) Teal else Color.Gray, fontSize = 20.sp)
                }
            }
        }
        InfoCard("یادت باشد", "ارزش رشد به تعداد نشان‌ها نیست؛ مهم این است که آموخته‌ها کم‌کم وارد زندگی واقعی شوند.", SoftPurple, "💜")
    }
}



@Composable
private fun AppSettingsScreen(onOpen: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("تنظیمات برنامه", "مدیریت بخش‌های اصلی اپلیکیشن سه کلید سعادت")
        InfoCard("نسخهٔ برنامه", "سه کلید سعادت ـ نسخهٔ ۲٫۰", SoftBlue, "📱")
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("تنظیمات شهر و اوقات شرعی", color = Ink, fontWeight = FontWeight.Bold)
                Text("انتخاب استان و شهر و مشاهدهٔ زمان‌های شرعی.", color = Color(0xFF77718D), fontSize = 12.sp)
                Button(onClick = { onOpen("settings") }, modifier = Modifier.fillMaxWidth()) { Text("ورود به تنظیمات شهر") }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("بروزرسانی برنامه", color = Ink, fontWeight = FontWeight.Bold)
                Text("برای دریافت آخرین نسخه، صفحهٔ انتشار و فایل‌های ساخت را بررسی کن.", color = Color(0xFF77718D), fontSize = 12.sp)
                Button(onClick = { onOpen("update") }, modifier = Modifier.fillMaxWidth()) { Text("بررسی بروزرسانی") }
            }
        }
    }
}

@Composable
private fun UpdateScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("بروزرسانی برنامه", "برای دریافت نسخهٔ جدید، فایل APK تازه را از صفحهٔ رسمی پروژه دریافت کن.")
        InfoCard("روش بروزرسانی", "پس از آماده‌شدن نسخهٔ تازه، صفحهٔ ساخت‌های اندروید را باز کن، آخرین اجرای موفق را انتخاب کن و فایل APK را از بخش Artifacts دریافت کن. سپس فایل را روی گوشی نصب کن.", SoftTeal, "🔄")
        Button(
            onClick = { MessengerLinkLauncher.open("https://github.com/javademorady1354-coder/new/actions/workflows/build-three-keys-saadat.yml") },
            modifier = Modifier.fillMaxWidth()
        ) { Text("مشاهدهٔ آخرین ساخت و دریافت APK") }
        OutlinedButton(
            onClick = { MessengerLinkLauncher.open("https://github.com/javademorady1354-coder/new/releases") },
            modifier = Modifier.fillMaxWidth()
        ) { Text("مشاهدهٔ نسخه‌های منتشرشده") }
        InfoCard("نکته", "بروزرسانی در این نسخه به‌صورت دستی انجام می‌شود و نصب نسخهٔ تازه ممکن است به تأیید شما نیاز داشته باشد؛ دکمهٔ داخل برنامه به‌تنهایی نصب خودکار انجام نمی‌دهد.", SoftAmber, "ℹ️")
    }
}

private fun currentDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
