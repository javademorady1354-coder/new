package ir.saadat.threekeys

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val EInk = Color(0xFF292443)
private val EPurple = Color(0xFF6957D8)
private val ETeal = Color(0xFF159D91)
private val EBlue = Color(0xFFE7F1FC)
private val EGreen = Color(0xFFE3F5F0)
private val EAmber = Color(0xFFFFF2DC)
private val EPink = Color(0xFFECE9FF)

@Composable private fun ETitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = EPurple, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = Color(0xFF77718D), fontSize = 12.sp, lineHeight = 20.sp)
    }
}
@Composable private fun ECard(title: String, body: String, tint: Color = Color.White) {
    Card(colors = CardDefaults.cardColors(containerColor = tint), shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, color = EInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(body, color = EInk, fontSize = 13.sp, lineHeight = 24.sp)
        }
    }
}

@Composable
fun ExpandedDetailScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ETitle("توضیح حدیث", "سه خصلت در کنار هم، برنامه‌ای برای ساختن شخصیت و رفتار بهتر")
        ECard("متن محوری حدیث", "«المؤمن يحتاج إلى ثلاث خصال: توفيق من الله عز وجل، وواعظ من نفسه، وقبول ممن ينصحه»\n\nمؤمن به سه خصلت نیاز دارد: توفیق الهی، واعظی از درون خود و پذیرش نصیحت کسی که خیرخواهانه او را راهنمایی می‌کند.", EPink)
        ECard("۱. توفیق الهی؛ یاری خواستن و درست به‌کاربردن فرصت‌ها", "توفیق یعنی فراهم‌شدن زمینه انجام کار درست و بهره‌برداری شایسته از فرصت‌ها. انسان برای رسیدن به خیر، هم به لطف و هدایت خداوند نیاز دارد و هم باید اراده، برنامه‌ریزی و تلاش خود را به کار بگیرد.\n\nتوفیق را نباید بهانه‌ای برای کنارگذاشتن کوشش دانست. دعا، شناخت راه درست، استفاده از توانایی‌ها، مشورت و اقدام مسئولانه می‌توانند در کنار هم قرار بگیرند.\n\nنمونه: کسی که می‌خواهد در درس موفق شود، از خدا کمک می‌خواهد، برنامه می‌چیند، از معلم راهنمایی می‌گیرد و با پشتکار تمرین می‌کند.", EGreen)
        ECard("راه‌های تمرین توفیق‌خواهی", "• پیش از کارهای مهم نیت خود را اصلاح و دعا کنیم.\n• فرصت‌ها و نعمت‌های در دسترس را بشناسیم.\n• هدف بزرگ را به قدم‌های کوچک و شدنی تقسیم کنیم.\n• پس از موفقیت شکرگزار باشیم و از توانایی خود برای کار خیر استفاده کنیم.\n• اگر نتیجه مطابق انتظار نبود، راه را بررسی و دوباره تلاش کنیم.", EBlue)
        ECard("۲. واعظ درونی؛ صدای بیدارکننده وجدان", "واعظ درونی یعنی توانایی مکث‌کردن، دیدن رفتار خود و پرسیدن پرسش‌های درست از خویشتن. این صدا قرار نیست انسان را تحقیر یا ناامید کند؛ کارش یادآوری مسئولیت، تشخیص خطا و دعوت به جبران است.\n\nخودارزیابی سالم میان «من اشتباه کردم» و «من بی‌ارزشم» تفاوت می‌گذارد. اشتباه می‌تواند اصلاح شود و هر روز فرصتی تازه برای یادگیری است.\n\nنمونه: فردی متوجه می‌شود هنگام خستگی با اطرافیان تند حرف می‌زند. به‌جای توجیه یا سرزنش خود، عذرخواهی می‌کند و برای دفعه بعد راهی بهتر انتخاب می‌کند.", EAmber)
        ECard("پرسش‌های سازنده برای محاسبه نفس", "• امروز چه رفتار خوبی داشتم که باید ادامه دهم؟\n• کجا می‌توانستم منصفانه‌تر یا مهربان‌تر باشم؟\n• اگر به کسی بی‌احترامی کردم، چگونه جبران کنم؟\n• فردا فقط کدام تغییر کوچک را تمرین می‌کنم؟\n\nپاسخ‌ها بهتر است کوتاه، صادقانه و همراه با امید به اصلاح باشند.", EPink)
        ECard("۳. پذیرش نصیحت؛ شنیدن همراه با خردورزی", "پذیرش نصیحت یعنی انسان خود را بی‌نیاز از یادگیری نداند. گاهی یک دوست، معلم یا عضو خانواده نکته‌ای درست را یادآوری می‌کند.\n\nپذیرفتن نصیحت به معنای قبول بی‌بررسی هر سخنی نیست. باید با احترام گوش داد، دلیل را سنجید، درستی و تناسب آن را بررسی کرد و اگر مفید بود، به کار بست. نصیحت درست با تحقیر، تهدید یا اجبار تفاوت دارد.\n\nنمونه: دوستی با احترام می‌گوید شوخی تکراری ما باعث ناراحتی دیگری شده است. به‌جای واکنش فوری، موضوع را بررسی می‌کنیم و اگر درست بود رفتارمان را تغییر می‌دهیم.", EGreen)
        ECard("چگونه شنونده بهتری باشیم؟", "• سخن طرف مقابل را تا پایان بشنویم.\n• پیش از پاسخ، منظور او را درست بفهمیم.\n• از خود بپرسیم کدام بخش سخن او دلیل و فایده دارد.\n• اگر نکته‌ای درست بود، آن را بپذیریم.\n• اگر موافق نیستیم، محترمانه دلیل خود را بیان کنیم.", EBlue)
        ECard("چرا این سه خصلت باید کنار هم باشند؟", "توفیق الهی جهت و امید می‌دهد؛ واعظ درونی رفتار ما را پیوسته بررسی می‌کند؛ و نصیحت خیرخواهان، زاویه دید تازه‌ای در اختیارمان می‌گذارد. دعا بدون تلاش، خودنگری بدون امید و شنیدن بدون سنجش، هرکدام می‌توانند ناقص بمانند.\n\nجمع‌بندی کاربردی: از خدا یاری بخواه، سهم خودت را بررسی کن و راهنمایی درست را با فروتنی و خرد بپذیر.", EAmber)
        ECard("تمرین پایانی", "برای یک هفته، هر شب سه جمله بنویس: امروز برای چه کاری از خدا کمک خواستم؟ چه چیزی را در رفتار خود اصلاح کردم؟ کدام راهنمایی درست را شنیدم و به کار بستم؟", EPink)
    }
}

