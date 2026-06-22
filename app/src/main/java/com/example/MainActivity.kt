package com.example

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.view.ViewGroup
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.drawBehind
import com.example.ui.theme.*
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable premium modern Edge-To-Edge drawing support
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigationContainer()
                }
            }
        }
    }
}

// App configuration and deep brand variables
const val TARGET_URL = "https://zyperix.com/dashboard"

enum class AppScreen {
    SPLASH,
    WEB_HUD
}

/**
 * Custom check to identify if the current device has valid Internet connectivity.
 */
fun isNetworkConnected(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val activeNetwork = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
    return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
           capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
           capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
}

@Composable
fun AppNavigationContainer() {
    var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }

    Crossfade(
        targetState = currentScreen,
        animationSpec = tween(durationMillis = 600, easing = LinearOutSlowInEasing),
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            AppScreen.SPLASH -> SplashScreen(onSplashFinished = { currentScreen = AppScreen.WEB_HUD })
            AppScreen.WEB_HUD -> WebHudScreen()
        }
    }
}

/**
 * Gorgeous branding startup slide that animates a loading progression
 * and establishes Zyperix colors before entering the main hybrid app view.
 */
@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {
    var animateStart by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        animateStart = true
        // Animate progression smoothly over 1.8 seconds
        val steps = 100
        for (i in 1..steps) {
            progress = i / 100f
            delay(15)
        }
        delay(200) // visual hold
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CyberDarkBg, Color(0xFF0F172A))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Aesthetic matrix mesh vector backgrounds
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Stylized glowing Cyber Z-logo emblem
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, Brush.linearGradient(listOf(CyberPrimary, CyberSecondary)), RoundedCornerShape(24.dp))
                    .background(CyberSurface)
                    .testTag("splash_logo"),
                contentAlignment = Alignment.Center
            ) {
                // Outer cyber glow canvas
                Text(
                    text = "Z",
                    fontFamily = FontFamily.SansSerif,
                    style = TextStyle(
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Black,
                        brush = Brush.linearGradient(
                            colors = listOf(CyberPrimary, CyberAccent)
                        )
                    )
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Premium Gradient Display Heading
            Text(
                text = "ZYPERIX",
                fontFamily = FontFamily.SansSerif,
                style = TextStyle(
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 6.sp,
                    brush = Brush.linearGradient(
                        colors = listOf(CyberPrimary, CyberSecondary)
                    )
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "CLIENT SOLUTIONS HUB",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CyberMuted,
                letterSpacing = 4.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Modern linear cyan loading slider
            Column(
                modifier = Modifier.width(180.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    color = CyberPrimary,
                    trackColor = CyberBorder
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "SYNCING CLIENT CHANNELS...",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberPrimary.copy(alpha = 0.8f),
                    letterSpacing = 1.sp
                )
            }
        }

        // Footer copyright branding labels
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = "POWERED BY ZPX SOLUTIONS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = CyberMuted,
                letterSpacing = 2.sp
            )
        }
    }
}

