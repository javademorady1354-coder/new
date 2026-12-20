package ir.saadat.threekeys

import android.os.Bundle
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("saadat_local", MODE_PRIVATE)
        setContent {
            var page by remember { mutableStateOf("home") }
            var note by remember { mutableStateOf(prefs.getString("note", "") ?: "") }
            var quizChoice by remember { mutableIntStateOf(-1) }
            var quizAnswered by remember { mutableStateOf(false) }
            var storyChoice by remember { mutableIntStateOf(-1) }
            var storyAnswered by remember { mutableStateOf(false) }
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
                                when (page) {
                                    "home" -> HomeScreen(
                                        missionDone = missionDone,
                                        progress = (tasks.count { it } + week.count { it } + if (missionDone) 1 else 0),
                                        onOpen = { page = it; selectedTab = it }
                                    )
                                    "hadith" -> HadithScreen()
                                    "path" -> PathScreen()
                                    "mission" -> MissionScreen(
                                        done = missionDone,
                                        onToggle = {
                                            missionDone = it
                                            prefs.edit().putBoolean("mission_${currentDateKey()}", it).apply()
                                        }
                                    )
                                    "story" -> StoryScreen(
                                        choice = storyChoice,
                                        answered = storyAnswered,
                                        onChoose = { if (!storyAnswered) storyChoice = it },
                                        onCheck = {
                                            if (!storyAnswered && storyChoice >= 0) {
                                                storyAnswered = true
                                                if (storyChoice == 1) {
                                                    completedStories += 1
                                                    prefs.edit().putInt("stories_done", completedStories).apply()
                                                }
                                            }
                                        },
                                        onNext = { storyChoice = -1; storyAnswered = false }
                                    )
                                    "quiz" -> QuizScreen(
                                        choice = quizChoice,
                                        answered = quizAnswered,
                                        onChoose = { if (!quizAnswered) quizChoice = it },
                                        onCheck = {
                                            if (!quizAnswered && quizChoice >= 0) {
                                                quizAnswered = true
                                                if (quizChoice == 1) {
                                                    completedQuizzes += 1
                                                    prefs.edit().putInt("quizzes_done", completedQuizzes).apply()
                                                }
                                            }
                                        },
                                        onAgain = { quizChoice = -1; quizAnswered = false }
                                    )
                                    "journal" -> JournalScreen(
                                        note = note,
                                        onChange = { note = it; prefs.edit().putString("note", it).apply() }
                                    )
                                    "week" -> WeekScreen(
                                        checked = week,
                                        onToggle = { i, v ->
                                            week = week.toMutableList().also { it[i] = v }
                                            prefs.edit().putBoolean("week_$i", v).apply()
                                        }
                                    )
                                    "badges" -> BadgesScreen(
                                        tasksDone = tasks.count { it },
                                        weekDone = week.count { it },
                                        missionDone = missionDone,
                                        stories = completedStories,
                                        quizzes = completedQuizzes
                                    )
                                    "practice" -> PracticeScreen(
                                        checked = tasks,
                                        onToggle = { i, v ->
                                            tasks = tasks.toMutableList().also { it[i] = v }
                                            prefs.edit().putBoolean("task_$i", v).apply()
                                        }
                                    )
                                    else -> HomeScreen(missionDone, 0) { page = it }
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
private fun HomeScreen(missionDone: Boolean, progress: Int, onOpen: (String) -> Unit) {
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
            FeatureCard("📖", "حدیث و حکمت", "متن، ترجمه و شرح", SoftBlue, Modifier.weight(1f)) { onOpen("hadith") }
            FeatureCard("🗝️", "مسیر سه کلید", "سه مهارت زندگی", SoftTeal, Modifier.weight(1f)) { onOpen("path") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("🎮", "بازی و آزمون", "یادگیری با تعامل", SoftCoral, Modifier.weight(1f)) { onOpen("quiz") }
            FeatureCard("📚", "داستان انتخابی", "اگر جای تو بودم؟", SoftAmber, Modifier.weight(1f)) { onOpen("story") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("✍️", "دفتر رشد", "یادداشت خصوصی", SoftPurple, Modifier.weight(1f)) { onOpen("journal") }
            FeatureCard("🌱", "چالش هفت‌روزه", "قدم‌های کوچک", SoftTeal, Modifier.weight(1f)) { onOpen("week") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("🏅", "نشان‌های من", "دستاوردهای مثبت", SoftAmber, Modifier.weight(1f)) { onOpen("badges") }
            FeatureCard("☀️", "تمرین روزانه", "سه گام ساده", SoftBlue, Modifier.weight(1f)) { onOpen("practice") }
        }
        Card(colors = CardDefaults.cardColors(containerColor = SoftCoral), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🚀 تبلیغ دوره تندخوانی", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Text("با چشم بخواند و ذهن بفهمد", color = Purple, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("ویژه علاقه‌مندان به مطالعه، یادگیری و استفاده بهتر از زمان", color = Ink, fontSize = 12.sp, lineHeight = 20.sp)
                Divider(color = Coral.copy(alpha = 0.35f))
                Text("📞 شماره تماس: ۰۹۳۵۴۱۷۴۹۳۷", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("شناسه ایتا و بله: Yafatematozzahraeshfaeelana", color = Ink, fontSize = 12.sp)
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
private fun StoryScreen(choice: Int, answered: Boolean, onChoose: (Int) -> Unit, onCheck: () -> Unit, onNext: () -> Unit) {
    val options = listOf("بدون شنیدن توضیح، ناراحت می‌شوم و بحث می‌کنم.", "با آرامش گوش می‌دهم، درباره درستی حرف فکر می‌کنم و اگر لازم بود اصلاح می‌کنم.", "همیشه هر حرفی را بدون بررسی قبول می‌کنم.")
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("اگر جای تو بودم؟", "داستان کوتاه؛ انتخاب با توست")
        InfoCard("یک موقعیت در مدرسه یا خانه", "دوست یا یکی از اعضای خانواده با احترام به تو می‌گوید که در انجام کاری می‌توانی روش بهتری انتخاب کنی. تو فکر می‌کنی روش خودت هم درست است. چه واکنشی نشان می‌دهی؟", SoftBlue, "📖")
        Text("کدام واکنش به مفهوم پذیرش نصیحت نزدیک‌تر است؟", color = Ink, fontWeight = FontWeight.Bold)
        options.forEachIndexed { i, s ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onChoose(i) },
                colors = CardDefaults.cardColors(containerColor = if (choice == i) SoftPurple else Color.White),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = choice == i, onClick = { onChoose(i) })
                    Text(s, color = Ink, fontSize = 12.sp, lineHeight = 20.sp)
                }
            }
        }
        Button(onClick = onCheck, enabled = choice >= 0 && !answered, modifier = Modifier.fillMaxWidth()) { Text("بررسی انتخاب من") }
        if (answered) {
            InfoCard(if (choice == 1) "انتخاب سنجیده" else "یک نکته برای یادگیری", if (choice == 1) "درست است؛ شنیدن، فکر کردن و سنجیدن سخن، راهی برای رشد و حق‌پذیری است." else "بهترین گزینه، شنیدن آرام و بررسی منصفانه سخن است. نه رد کردن فوری درست است و نه پذیرفتن هر حرف بدون بررسی.", if (choice == 1) SoftTeal else SoftAmber, "🌟")
            OutlinedButton(onClick = onNext, modifier = Modifier.fillMaxWidth()) { Text("داستان را دوباره تمرین کن") }
        }
    }
}

@Composable
private fun QuizScreen(choice: Int, answered: Boolean, onChoose: (Int) -> Unit, onCheck: () -> Unit, onAgain: () -> Unit) {
    val options = listOf("ثروت، شهرت و قدرت", "توفیق الهی، واعظ درونی و پذیرش نصیحت", "سکوت، تنهایی و کناره‌گیری", "سرعت، رقابت و برتری بر دیگران")
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("بازی و آزمون", "دانسته‌هایت را با یک پرسش کوتاه مرور کن")
        Card(colors = CardDefaults.cardColors(containerColor = SoftPurple), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("پرسش شماره ۱", color = Purple, fontWeight = FontWeight.Bold)
                Text("طبق حدیث امام جواد علیه‌السلام، مؤمن به کدام سه خصلت نیاز دارد؟", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 25.sp)
            }
        }
        options.forEachIndexed { i, s ->
            Card(onClick = { onChoose(i) }, colors = CardDefaults.cardColors(containerColor = if (choice == i) SoftBlue else Color.White), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = choice == i, onClick = { onChoose(i) })
                    Text(s, color = Ink, fontSize = 13.sp)
                }
            }
        }
        Button(onClick = onCheck, enabled = choice >= 0 && !answered, modifier = Modifier.fillMaxWidth()) { Text("ثبت پاسخ") }
        if (answered) {
            InfoCard(if (choice == 1) "آفرین! پاسخ درست است." else "پاسخ را یاد بگیر", "سه خصلت عبارت‌اند از توفیق الهی، واعظی از درون خود و پذیرش نصیحت کسی که خیرخواهانه راهنمایی می‌کند.", if (choice == 1) SoftTeal else SoftAmber, if (choice == 1) "🏆" else "💡")
            OutlinedButton(onClick = onAgain, modifier = Modifier.fillMaxWidth()) { Text("تمرین دوباره") }
        }
    }
}