@Composable
fun ExpandedStoryScreen() {
    val stories = listOf(
        "بذر و باران" to "کشاورزی زمین را آماده کرد و بذر سالم کاشت. هر روز برای باران دعا می‌کرد، اما از آبیاری و مراقبت هم دست نمی‌کشید. وقتی محصول رسید، شکرگزاری کرد و بخشی از آن را به نیازمندان رساند.\nپیام: توفیق‌خواهی با تلاش و شکرگزاری همراه است.",
        "آینه بی‌قضاوت" to "نوجوانی متوجه شد در گفت‌وگوهای گروهی، گاهی حرف دیگران را قطع می‌کند. شب رفتار خود را مرور کرد و تصمیم گرفت روز بعد بیشتر گوش دهد. وقتی دوباره این اتفاق افتاد، عذرخواهی کرد.\nپیام: واعظ درونی باید راه اصلاح نشان دهد، نه ناامیدی.",
        "یادآوری یک دوست" to "دوستی با لحنی آرام گفت شوخی تکراری او یکی از همکلاسی‌ها را ناراحت می‌کند. ابتدا ناراحت شد، اما بعد ماجرا را از زاویه دیگری دید و فهمید اثر رفتار مهم‌تر از نیت شوخی است.\nپیام: نصیحت خیرخواهانه را بشنویم و منصفانه بررسی کنیم.",
        "چراغ مطالعه" to "دانش‌آموزی در درس دشواری داشت. دعا کرد، از معلم پرسید و برنامه تمرین کوتاهی نوشت. هر هفته روشش را بررسی کرد و از پیشنهادهای مفید استقبال کرد.\nپیام: یاری خدا، خودارزیابی و پذیرش راهنمایی هم‌مسیرند.",
        "امانت کوچک" to "کسی وسیله‌ای را از دوستش امانت گرفت و فراموش کرد برگرداند. هنگام مرور روزانه متوجه شد و همان روز آن را بازگرداند و عذرخواهی کرد.\nپیام: وجدان بیدار، انسان را به جبران حق دیگران دعوت می‌کند.",
        "پیشنهاد تازه" to "گروهی برای انجام یک کار داوطلبانه برنامه‌ریزی می‌کرد. یکی از اعضای کم‌تجربه پیشنهاد ساده‌تری داد. مسئول گروه به‌جای ردکردن، دلیل او را شنید و فهمید پیشنهادش عملی‌تر است.\nپیام: حقیقت را به‌خاطر گوینده نادیده نگیریم.",
        "یک شروع دوباره" to "فردی چند روز برنامه‌اش را انجام نداد. به‌جای رهاکردن همه چیز، علت را بررسی کرد و برنامه را کوچک‌تر و واقع‌بینانه‌تر ساخت.\nپیام: خودنگری مهربانانه، راه بازگشت و پیشرفت را باز می‌کند.",
        "سپاس پس از موفقیت" to "دانش‌آموزی در مسابقه‌ای موفق شد. از خدا سپاسگزاری کرد، از مربی و خانواده تشکر کرد و تجربه‌اش را به دوستانش آموخت.\nپیام: توفیق را ببینیم و آن را در راه خیر به کار ببریم.",
        "گوش‌دادن تا پایان" to "در یک گفت‌وگو، دو نفر اختلاف نظر داشتند. یکی تصمیم گرفت پیش از پاسخ، حرف طرف مقابل را کامل بشنود. فهمید بخشی از اختلاف به دلیل سوءتفاهم بوده است.\nپیام: پذیرش دیدگاه دیگران با شنیدن دقیق آغاز می‌شود.",
        "قولی که فراموش شد" to "دوستی قول داده بود در کاری کمک کند، اما فراموش کرد. وقتی متوجه شد، مسئولیت را پذیرفت، عذرخواهی کرد و برای یادآوری قول‌هایش راهی پیدا کرد.\nپیام: واعظ درونی ما را از توجیه‌کردن به مسئولیت‌پذیری می‌رساند.",
        "کمک بی‌نام" to "دختری متوجه شد همسایه‌ای برای حمل وسایل سنگین مشکل دارد. با اجازه خانواده کمک کرد و انتظار تشویق نداشت.\nپیام: توفیق را در فرصت‌های کوچک خیر ببینیم.",
        "نصیحت معلم" to "معلم به دانش‌آموزی گفت پاسخ‌ها را با عجله ننویسد و پیش از تحویل، دوباره بررسی کند. او پیشنهاد را امتحان کرد و چند خطای ساده را پیدا کرد.\nپیام: نصیحت درست گاهی ما را به مکث و دقت دعوت می‌کند.",
        "حق هم‌گروهی" to "اعضای یک گروه درباره تقسیم کار اختلاف داشتند. یکی از آن‌ها متوجه شد بیشتر کار را به دیگران سپرده است. سهم خود را پذیرفت و برای تقسیم منصفانه‌تر پیشنهاد داد.\nپیام: خودارزیابی باید به اصلاح رفتار منجر شود.",
        "دعای همراه عمل" to "فردی برای آرامش خانواده دعا می‌کرد. او همچنین تصمیم گرفت در خانه باحوصله‌تر صحبت کند و در کارها همکاری بیشتری داشته باشد.\nپیام: درخواست خیر با قدم عملی همراه می‌شود.",
        "دو راهی راستگویی" to "دانش‌آموزی اشتباه خود را پنهان کرده بود. پس از فکرکردن، حقیقت را گفت و برای جبران پیشنهاد داد.\nپیام: واعظ درونی شجاعت پذیرش مسئولیت را تقویت می‌کند.",
        "سخن کوچک، اثر بزرگ" to "دوستی به دیگری گفت که توضیح‌های روشن او به گروه کمک کرده است. این تشویق باعث شد آن فرد توانایی خود را بهتر بشناسد.\nپیام: یادآوری خیرخواهانه می‌تواند تشویق به خوبی هم باشد.",
        "برنامه واقع‌بینانه" to "کسی تصمیم گرفت یک‌باره چندین عادت را تغییر دهد، اما خسته شد. با مرور تجربه فهمید بهتر است از یک هدف کوچک شروع کند.\nپیام: محاسبه نفس به شناخت توان و انتخاب قدم درست کمک می‌کند.",
        "پذیرفتن عذرخواهی" to "دوستی که از دیگری ناراحت شده بود، عذرخواهی صادقانه او را شنید. درباره راه جلوگیری از تکرار مشکل صحبت کردند و فرصت اصلاح دادند.\nپیام: شنیدن و پاسخ خردمندانه، روابط را بهتر می‌کند."
    )
    var index by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ETitle("داستان‌های مرتبط با حدیث", "۱۸ موقعیت متنوع درباره توفیق، خودنگری و پذیرش نصیحت")
        Text("داستان شماره ${index + 1} از ${stories.size}", color = EPurple, fontWeight = FontWeight.Bold)
        ECard(stories[index].first, stories[index].second, EBlue)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { index = (index - 1 + stories.size) % stories.size }, modifier = Modifier.weight(1f)) { Text("داستان قبلی") }
            Button(onClick = { index = (index + 1) % stories.size }, modifier = Modifier.weight(1f)) { Text("داستان بعدی") }
        }
        Text("برای تأمل: اگر در موقعیت این داستان بودی، کدام بخش حدیث به تصمیم بهتر تو کمک می‌کرد؟", color = EInk, fontSize = 13.sp)
    }
}

