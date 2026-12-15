package space.elsai.pocket

import android.content.Intent
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private val Background = Color(0xFF0D0F12)
private val Surface = Color(0xFF1B1E23)
private val Secondary = Color(0xFFA3A7AE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val displayManager = getSystemService(DisplayManager::class.java)
        val motionEnabled = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color.White, onPrimary = Color.Black, background = Background, surface = Surface, onSurface = Color.White)) {
                PocketScreen(
                    motionEnabled = motionEnabled,
                    discover = { displayManager.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION).size },
                    openWeb = {
                        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://elsai.space"))); true }
                        catch (_: android.content.ActivityNotFoundException) { false }
                    }
                )
            }
        }
    }
}

internal fun healthState(status: Int): Int = if (status == 200) 1 else 2

private suspend fun checkHealth(): Int = withContext(Dispatchers.IO) {
    try {
        val conn = URL("https://elsai.space/api/health").openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.instanceFollowRedirects = false
            conn.requestMethod = "GET"
            healthState(conn.responseCode)
        } finally { conn.disconnect() }
    } catch (_: java.io.IOException) { 3 }
}

@Composable
fun PocketScreen(motionEnabled: Boolean, discover: () -> Int, openWeb: () -> Boolean) {
    var arabic by rememberSaveable { mutableStateOf(false) }
    var rear by rememberSaveable { mutableStateOf(false) }
    var count by rememberSaveable { mutableStateOf<Int?>(null) }
    var status by rememberSaveable { mutableIntStateOf(0) }
    var checking by remember { mutableStateOf(false) }
    var browserError by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun t(en: String, ar: String) = if (arabic) ar else en
    val scale = if (motionEnabled) {
        val transition = rememberInfiniteTransition(label = "EL Orb")
        val value by transition.animateFloat(0.96f, 1.13f, infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
        value
    } else 1f
    CompositionLocalProvider(LocalLayoutDirection provides if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Background).systemBarsPadding(), contentAlignment = Alignment.Center) {
            val compact = rear || maxWidth < 390.dp
            Column(Modifier.widthIn(max = if (compact) 320.dp else 520.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(if (compact) 14.dp else 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 20.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("EL AI", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { arabic = !arabic }) { Text(if (arabic) "EN" else "عربي") }
                }
                FilterChip(selected = rear, onClick = { rear = !rear }, label = { Text(t("Rear preview", "معاينة خلفية")) })
                Text(if (rear) t("SIMULATED REAR / M0", "محاكاة خلفية / M0") else "POCKET / M0", color = Secondary, fontSize = 11.sp)
                Box(Modifier.size(if (compact) 72.dp else 116.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.matchParentSize().scale(scale).border(1.dp, Secondary.copy(alpha = .35f), CircleShape))
                    Box(Modifier.matchParentSize().background(Surface, CircleShape), contentAlignment = Alignment.Center) {
                        Text("EL", fontSize = if (compact) 26.sp else 40.sp)
                    }
                }
                Text(t("Intelligence in your pocket.", "الذكاء في جيبك."), fontSize = if (compact) 21.sp else 28.sp, textAlign = TextAlign.Center)
                Text(t("Native interface preview. Chat opens in the browser.", "معاينة للواجهة. المحادثة تفتح في المتصفح."), color = Secondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                Button(onClick = { browserError = !openWeb() }, modifier = Modifier.fillMaxWidth()) { Text(t("Open EL.ai", "افتح EL.ai")) }
                if (browserError) Text(t("No browser available", "لا يوجد متصفح متاح"), color = Secondary)
                OutlinedButton(onClick = {
                    checking = true
                    scope.launch { try { status = checkHealth() } finally { checking = false } }
                }, enabled = !checking, modifier = Modifier.fillMaxWidth()) { Text(if (checking) t("Checking…", "جار الفحص…") else t("Check service", "فحص الخدمة")) }
                Text(when(status) {
                    1 -> t("Service ready", "الخدمة جاهزة")
                    2 -> t("Service not ready", "الخدمة غير جاهزة")
                    3 -> t("Connection failed", "تعذر الاتصال")
                    else -> t("Not checked", "لم يتم الفحص")
                }, color = Secondary, fontSize = 12.sp)
                OutlinedButton(onClick = { count = discover() }, modifier = Modifier.fillMaxWidth()) { Text(t("Discover displays", "اكتشاف الشاشات")) }
                count?.let { Text(t("Presentation displays: ", "شاشات العرض: ") + it, color = Secondary, fontSize = 12.sp) }
                Text(t("Discovery does not verify Xiaomi rear-screen access.", "الاكتشاف لا يثبت إمكانية الوصول لشاشة شاومي الخلفية."), color = Secondary, fontSize = 11.sp, textAlign = TextAlign.Center)
                Text(t("Founded by Eng. Ali Raed", "تأسيس المهندس علي رائد"), color = Secondary, fontSize = 11.sp)
            }
        }
    }
}
