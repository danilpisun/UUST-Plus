package ru.sfuust.plus.ui

import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

private val Bg = Color(0xFF0A0F1D)
private val Card = Color(0xFF141D30)
private val Accent = Color(0xFFA8B5FF)
private const val HOME = "https://edu.str.uust.ru/"

@Composable
fun AppScreen() {
    val context = LocalContext.current
    var webView by remember { mutableStateOf<WebView?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }
    var tab by remember { mutableIntStateOf(0) }

    BackHandler(enabled = tab == 0 && webView?.canGoBack() == true) {
        webView?.goBack()
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Accent, background = Bg, surface = Card,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Bg,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("УУНиТ Plus")
                            Text(
                                if (tab == 0) "Официальное расписание" else "Настройки",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.LightGray
                            )
                        }
                    },
                    actions = {
                        if (tab == 0) {
                            IconButton(onClick = {
                                error = false
                                loading = true
                                webView?.reload()
                            }) { Icon(Icons.Default.Refresh, "Обновить") }
                            IconButton(onClick = {
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(HOME))) }
                            }) { Icon(Icons.Default.OpenInBrowser, "Открыть в браузере") }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Card, titleContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Card) {
                    NavigationBarItem(
                        selected = tab == 0, onClick = { tab = 0 },
                        icon = { Icon(Icons.Default.CalendarMonth, null) },
                        label = { Text("Расписание") }
                    )
                    NavigationBarItem(
                        selected = tab == 1, onClick = { tab = 1 },
                        icon = { Icon(Icons.Default.Settings, null) },
                        label = { Text("О приложении") }
                    )
                }
            }
        ) { padding ->
            if (tab == 0) {
                Box(Modifier.fillMaxSize().padding(padding)) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.useWideViewPort = true
                                settings.loadWithOverviewMode = true
                                webChromeClient = WebChromeClient()
                                webViewClient = object : WebViewClient() {
                                    override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                        loading = true
                                        error = false
                                    }
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        loading = false
                                    }
                                    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                                        val uri = Uri.parse(url ?: return false)
                                        if (uri.scheme == "https" && uri.host?.endsWith("uust.ru") == true) return false
                                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                                        return true
                                    }
                                    override fun onReceivedError(
                                        view: WebView?, request: android.webkit.WebResourceRequest?,
                                        err: android.webkit.WebResourceError?
                                    ) {
                                        if (request?.isForMainFrame == true) {
                                            loading = false
                                            error = true
                                        }
                                    }
                                }
                                loadUrl(HOME)
                                webView = this
                            }
                        },
                        update = { webView = it }
                    )
                    if (loading) LinearProgressIndicator(
                        Modifier.fillMaxWidth().align(Alignment.TopCenter),
                        color = Accent
                    )
                    if (error) {
                        Column(
                            Modifier.align(Alignment.Center).padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Не удалось загрузить расписание", color = Color.White)
                            Spacer(Modifier.height(8.dp))
                            Text("Проверь подключение к интернету и попробуй ещё раз.", color = Color.LightGray)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = {
                                error = false
                                loading = true
                                webView?.reload()
                            }) { Text("Повторить") }
                        }
                    }
                }
            } else {
                Column(
                    Modifier.fillMaxSize().padding(padding).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("УУНиТ Plus", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text("Версия 1.2", color = Accent)
                    Text(
                        "Приложение открывает официальное расписание Уфимского университета науки и технологий. " +
                            "Для актуальных данных требуется подключение к интернету.",
                        color = Color.LightGray
                    )
                    Button(onClick = { tab = 0 }) { Text("К расписанию") }
                }
            }
        }
    }
}