private data class EQuestion(val prompt: String, val choices: List<String>, val answer: Int, val reason: String)

@Composable
fun ExpandedQuizHubScreen(onFocusGame: () -> Unit, onCorrect: () -> Unit) {
    var game by remember { mutableStateOf("hub") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (game != "hub") TextButton(onClick = { game = "hub" }) { Text("← بازگشت به همه بازی‌ها") }
        when (game) {
            "hub" -> {
                ETitle("باشگاه ذهن و اخلاق", "بازی‌هایی برای تقویت حافظه، تمرکز، دقت، منطق و تصمیم‌گیری همراه با پیام‌های حدیث")
                val items = listOf(
                    Triple("📖", "آزمون سه کلید", "دانش و کاربرد حدیث"),
                    Triple("🧠", "حافظه واژه‌ها", "یادآوری و حافظه فعال"),
                    Triple("🔷", "کشف الگو", "منطق و تشخیص ترتیب"),
                    Triple("➗", "محاسبه ذهنی", "دقت و حل مسئله"),
                    Triple("🧭", "تصمیم خردمندانه", "انتخاب اخلاقی و سنجیده"),
                    Triple("🎯", "تمرکز دیداری", "توجه انتخابی"),
                    Triple("🃏", "جفت‌یابی حافظه", "حافظه دیداری")
                )
                items.forEachIndexed { i, item ->
                    Card(onClick = { game = listOf("quiz", "memory", "pattern", "math", "choice", "focus", "pairs")[i] }, colors = CardDefaults.cardColors(containerColor = listOf(EBlue, EPink, EGreen, EAmber)[i % 4]), shape = RoundedCornerShape(16.dp)) {
                        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(item.first, fontSize = 28.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.second, color = EInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(item.third, color = Color(0xFF77718D), fontSize = 11.sp)
                            }
                            Text("‹", color = EPurple, fontSize = 24.sp)
                        }
                    }
                }
                OutlinedButton(onClick = onFocusGame, modifier = Modifier.fillMaxWidth()) { Text("رفتن به بازی تمرکز قبلی") }
            }
            "quiz" -> EHadithQuiz(onCorrect)
            "memory" -> EMemoryGame()
            "pattern" -> EPatternGame()
            "math" -> EMathGame()
            "choice" -> EChoiceGame()
            "focus" -> EFocusGame()
            "pairs" -> EPairsGame()
        }
    }
}

