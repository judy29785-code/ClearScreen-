package com.clearscreen.app

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import android.content.pm.PackageManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ClearScreenApp() }
    }
}

@Composable
private fun BrandMark(modifier: Modifier = Modifier.size(40.dp)) {
    Canvas(modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.43f
        val color = androidx.compose.ui.graphics.Color(0xFFC65D3B)
        for (i in 0 until 12) {
            val angle = Math.PI * 2.0 * i / 12.0
            val inner = radius * 0.20f
            val outer = if (i % 2 == 0) radius else radius * 0.72f
            val start = Offset(center.x + kotlin.math.cos(angle).toFloat() * inner, center.y + kotlin.math.sin(angle).toFloat() * inner)
            val end = Offset(center.x + kotlin.math.cos(angle).toFloat() * outer, center.y + kotlin.math.sin(angle).toFloat() * outer)
            drawLine(color, start, end, strokeWidth = size.minDimension * 0.075f, cap = StrokeCap.Round)
        }
        drawCircle(color, radius = size.minDimension * 0.055f, center = center)
    }
}

private enum class Page(val title: String) {
    HOME("概览"), APPS("应用"), LOGS("记录"), STATS("统计"), SETTINGS("设置")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClearScreenApp() {
    val context = LocalContext.current
    var page by remember { mutableStateOf(Page.HOME) }
    var refresh by remember { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val enabled = remember(refresh) { isAccessibilityEnabled(context) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFFC65D3B),
            onPrimary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
            secondary = androidx.compose.ui.graphics.Color(0xFF8A6B57),
            background = androidx.compose.ui.graphics.Color(0xFFF7F4ED),
            onBackground = androidx.compose.ui.graphics.Color(0xFF28231F),
            surface = androidx.compose.ui.graphics.Color(0xFFFFFEFA),
            onSurface = androidx.compose.ui.graphics.Color(0xFF28231F),
            surfaceVariant = androidx.compose.ui.graphics.Color(0xFFEDE7DD),
            onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF756B62)
        )
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            BrandMark()
                            Column {
                                Text("CLEARSCREEN", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                                Text("让屏幕更干净", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    Page.entries.forEach { item ->
                        NavigationBarItem(
                            selected = page == item,
                            onClick = { page = item },
                            icon = {
                                Icon(
                                    when (item) {
                                        Page.HOME -> Icons.Default.Dashboard
                                        Page.APPS -> Icons.Default.Apps
                                        Page.LOGS -> Icons.Default.ReceiptLong
                                        Page.STATS -> Icons.Default.BarChart
                                        Page.SETTINGS -> Icons.Default.Settings
                                    }, contentDescription = item.title
                                )
                            },
                            label = { Text(item.title) }
                        )
                    }
                }
            }
        ) { padding ->
            when (page) {
                Page.HOME -> HomePage(enabled, onEnable = {
                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }, modifier = Modifier.padding(padding))
                Page.APPS -> AppsPage(refresh, modifier = Modifier.padding(padding))
                Page.LOGS -> InfoPage("本地记录", "当清屏成功点击明确的广告跳过或关闭控件时，会在本机记录事件。", Modifier.padding(padding))
                Page.STATS -> InfoPage("拦截统计", "统计数据仅来自清屏服务实际执行成功的点击动作，不代表广告一定已从页面消失。", Modifier.padding(padding))
                Page.SETTINGS -> InfoPage("设置", "清屏不会上传浏览内容。你可以随时在 Android 系统设置中关闭无障碍服务。", Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun HomePage(enabled: Boolean, onEnable: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("屏幕状态", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Card {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (enabled) "保护服务已开启" else "保护服务尚未开启", style = MaterialTheme.typography.titleLarge)
                Text(
                    if (enabled) "清屏已获得系统无障碍服务授权。" else "需要你在系统设置中手动开启清屏服务。",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onEnable, modifier = Modifier.fillMaxWidth()) {
                    Text(if (enabled) "管理系统授权" else "前往开启保护")
                }
            }
        }
        Text("工作方式", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("只有页面中出现广告语境，并且存在明确标记为“跳过广告”或“关闭广告”的可点击控件时，清屏才会尝试操作。")
        Text("注意：并非所有广告都能被识别。", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private data class LaunchApp(val label: String, val packageName: String)

@Composable
private fun AppsPage(refresh: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var enabledPackages by remember { mutableStateOf(loadEnabledPackages(context)) }
    val apps = remember(refresh) { loadLaunchApps(context) }
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("应用保护", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("默认不对任何应用执行操作。你可以单独选择允许清屏工作的应用。", color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), label = { Text("搜索应用") }, singleLine = true)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(apps.filter { it.label.contains(query, true) || it.packageName.contains(query, true) }) { app ->
                ListItem(
                    headlineContent = { Text(app.label) },
                    supportingContent = { Text(app.packageName, style = MaterialTheme.typography.bodySmall) },
                    trailingContent = {
                        Switch(
                            checked = app.packageName in enabledPackages,
                            onCheckedChange = { checked ->
                                enabledPackages = if (checked) enabledPackages + app.packageName else enabledPackages - app.packageName
                                saveEnabledPackages(context, enabledPackages)
                            }
                        )
                    }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun InfoPage(title: String, body: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun isAccessibilityEnabled(context: Context): Boolean {
    val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
    return manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        .any { it.resolveInfo.serviceInfo.packageName == context.packageName &&
            it.resolveInfo.serviceInfo.name == "com.clearscreen.app.service.AdAccessibilityService" }
}

private fun loadLaunchApps(context: Context): List<LaunchApp> {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        .map { LaunchApp(it.loadLabel(context.packageManager).toString(), it.activityInfo.packageName) }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase() }
}

private fun loadEnabledPackages(context: Context): Set<String> =
    context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        .getStringSet("enabled_packages", emptySet())?.toSet() ?: emptySet()

private fun saveEnabledPackages(context: Context, packages: Set<String>) {
    context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        .edit().putStringSet("enabled_packages", packages).apply()
}