/**
 * Native wrapper container for the live dashboard.
 * Houses the toolbar engine, loading indicators, and the system Back press intercept.
 */
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebHudScreen() {
    val context = LocalContext.current
    val clipManager = LocalClipboardManager.current
    
    // Web load status states
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var currentUrl by remember { mutableStateOf(TARGET_URL) }
    var isLoading by remember { mutableStateOf(true) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var hasError by remember { mutableStateOf(false) }
    var isDisconnected by remember { mutableStateOf(!isNetworkConnected(context)) }

    // Navigation state monitoring
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }

    // System Back Handler: Browses back natively inside web history wrapper instead of exiting
    BackHandler(enabled = canGoBack) {
        webViewRef?.goBack()
    }

    // Direct check of connection on startup
    LaunchedEffect(Unit) {
        if (!isNetworkConnected(context)) {
            isDisconnected = true
            isLoading = false
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberDarkBg),
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "ZYPERIX SOLUTION",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberPrimary,
                            letterSpacing = 4.sp
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = CyberSurface,
                        titleContentColor = CyberPrimary
                    )
                )

                // Precise linear page loading indicator aligned with progress
                AnimatedVisibility(
                    visible = isLoading,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    LinearProgressIndicator(
                        progress = { loadProgress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = CyberAccent,
                        trackColor = CyberBorder
                    )
                }
            }
        },
        bottomBar = {
            // Elegant footer decoration for high visual density
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberSurface)
                    .navigationBarsPadding()
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Zyperix Secure Socket Protected (SSL)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberSecondary,
                    letterSpacing = 1.sp
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CyberDarkBg)
        ) {
            // Core Native Web Renderer
            if (!isDisconnected && !hasError) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            webViewRef = this
                            
                            // Enable modern core WebSettings
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = true
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                cacheMode = WebSettings.LOAD_DEFAULT
                                allowContentAccess = true
                                allowFileAccess = true
                                
                                // Support high-density viewport interactions
                                setSupportZoom(true)
                                builtInZoomControls = true
                                displayZoomControls = false
                                
                                // Clean up Custom Mobile App Client User Agent
                                userAgentString = userAgentString + " ZyperixAndroidWrapper"
                            }
                            
                            // Setup smart web client interfaces
                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                    super.onPageStarted(view, url, favicon)
                                    isLoading = true
                                    url?.let { currentUrl = it }
                                    
                                    // Verify connections in background
                                    if (!isNetworkConnected(ctx)) {
                                        isDisconnected = true
                                        isLoading = false
                                    }
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    isLoading = false
                                    url?.let { currentUrl = it }
                                    
                                    // Feed back navigation abilities
                                    canGoBack = view?.canGoBack() == true
                                    canGoForward = view?.canGoForward() == true
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    // Restrict errors to primary webpage failures (not minor script errors)
                                    if (request?.isForMainFrame == true) {
                                        hasError = true
                                        isLoading = false
                                    }
                                }
                            }

                            // Capture exact network reading progress (0 - 100%)
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    super.onProgressChanged(view, newProgress)
                                    loadProgress = newProgress
                                }
                            }
                            
                            loadUrl(TARGET_URL)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("web_view"),
                    update = {
                        // Keep references aligned
                        webViewRef = it
                    }
                )
            }

            // Custom modern loading animation overlay centered over WebView
            if (isLoading && !isDisconnected && !hasError) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CyberDarkBg.copy(alpha = 0.9f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val infiniteTransition = rememberInfiniteTransition(label = "loader")
                        val rotation by infiniteTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1200, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            ),
                            label = "rotation"
                        )
                        
                        val scale by infiniteTransition.animateFloat(
                            initialValue = 0.85f,
                            targetValue = 1.15f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1000, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "scale"
                        )

                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .drawBehind {
                                    // Draw background neon orbit circle
                                    drawArc(
                                        color = CyberSecondary.copy(alpha = 0.2f),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 4.dp.toPx())
                                    )
                                    // Draw the active sweeping neon brush
                                    rotate(rotation) {
                                        drawArc(
                                            brush = Brush.sweepGradient(
                                                colors = listOf(CyberAccent, CyberPrimary, Color.Transparent)
                                            ),
                                            startAngle = 0f,
                                            sweepAngle = 220f,
                                            useCenter = false,
                                            style = Stroke(
                                                width = 4.dp.toPx(),
                                                cap = StrokeCap.Round
                                            )
                                        )
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Z",
                                fontFamily = FontFamily.SansSerif,
                                style = TextStyle(
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black,
                                    color = CyberPrimary
                                ),
                                modifier = Modifier.scale(scale)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Text(
                            text = "ESTABLISHING SECURE SOCKET...",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberPrimary,
                            letterSpacing = 2.sp
                        )
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Text(
                            text = "READY $loadProgress%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CyberMuted,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            // Beautiful High-Contrast Cybernetic Offline & System Down Panel
            if (isDisconnected || hasError) {
                OfflineOrTroublePanel(
                    isNetworkOffline = isDisconnected,
                    onRetry = {
                        if (isNetworkConnected(context)) {
                            isDisconnected = false
                            hasError = false
                            isLoading = true
                            webViewRef?.loadUrl(TARGET_URL)
                        } else {
                            isDisconnected = true
                        }
                    }
                )
            }
        }
    }
}

/**
 * An exceptionally polished dashboard offline container representing a modern alert system.
 */
@Composable
fun OfflineOrTroublePanel(
    isNetworkOffline: Boolean,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberDarkBg)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        colors = if (isNetworkOffline) 
                            listOf(CyberSecondary.copy(alpha = 0.5f), CyberBorder)
                        else 
                            listOf(CyberRedAccent.copy(alpha = 0.6f), CyberBorder)
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .background(CyberSurface)
                .padding(32.dp)
        ) {
            val infiniteTransition = rememberInfiniteTransition(label = "error_glow")
            val glowScale by infiniteTransition.animateFloat(
                initialValue = 0.9f,
                targetValue = 1.1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1200, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "glowScale"
            )

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .scale(glowScale)
                    .background(
                        if (isNetworkOffline) CyberSecondary.copy(alpha = 0.12f) else CyberRedAccent.copy(alpha = 0.12f), 
                        CircleShape
                    )
                    .border(
                        width = 2.dp, 
                        color = if (isNetworkOffline) CyberSecondary else CyberRedAccent, 
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = "Alert logo",
                    tint = if (isNetworkOffline) CyberSecondary else CyberRedAccent,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = if (isNetworkOffline) "CONNECTION OFFLINE" else "ZYPERIX SYSTEM OFFLINE",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyberOnBg,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isNetworkOffline) 
                    "We are unable to trace an active connection with Zyperix networks. Verify your mobile data connectivity or local Wi-Fi router." 
                else 
                    "The Zyperix secure dashboard portal is currently undergoing system upgrades or is temporarily down. If this persists, our operational team is attending to resolution protocols.",
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = CyberMuted,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isNetworkOffline) CyberSecondary else CyberPrimary,
                    contentColor = CyberDarkBg
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("error_retry_btn")
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Retry Connection",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "RECONNECT SECURELY",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