@Composable private fun EHadithQuiz(onCorrect: () -> Unit) {
    val questions = listOf(
        EQuestion("سه خصلت اصلی در حدیث کدام‌اند؟", listOf("ثروت، شهرت و قدرت", "توفیق الهی، واعظ درونی و پذیرش نصیحت", "تنهایی، سکوت و رقابت", "دانش، سفر و تجارت"), 1, "حدیث سه نیاز معنوی و اخلاقی را کنار هم بیان می‌کند."),
        EQuestion("کدام رفتار نمونه توفیق‌خواهی همراه با مسئولیت است؟", listOf("انتظار بدون اقدام", "دعا و سپس برنامه‌ریزی و تلاش", "سپردن همه کارها به دیگران", "رهاکردن هدف در دشواری"), 1, "درخواست یاری الهی با تلاش و استفاده از فرصت‌ها همراه می‌شود."),
        EQuestion("واعظ درونی سالم چه نتیجه‌ای دارد؟", listOf("تحقیر خود", "توجیه همیشگی اشتباه", "شناخت خطا و تلاش برای جبران", "مقایسه دائمی با دیگران"), 2, "خودنگری سازنده به اصلاح و جبران می‌رسد."),
        EQuestion("هنگام شنیدن نصیحت چه روشی خردمندانه‌تر است؟", listOf("رد فوری", "پذیرش بدون فکر", "شنیدن و بررسی دلیل و درستی آن", "توجه فقط به سن گوینده"), 2, "نصیحت خیرخواهانه را با احترام می‌شنویم و منصفانه می‌سنجیم."),
        EQuestion("اگر متوجه شویم حق دوستی را رعایت نکرده‌ایم، چه کنیم؟", listOf("نادیده بگیریم", "دیگری را مقصر بدانیم", "مسئولیت بپذیریم و جبران کنیم", "موضوع را پنهان کنیم"), 2, "پذیرش مسئولیت و جبران، نتیجه عملی خودارزیابی است."),
        EQuestion("کدام گزینه رابطه سه خصلت را بهتر نشان می‌دهد؟", listOf("هرکدام دیگری را بی‌نیاز می‌کند", "در کنار هم مسیر رشد را کامل‌تر می‌کنند", "فقط هنگام شکست کاربرد دارند", "جایگزین یادگیری و کوشش‌اند"), 1, "این سه خصلت نقش‌های مکمل دارند."),
        EQuestion("آیا احترام به نصیحت یعنی پذیرفتن هر حرفی بدون بررسی؟", listOf("بله، همیشه", "خیر؛ باید درستی و تناسب آن سنجیده شود", "فقط اگر گوینده دوست باشد", "فقط اگر سخن کوتاه باشد"), 1, "پذیرش خردمندانه با تشخیص و سنجش همراه است."),
        EQuestion("کدام پرسش به محاسبه نفس کمک می‌کند؟", listOf("چه کسی از من بدتر است؟", "چگونه اشتباهم را توجیه کنم؟", "امروز چه چیزی را می‌توانم بهتر انجام دهم؟", "چطور از مسئولیت دور شوم؟"), 2, "محاسبه نفس بر رفتار خود و امکان اصلاح تمرکز دارد."),
        EQuestion("پس از یک موفقیت، کدام رفتار مناسب‌تر است؟", listOf("خودبرتربینی", "شکرگزاری و استفاده درست از توانایی", "نادیده‌گرفتن کمک دیگران", "توقف یادگیری"), 1, "سپاسگزاری و به‌کارگیری درست توانایی‌ها، نگاه مسئولانه‌ای به موفقیت است."),
        EQuestion("اگر نصیحتی با دلیل روشن و محترمانه بیان شود، بهترین واکنش چیست؟", listOf("فقط به گوینده توجه کنیم", "آن را بررسی کنیم و در صورت درستی به کار ببندیم", "برای همیشه از گوینده دوری کنیم", "بدون شنیدن رد کنیم"), 1, "معیار، درستی و خیرخواهانه‌بودن سخن است.")
    )
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var checked by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    val q = questions[index]
    ETitle("آزمون سه کلید", "۱۰ پرسش؛ دلیل پاسخ را هم یاد بگیر.")
    Text("پرسش \${index + 1} از \${questions.size}  •  امتیاز: $score", color = EPurple, fontWeight = FontWeight.Bold)
    ECard("پرسش", q.prompt, EPink)
    q.choices.forEachIndexed { i, choice ->
        Card(onClick = { if (!checked) selected = i }, colors = CardDefaults.cardColors(containerColor = if (selected == i) EBlue else Color.White), shape = RoundedCornerShape(13.dp)) {
            Row(Modifier.fillMaxWidth().padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected == i, onClick = { if (!checked) selected = i }, enabled = !checked)
                Text(choice, color = EInk, fontSize = 13.sp)
            }
        }
    }
    if (!checked) Button(onClick = { if (selected >= 0) { checked = true; if (selected == q.answer) { score++; onCorrect() } } }, enabled = selected >= 0, modifier = Modifier.fillMaxWidth()) { Text("بررسی پاسخ") }
    else {
        ECard(if (selected == q.answer) "آفرین؛ پاسخ درست است" else "پاسخ درست را مرور کن", q.reason, if (selected == q.answer) EGreen else EAmber)
        Button(onClick = { if (index == questions.lastIndex) { index = 0; score = 0 } else index++; selected = -1; checked = false }, modifier = Modifier.fillMaxWidth()) { Text(if (index == questions.lastIndex) "شروع دوباره" else "پرسش بعدی") }
    }
}

