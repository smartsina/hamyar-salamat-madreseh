package ir.hormozgan.salamat.hamyar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hormozgan.salamat.hamyar.data.FirstAidScenario
import ir.hormozgan.salamat.hamyar.data.HealthRepository
import ir.hormozgan.salamat.hamyar.ui.theme.HamyarSalamatTheme
import kotlin.math.pow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                HamyarSalamatTheme {
                    HamyarSalamatApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HamyarSalamatApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAboutDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "همیار سلامت مدرسه",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "هرمزگان، سرزمین سلامت و نشاط",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = { showAboutDialog = true }) {
                        Icon(Icons.Default.Info, contentDescription = "درباره برنامه")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("خانه") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.MedicalServices, contentDescription = null) },
                    label = { Text("کمک‌های اولیه") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.MonitorHeart, contentDescription = null) },
                    label = { Text("ابزار سلامت") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Quiz, contentDescription = null) },
                    label = { Text("آزمونک") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(onNavigate = { selectedTab = it })
                1 -> FirstAidScreen()
                2 -> HealthToolsScreen()
                3 -> QuizScreen()
            }
        }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            icon = {
                Icon(
                    Icons.Default.Verified,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "درباره همیار سلامت مدرسه",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اپلیکیشن آموزشی، آفلاین و تعاملی ویژه سفیران سلامت، دانش‌آموزان و معلمان گرامی.",
                        fontSize = 13.sp
                    )
                    HorizontalDivider()
                    Text(
                        text = "تهیه و تولید:",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 14.sp
                    )
                    Text("• محمد رضا حسنی پور", fontWeight = FontWeight.Medium)
                    Text("• محسن قهرمانی", fontWeight = FontWeight.Medium)
                    HorizontalDivider()
                    Text(
                        text = "ویژه جشنواره تولید اپلیکیشن‌های آموزشی\nمعاونت تربیت‌بدنی و سلامت اداره‌کل آموزش‌وپرورش استان هرمزگان",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showAboutDialog = false }) {
                    Text("بستن")
                }
            }
        )
    }
}

@Composable
fun HomeScreen(onNavigate: (Int) -> Unit) {
    var tipIndex by remember { mutableIntStateOf(0) }
    val tips = HealthRepository.dailyTips

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF00796B), Color(0xFF0288D1))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "به همیار سلامت مدرسه خوش آمدید",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                    Text(
                        text = "راهنمای جیبی کمک‌های اولیه، تغذیه سالم و آموزش سفیران سلامت مدارس استان هرمزگان",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Daily Health Tip Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = Color(0xFFF57C00)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "نکته طلایی سلامت امروز",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF004D40)
                        )
                    }
                    TextButton(onClick = { tipIndex = (tipIndex + 1) % tips.size }) {
                        Text("نکته بعدی")
                    }
                }
                Text(
                    text = tips[tipIndex],
                    fontSize = 14.sp,
                    color = Color(0xFF1A202C)
                )
            }
        }

        Text(
            text = "دسترسی سریع",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        QuickActionCard(
            title = "سناریوهای کمک‌های اولیه",
            subtitle = "گرمازدگی، خون‌دماغ، پیچ‌خوردگی مچ پا و سوختگی",
            icon = Icons.Default.MedicalServices,
            color = Color(0xFFD32F2F),
            onClick = { onNavigate(1) }
        )

        QuickActionCard(
            title = "محاسبه‌گر BMI و نیاز آب روزانه",
            subtitle = "بررسی شاخص توده بدنی و راهنمای بوفه سالم مدرسه",
            icon = Icons.Default.MonitorHeart,
            color = Color(0xFF0288D1),
            onClick = { onNavigate(2) }
        )

        QuickActionCard(
            title = "آزمونک و گواهینامه سفیر سلامت",
            subtitle = "دانش خود را بسنجید و گواهینامه دیجیتال بگیرید",
            icon = Icons.Default.EmojiEvents,
            color = Color(0xFFF57C00),
            onClick = { onNavigate(3) }
        )

        // Footer Credits
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "سازندگان: محمد رضا حسنی پور و محسن قهرمانی",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "معاونت تربیت‌بدنی و سلامت اداره‌کل آموزش‌وپرورش استان هرمزگان",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(text = subtitle, fontSize = 12.sp, color = Color.Gray)
            }
            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Color.Gray)
        }
    }
}