@Composable
private fun JournalScreen(note: String, onChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("دفتر رشد شخصی", "این دفتر خصوصی است و نوشته‌ها روی همین گوشی ذخیره می‌شوند.")
        InfoCard("سه پرسش برای امروز", "۱. امروز چه کار خوبی انجام دادم؟\n۲. چه چیزی یاد گرفتم؟\n۳. فردا چه رفتاری را بهتر می‌کنم؟", SoftTeal, "✍️")
        OutlinedTextField(
            value = note,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth().height(230.dp),
            label = { Text("یادداشت‌های من") },
            placeholder = { Text("اینجا بنویس...") },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White)
        )
        Text("یادداشت‌ها فقط در حافظه محلی برنامه ذخیره می‌شوند. از نوشتن اطلاعات محرمانه یا رمزهای شخصی خودداری کن.", color = Color(0xFF77718D), fontSize = 11.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun WeekScreen(checked: List<Boolean>, onToggle: (Int, Boolean) -> Unit) {
    val titles = listOf("آشنایی با توفیق الهی", "تمرین شکرگزاری", "تلاش همراه با توکل", "شناخت یک نقطه قوت", "محاسبه نفس با مهربانی", "شنیدن یک نصیحت خوب", "مرور آموخته‌ها و انتخاب یک عادت خوب")
    val details = listOf("برای یک کار خوب دعا کن و قدمی عملی بردار.", "سه نعمتی را که امروز بابت آن‌ها سپاسگزاری می‌کنی، به یاد بیاور.", "یک کار ارزشمند را به قدم‌های کوچک تقسیم کن و شروع کن.", "یکی از توانایی‌هایت را بشناس و برای استفاده درست از آن برنامه بریز.", "رفتار امروزت را مرور کن و اگر لازم بود راه جبران پیدا کن.", "به سخن خیرخواهانه گوش بده و درستی آن را بسنج.", "سه کلید را مرور کن و یک تمرین را برای هفته آینده انتخاب کن.")
    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        PageTitle("چالش هفت‌روزه", "با سرعت خودت پیش برو؛ اگر یک روز جا ماندی، ادامه بده.")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("پیشرفت چالش", color = Ink, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("${checked.count { it }} از ۷ روز", color = Purple, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(progress = { checked.count { it } / 7f }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Teal)
        titles.forEachIndexed { i, title ->
            Card(colors = CardDefaults.cardColors(containerColor = if (checked[i]) SoftTeal else Color.White), shape = RoundedCornerShape(15.dp)) {
                Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = checked[i], onCheckedChange = { onToggle(i, it) })
                    Column(Modifier.weight(1f)) {
                        Text("روز ${i + 1}: $title", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(details[i], color = Color(0xFF77718D), fontSize = 11.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticeScreen(checked: List<Boolean>, onToggle: (Int, Boolean) -> Unit) {
    val tasks = listOf(
        "برای یک کار خیر دعا کردم و قدمی عملی برداشتم.",
        "رفتار و تصمیم‌های امروز خود را بدون سرزنش بررسی کردم.",
        "به یک تذکر یا دیدگاه متفاوت با دقت گوش دادم."
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("تمرین روزانه", "سه تمرین ساده برای به‌کاربستن حدیث")
        tasks.forEachIndexed { i, task ->
            Card(colors = CardDefaults.cardColors(containerColor = if (checked[i]) SoftTeal else Color.White), shape = RoundedCornerShape(15.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = checked[i], onCheckedChange = { onToggle(i, it) })
                    Text(task, color = Ink, fontSize = 13.sp, lineHeight = 21.sp)
                }
            }
        }
        Text("پیشرفت ثبت‌شده: ${checked.count { it }} از ۳", color = Purple, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(progress = { checked.count { it } / 3f }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Teal)
        Text("تمرین‌ها برای یادگیری و رشد هستند؛ لازم نیست هر روز همه آن‌ها کامل شوند.", color = Color(0xFF77718D), fontSize = 11.sp)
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


private fun currentDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