@Composable private fun EMemoryGame() {
    val rounds = listOf(listOf("باران", "چراغ", "کتاب", "سیب"), listOf("امانت", "دوستی", "امید", "پنجره", "گل"), listOf("توفیق", "وجدان", "نصیحت", "تلاش", "مهربانی", "آینده"))
    var level by remember { mutableIntStateOf(0) }
    var reveal by remember { mutableStateOf(true) }
    var answer by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    val words = rounds[level]
    ETitle("حافظه واژه‌ها", "واژه‌ها را به خاطر بسپار و سپس به همان ترتیب بنویس.")
    ECard(if (reveal) "واژه‌ها را به خاطر بسپار" else "حالا نوبت یادآوری است", if (reveal) words.joinToString("   •   ") else "فهرست پنهان شد؛ هرچه به یاد داری بنویس.", EBlue)
    if (reveal) Button(onClick = { reveal = false; result = "" }, modifier = Modifier.fillMaxWidth()) { Text("پنهان کن و پاسخ بده") }
    else {
        OutlinedTextField(value = answer, onValueChange = { answer = it }, modifier = Modifier.fillMaxWidth(), label = { Text("واژه‌ها را به ترتیب بنویس") })
        Button(onClick = {
            val entered = answer.replace("،", " ").replace(",", " ").trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            val count = entered.zip(words).count { it.first == it.second }
            result = "از ${words.size} واژه، $count واژه در جای درست قرار گرفت. پاسخ: ${words.joinToString("، ")}"
        }, modifier = Modifier.fillMaxWidth()) { Text("بررسی یادآوری") }
        if (result.isNotBlank()) ECard("نتیجه تمرین", result, EGreen)
        OutlinedButton(onClick = { level = (level + 1) % rounds.size; answer = ""; result = ""; reveal = true }, modifier = Modifier.fillMaxWidth()) { Text("مرحله بعد") }
    }
}

@Composable private fun EPatternGame() {
    val patterns = listOf(
        Triple("۲، ۴، ۶، ۸، ؟", listOf("۹", "۱۰", "۱۲", "۱۴"), 1),
        Triple("۱، ۲، ۴، ۸، ؟", listOf("۱۰", "۱۲", "۱۴", "۱۶"), 3),
        Triple("۳، ۶، ۹، ۱۲، ؟", listOf("۱۴", "۱۵", "۱۶", "۱۸"), 1),
        Triple("۱، ۴، ۹، ۱۶، ؟", listOf("۲۰", "۲۴", "۲۵", "۳۶"), 2),
        Triple("۵، ۱۰، ۲۰، ۴۰، ؟", listOf("۴۵", "۶۰", "۷۰", "۸۰"), 3)
    )
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var done by remember { mutableStateOf(false) }
    val p = patterns[index]
    ETitle("کشف الگو", "رابطه میان عددها را پیدا کن؛ این بازی استدلال را تمرین می‌دهد.")
    ECard("دنباله را کامل کن", p.first, EPink)
    p.second.forEachIndexed { i, option ->
        OutlinedButton(onClick = { if (!done) { selected = i; done = true } }, modifier = Modifier.fillMaxWidth()) { Text(option) }
    }
    if (done) {
        ECard(if (selected == p.third) "الگو را درست پیدا کردی" else "پاسخ درست: \${p.second[p.third]}", "به فاصله یا رابطه میان هر دو عدد پیاپی توجه کن.", EGreen)
        Button(onClick = { index = (index + 1) % patterns.size; selected = -1; done = false }, modifier = Modifier.fillMaxWidth()) { Text("الگوی بعدی") }
    }
}

@Composable private fun EMathGame() {
    var a by remember { mutableIntStateOf(7) }
    var b by remember { mutableIntStateOf(6) }
    var op by remember { mutableStateOf("+") }
    var selected by remember { mutableIntStateOf(-1) }
    var done by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    val answer = when (op) { "+" -> a + b; "−" -> a - b; "×" -> a * b; else -> a + b }
    val options = listOf(answer, answer + 2, answer - 1, answer + 5).distinct().take(4).sorted()
    ETitle("محاسبه ذهنی", "پاسخ را در ذهن پیدا کن؛ سپس گزینه درست را انتخاب کن.")
    ECard("امتیاز: $score", "$a $op $b = ؟", EAmber)
    options.forEach { value ->
        OutlinedButton(onClick = { if (!done) { selected = value; done = true; if (value == answer) score++ } }, modifier = Modifier.fillMaxWidth()) { Text(value.toString()) }
    }
    if (done) {
        ECard(if (selected == answer) "محاسبه درست بود" else "پاسخ درست: $answer", "برای دقت بیشتر، ابتدا عمل ریاضی را تشخیص بده و بعد محاسبه را انجام بده.", EGreen)
        Button(onClick = { a = (3..18).random(); b = (2..12).random(); op = listOf("+", "−", "×").random(); selected = -1; done = false }, modifier = Modifier.fillMaxWidth()) { Text("مسئله تازه") }
    }
}