@Composable
fun FirstAidScreen() {
    var selectedScenario by remember { mutableStateOf<FirstAidScenario?>(null) }

    if (selectedScenario == null) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "راهنمای قدم‌به‌قدم کمک‌های اولیه",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "برای مشاهده اقدامات صحیح و کارهای ممنوعه، روی هر مورد بزنید:",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
            items(HealthRepository.firstAidScenarios) { scenario ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedScenario = scenario }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocalHospital,
                            contentDescription = null,
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(scenario.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(scenario.subtitle, fontSize = 12.sp, color = Color.Gray)
                        }
                        Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Color.Gray)
                    }
                }
            }
        }
    } else {
        val scenario = selectedScenario!!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = { selectedScenario = null }) {
                Icon(Icons.Default.ArrowForward, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("بازگشت به لیست")
            }

            Text(scenario.title, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text(scenario.subtitle, fontSize = 13.sp, color = Color.Gray)

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "✅ اقدامات صحیح (قدم‌به‌قدم):",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                    scenario.steps.forEachIndexed { index, step ->
                        Text("${index + 1}. $step", fontSize = 14.sp)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "❌ کارهای ممنوعه (انجام ندهید):",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC62828)
                    )
                    scenario.donts.forEach { dont ->
                        Text("• $dont", fontSize = 14.sp)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFE65100))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(scenario.emergencyNote, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun HealthToolsScreen() {
    var weightText by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }
    var bmiResult by remember { mutableStateOf<String?>(null) }
    var waterResult by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("محاسبه‌گر شاخص توده بدنی (BMI) و آب روزانه", fontWeight = FontWeight.Bold, fontSize = 17.sp)

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("وزن (کیلوگرم) - مثلاً 55") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = heightText,
                    onValueChange = { heightText = it },
                    label = { Text("قد (سانتی‌متر) - مثلاً 165") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val w = weightText.toDoubleOrNull()
                        val hCm = heightText.toDoubleOrNull()
                        if (w != null && hCm != null && w > 0 && hCm > 0) {
                            val hM = hCm / 100.0
                            val bmi = w / hM.pow(2)
                            val status = when {
                                bmi < 18.5 -> "کم‌وزن (نیاز به تغذیه مقوی‌تر)"
                                bmi < 25.0 -> "نرمال و ایده‌آل"
                                bmi < 30.0 -> "اضافه‌وزن (افزایش تحرک و اصلاح تغذیه)"
                                else -> "چاقی (مشاوره با پزشک یا مراقب سلامت)"
                            }
                            bmiResult = String.format("شاخص BMI شما: %.1f\nوضعیت: %s", bmi, status)
                            val waterLiters = (w * 0.035) + 0.4 // +0.4L for Hormozgan warm climate
                            waterResult = String.format(
                                "نیاز روزانه آب در اقلیم هرمزگان: حدود %.1f لیتر (معادل %d لیوان)",
                                waterLiters,
                                (waterLiters * 4).toInt()
                            )
                        } else {
                            bmiResult = "لطفاً وزن و قد معتبر وارد کنید."
                            waterResult = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("محاسبه کن")
                }

                bmiResult?.let {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(it, fontWeight = FontWeight.Bold, color = Color(0xFF004D40))
                            waterResult?.let { w ->
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(w, fontSize = 13.sp, color = Color(0xFF01579B))
                            }
                        }
                    }
                }
            }
        }

        Text("راهنمای بوفه سالم مدرسه", fontWeight = FontWeight.Bold, fontSize = 17.sp)
        HealthRepository.buffetItems.forEach { item ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (item.isHealthy) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (item.isHealthy) Icons.Default.CheckCircle else Icons.Default.Cancel,
                        contentDescription = null,
                        tint = if (item.isHealthy) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(item.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(item.reason, fontSize = 12.sp, color = Color.DarkGray)
                    }
                }
            }
        }
    }
}

@Composable
fun QuizScreen() {
    val questions = HealthRepository.quizQuestions
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var showExplanation by remember { mutableStateOf(false) }
    var quizFinished by remember { mutableStateOf(false) }
    var studentName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!quizFinished) {
            val q = questions[currentIndex]
            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / questions.size },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "سؤال ${currentIndex + 1} از ${questions.size}",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(text = q.question, fontWeight = FontWeight.Bold, fontSize = 17.sp)

            q.options.forEachIndexed { idx, option ->
                val bgColor = when {
                    !showExplanation -> Color.White
                    idx == q.correctIndex -> Color(0xFFC8E6C9)
                    idx == selectedOption -> Color(0xFFFFCDD2)
                    else -> Color.White
                }
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = bgColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !showExplanation) {
                            selectedOption = idx
                            showExplanation = true
                            if (idx == q.correctIndex) score++
                        }
                ) {
                    Text(
                        text = option,
                        modifier = Modifier.padding(16.dp),
                        fontSize = 14.sp
                    )
                }
            }

            if (showExplanation) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💡 ${q.explanation}",
                        modifier = Modifier.padding(12.dp),
                        fontSize = 13.sp
                    )
                }
                Button(
                    onClick = {
                        if (currentIndex + 1 < questions.size) {
                            currentIndex++
                            selectedOption = -1
                            showExplanation = false
                        } else {
                            quizFinished = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (currentIndex + 1 < questions.size) "سؤال بعدی" else "مشاهده نتیجه و گواهینامه")
                }
            }
        } else {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFFF57C00),
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "گواهینامه دیجیتال سفیر سلامت",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF004D40)
                    )
                    Text(
                        text = "امتیاز شما: $score از ${questions.size}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { studentName = it },
                        label = { Text("نام و نام خانوادگی خود را بنویسید") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (studentName.isNotBlank()) {
                        Text(
                            text = "بدینوسیله گواهی می‌شود «$studentName» آزمون همیار سلامت مدرسه را با موفقیت به پایان رساند.",
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF00695C)
                        )
                    }
                    Button(
                        onClick = {
                            currentIndex = 0
                            score = 0
                            selectedOption = -1
                            showExplanation = false
                            quizFinished = false
                        }
                    ) {
                        Text("شروع مجدد آزمون")
                    }
                }
            }
        }
    }
}
