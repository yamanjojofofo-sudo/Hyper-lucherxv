
package com.example.hyperlauncher

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.core.view.WindowCompat

// 1. Theme & Main Activity
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
                    HomeScreenRoot()
                }
            }
        }
    }
}

// 2. Data Class
data class AppItem(val packageName: String, val label: String, val icon: Any?)

// 3. UI Components
@Composable
fun HomeScreenRoot() {
    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Box(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Text("HyperOS Launcher", style = MaterialTheme.typography.headlineSmall)
        }
        
        // App Grid
        AppGrid()
    }
}

@Composable
fun AppGrid() {
    val context = LocalContext.current
    val apps = remember {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        pm.queryIntentActivities(intent, PackageManager.GET_META_DATA).map {
            AppItem(
                it.activityInfo.packageName,
                it.loadLabel(pm).toString(),
                it.activityInfo.loadIcon(pm)
            )
        }
    }

    LazyVerticalGrid(
        columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(4),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(apps) { app ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (app.icon is android.graphics.drawable.Drawable) {
                    AsyncImage(
                        model = app.icon,
                        contentDescription = app.label,
                        modifier = Modifier.size(56.dp).clip(CircleShape)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(text = app.label, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