@Composable private fun EChoiceGame() {
    val cases = listOf(
        Triple("دوستت با احترام می‌گوید رفتارت کسی را ناراحت کرده است. چه می‌کنی؟", listOf("فوراً عصبانی می‌شوم", "گوش می‌دهم و ماجرا را بررسی می‌کنم", "دوستی را قطع می‌کنم"), 1),
        Triple("برای هدفی مهم تلاش می‌کنی اما نتیجه دیر به دست می‌آید. چه می‌کنی؟", listOf("همه چیز را رها می‌کنم", "دیگران را مقصر می‌دانم", "دعا می‌کنم، علت را می‌سنجم و برنامه را اصلاح می‌کنم"), 2),
        Triple("متوجه اشتباه خود شده‌ای. کدام واکنش بهتر است؟", listOf("پنهان‌کردن آن", "پذیرش و جبران", "سرزنش بی‌پایان خود"), 1),
        Triple("کسی پیشنهادی متفاوت می‌دهد. چه می‌کنی؟", listOf("دلیلش را می‌شنوم و می‌سنجم", "بدون شنیدن رد می‌کنم", "فقط به جایگاه او نگاه می‌کنم"), 0),
        Triple("پس از موفقیت چه رفتاری نشانه رشد است؟", listOf("غرور و توقف یادگیری", "نادیده‌گرفتن کمک دیگران", "شکرگزاری و استفاده خیر از توانایی"), 2)
    )
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var done by remember { mutableStateOf(false) }
    val c = cases[index]
    ETitle("تصمیم خردمندانه", "در موقعیت‌های روزمره، انتخابی هماهنگ با سه کلید حدیث پیدا کن.")
    ECard("موقعیت", c.first, EBlue)
    c.second.forEachIndexed { i, choice ->
        Card(onClick = { if (!done) { selected = i; done = true } }, colors = CardDefaults.cardColors(containerColor = if (selected == i) EPink else Color.White), shape = RoundedCornerShape(13.dp)) {
            Text(choice, Modifier.fillMaxWidth().padding(13.dp), color = EInk, fontSize = 13.sp)
        }
    }
    if (done) {
        ECard(if (selected == c.third) "انتخاب هماهنگ با حدیث" else "بهترین انتخاب را بررسی کن", "در این موقعیت، شنیدن، سنجیدن، مسئولیت‌پذیری و تلاش همراه با توکل به تصمیم بهتر کمک می‌کنند.", EGreen)
        Button(onClick = { index = (index + 1) % cases.size; selected = -1; done = false }, modifier = Modifier.fillMaxWidth()) { Text("موقعیت بعدی") }
    }
}

@Composable private fun EFocusGame() {
    val symbols = listOf("●", "◆", "▲", "■", "★", "♥")
    var target by remember { mutableStateOf("★") }
    var tiles by remember { mutableStateOf(List(16) { symbols.random() }) }
    var score by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("نماد هدف را در جدول پیدا کن.") }
    fun next() {
        target = symbols.random()
        val items = MutableList(16) { symbols.filter { it != target }.random() }
        items[(0..15).random()] = target
        tiles = items.shuffled()
        message = "مرحله تازه؛ با دقت نگاه کن."
    }
    ETitle("تمرکز دیداری", "نماد هدف را میان شکل‌های دیگر پیدا کن؛ دقت و توجه انتخابی را تمرین بده.")
    ECard("نماد هدف: $target", "روی خانه‌ای بزن که دقیقاً همین شکل را دارد.", EAmber)
    Text("امتیاز: $score", color = EPurple, fontWeight = FontWeight.Bold)
    tiles.chunked(4).forEach { line ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            line.forEach { symbol ->
                Card(modifier = Modifier.weight(1f), onClick = { if (symbol == target) { score++; next() } else message = "این نماد هدف نبود؛ دوباره بررسی کن." }, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp)) {
                    Box(Modifier.fillMaxWidth().height(58.dp), contentAlignment = Alignment.Center) { Text(symbol, color = EPurple, fontSize = 25.sp) }
                }
            }
        }
    }
    Text(message, color = ETeal, fontWeight = FontWeight.Bold)
    OutlinedButton(onClick = { score = 0; next() }, modifier = Modifier.fillMaxWidth()) { Text("شروع دوباره") }
}

@Composable private fun EPairsGame() {
    val icons = listOf("🌱", "📖", "🤲", "💡")
    var cards by remember { mutableStateOf((icons + icons).shuffled()) }
    var opened by remember { mutableStateOf(emptyList<Int>()) }
    var matched by remember { mutableStateOf(emptySet<Int>()) }
    var moves by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("دو کارت هم‌شکل را پیدا کن.") }
    ETitle("جفت‌یابی حافظه", "جای نمادها را به خاطر بسپار و کارت‌های مشابه را پیدا کن.")
    Text("حرکت‌ها: $moves  •  جفت‌های پیدا شده: \${matched.size / 2} از ۴", color = EPurple, fontWeight = FontWeight.Bold)
    cards.chunked(4).forEachIndexed { rowIndex, row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            row.forEachIndexed { colIndex, symbol ->
                val index = rowIndex * 4 + colIndex
                val visible = index in opened || index in matched
                Card(modifier = Modifier.weight(1f), onClick = {
                    if (index !in matched && index !in opened && opened.size < 2) {
                        val now = opened + index
                        opened = now
                        if (now.size == 2) {
                            moves++
                            if (cards[now[0]] == cards[now[1]]) { matched = matched + now; opened = emptyList(); message = "یک جفت پیدا شد!" }
                            else message = "دو کارت متفاوت‌اند؛ جای آن‌ها را به خاطر بسپار."
                        }
                    }
                }, colors = CardDefaults.cardColors(containerColor = if (visible) EGreen else EPink), shape = RoundedCornerShape(13.dp)) {
                    Box(Modifier.fillMaxWidth().height(65.dp), contentAlignment = Alignment.Center) { Text(if (visible) symbol else "؟", fontSize = 25.sp) }
                }
            }
        }
    }
    Text(message, color = ETeal, fontSize = 12.sp)
    if (opened.size == 2 && opened.none { it in matched }) {
        OutlinedButton(onClick = { opened = emptyList() }, modifier = Modifier.fillMaxWidth()) { Text("پنهان کردن کارت‌ها و ادامه") }
    }
    if (matched.size == 8) ECard("آفرین!", "همه جفت‌ها را در $moves حرکت پیدا کردی. دور بعد تعداد حرکت‌ها را کمتر کن.", EAmber)
    OutlinedButton(onClick = { cards = (icons + icons).shuffled(); opened = emptyList(); matched = emptySet(); moves = 0; message = "دور تازه آغاز شد." }, modifier = Modifier.fillMaxWidth()) { Text("شروع دوباره") }
}

private fun eDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
private fun eLoadDone(prefs: android.content.SharedPreferences, date: String) = (0..6).map { prefs.getBoolean("challenge_\${date}_done_\${it}", false) }
private fun eLoadNotes(prefs: android.content.SharedPreferences, date: String) = (0..6).map { prefs.getString("challenge_\${date}_note_\${it}", "") ?: "" }

private data class ChallengeNote(val id: String, val text: String, val locked: Boolean)

private fun eJalaliDisplay(dateKey: String): String {
    return try {
        val p = dateKey.split("-")
        val gy = p[0].toInt(); val gm = p[1].toInt(); val gd = p[2].toInt()
        val gdm = intArrayOf(0,31,59,90,120,151,181,212,243,273,304,334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 + gd + gdm[gm - 1]
        var jy = -1595 + 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461); days %= 1461
        if (days > 365) { jy += (days - 1) / 365; days = (days - 1) % 365 }
        val jm = if (days < 186) 1 + days / 31 else 7 + (days - 186) / 30
        val jd = if (days < 186) 1 + days % 31 else 1 + (days - 186) % 30
        val months = listOf("", "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور", "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند")
        "$jd ${months[jm]} $jy"
    } catch (_: Exception) { dateKey }
}

@Composable
fun ExpandedWeekScreen(checked: List<Boolean>, notes: List<String>, onToggle: (Int, Boolean) -> Unit, onNote: (Int, String) -> Unit, onSave: (Int) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("saadat_local", Context.MODE_PRIVATE) }
    val today = remember { eDate() }
    var selectedDate by remember { mutableStateOf(today) }
    var flags by remember { mutableStateOf(eLoadDone(prefs, today)) }
    var entries by remember { mutableStateOf(eLoadNotes(prefs, today)) }
    var savedDates by remember { mutableStateOf(prefs.all.keys.filter { it.startsWith("challenge_date_") }.map { it.removePrefix("challenge_date_") }.sortedDescending()) }
    var noteRefresh by remember { mutableIntStateOf(0) }
    var extraDrafts by remember(selectedDate) { mutableStateOf(List(7) { "" }) }
    val titles = listOf("شناخت توفیق الهی", "تمرین شکرگزاری", "تلاش همراه با توکل", "شناخت توانایی‌ها", "محاسبه نفس مهربانانه", "شنیدن نصیحت خیرخواهانه", "مرور سه کلید")
    val details = listOf("برای یک کار خوب دعا کن و یک قدم عملی بردار.", "سه نعمت یا فرصت امروز را به یاد بیاور.", "یک هدف را به قدم‌های کوچک تقسیم کن.", "یکی از توانایی‌هایت را برای کار خیر به کار ببر.", "رفتار امروزت را بدون تحقیر خود مرور کن و راه جبران را بیاب.", "به یک راهنمایی گوش بده و درستی آن را بسنج.", "سه خصلت حدیث را مرور و یک عادت خوب انتخاب کن.")
    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        ETitle("چالش هفت‌روزه", "یادداشت‌های هر روز جداگانه ذخیره می‌شوند؛ می‌توانی آن‌ها را قفل کنی یا حذف کنی.")
        ECard("تاریخ دوره انتخاب‌شده", eJalaliDisplay(selectedDate), EBlue)
        Text("پیشرفت این دوره: ${flags.count { it }} از ۷ روز", color = EPurple, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(progress = { flags.count { it } / 7f }, modifier = Modifier.fillMaxWidth().height(8.dp), color = ETeal)
        if (savedDates.isNotEmpty()) {
            Text("دوره‌های ذخیره‌شده:", color = EInk, fontWeight = FontWeight.Bold)
            savedDates.forEach { date ->
                OutlinedButton(onClick = { selectedDate = date; flags = eLoadDone(prefs, date); entries = eLoadNotes(prefs, date); extraDrafts = List(7) { "" } }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (date == selectedDate) "● ${eJalaliDisplay(date)} (انتخاب‌شده)" else eJalaliDisplay(date))
                }
            }
        }
        if (selectedDate != today) Button(onClick = { selectedDate = today; flags = eLoadDone(prefs, today); entries = eLoadNotes(prefs, today); extraDrafts = List(7) { "" } }, modifier = Modifier.fillMaxWidth()) { Text("بازگشت به دوره امروز") }
        titles.forEachIndexed { i, title ->
            val extraPrefix = "challenge_note:$selectedDate:$i:"
            val extraNotes = remember(selectedDate, noteRefresh, i) {
                prefs.all.keys.filter { it.startsWith(extraPrefix) && it.endsWith(":text") }.mapNotNull { key ->
                    val id = key.removePrefix(extraPrefix).removeSuffix(":text")
                    val value = prefs.getString(key, null) ?: return@mapNotNull null
                    ChallengeNote(id, value, prefs.getBoolean("$extraPrefix$id:locked", false))
                }.sortedBy { it.id }
            }
            Card(colors = CardDefaults.cardColors(containerColor = if (flags[i]) EGreen else Color.White), shape = RoundedCornerShape(15.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(flags[i], onCheckedChange = { value -> flags = flags.toMutableList().also { it[i] = value }; prefs.edit().putBoolean("challenge_${selectedDate}_done_$i", value).apply() })
                        Column(Modifier.weight(1f)) {
                            Text("روز ${i + 1}: $title", color = EInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(details[i], color = Color(0xFF77718D), fontSize = 11.sp, lineHeight = 18.sp)
                        }
                    }
                    OutlinedTextField(value = entries[i], onValueChange = { value -> entries = entries.toMutableList().also { it[i] = value } }, modifier = Modifier.fillMaxWidth().height(100.dp), label = { Text("یادداشت اصلی روز ${i + 1}") }, placeholder = { Text("تجربه، آموخته یا تصمیم امروزت را بنویس...") })
                    Button(onClick = {
                        prefs.edit().putString("challenge_${selectedDate}_note_$i", entries[i])
                            .putBoolean("challenge_${selectedDate}_done_$i", flags[i])
                            .putBoolean("challenge_date_$selectedDate", true).apply()
                        savedDates = (savedDates + selectedDate).distinct().sortedDescending()
                        onSave(i)
                    }, modifier = Modifier.fillMaxWidth()) { Text("ذخیره روز ${i + 1}") }
                    if (extraNotes.isNotEmpty()) Text("یادداشت‌های اضافه (${extraNotes.size})", color = EInk, fontWeight = FontWeight.Bold)
                    extraNotes.forEach { entry ->
                        Card(colors = CardDefaults.cardColors(containerColor = if (entry.locked) EAmber else EBlue), shape = RoundedCornerShape(10.dp)) {
                            Column(Modifier.fillMaxWidth().padding(9.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(entry.text, color = EInk, fontSize = 12.sp, lineHeight = 20.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { prefs.edit().putBoolean("$extraPrefix${entry.id}:locked", !entry.locked).apply(); noteRefresh++ }, modifier = Modifier.weight(1f)) { Text(if (entry.locked) "بازکردن قفل" else "قفل یادداشت") }
                                    OutlinedButton(onClick = { if (!entry.locked) { prefs.edit().remove("$extraPrefix${entry.id}:text").remove("$extraPrefix${entry.id}:locked").apply(); noteRefresh++ } }, enabled = !entry.locked, modifier = Modifier.weight(1f)) { Text("حذف") }
                                }
                            }
                        }
                    }
                    OutlinedTextField(value = extraDrafts[i], onValueChange = { value -> extraDrafts = extraDrafts.toMutableList().also { it[i] = value } }, modifier = Modifier.fillMaxWidth(), label = { Text("یادداشت دیگر برای روز ${i + 1}") })
                    OutlinedButton(onClick = {
                        val id = System.currentTimeMillis().toString()
                        prefs.edit().putString("$extraPrefix$id:text", extraDrafts[i].trim()).putBoolean("$extraPrefix$id:locked", false).putBoolean("challenge_date_$selectedDate", true).apply()
                        extraDrafts = extraDrafts.toMutableList().also { it[i] = "" }
                        savedDates = (savedDates + selectedDate).distinct().sortedDescending()
                        noteRefresh++
                    }, enabled = extraDrafts[i].isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("ذخیره یادداشت جداگانه") }
                }
            }
        }
    }
}
