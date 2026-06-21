package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.ui.draw.drawBehind
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.model.AppConfig
import com.example.model.ButtonItem
import com.example.ui.HomeState
import com.example.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToWebView: (String) -> Unit
) {
    val state by viewModel.homeState.collectAsStateWithLifecycle()
    val noticeDismissed by viewModel.noticeDismissed.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color(0xFFF3F4F9),
        topBar = {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(androidx.compose.ui.graphics.Color(0xFF4F46E5)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .border(2.dp, androidx.compose.ui.graphics.Color.White)
                                    .clip(RoundedCornerShape(2.dp))
                            )
                        }
                        Text("Video Hub", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color(0xFF0F172A))
                    }
                }
                
                if (state is HomeState.Success) {
                    val config = (state as HomeState.Success).config
                    if (!config.noticeText.isNullOrBlank() && !noticeDismissed) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(androidx.compose.ui.graphics.Color(0xFFEEF2FF), RoundedCornerShape(16.dp))
                                .border(1.dp, androidx.compose.ui.graphics.Color(0xFFE0E7FF), RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.size(8.dp).clip(androidx.compose.foundation.shape.CircleShape).background(androidx.compose.ui.graphics.Color(0xFF6366F1)))
                            Text(config.noticeText, color = androidx.compose.ui.graphics.Color(0xFF312E81), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { viewModel.dismissNotice() }, modifier = Modifier.size(24.dp)) {
                                Text("×", color = androidx.compose.ui.graphics.Color(0xFF312E81), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (state is HomeState.Success) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(androidx.compose.ui.graphics.Color.White)
                        .border(1.dp, androidx.compose.ui.graphics.Color(0xFFF1F5F9))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(androidx.compose.ui.graphics.Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                            .border(2.dp, androidx.compose.ui.graphics.Color(0xFFE2E8F0), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("BANNER AD SLOT: STARTAPP.IO", color = androidx.compose.ui.graphics.Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val s = state) {
                is HomeState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is HomeState.NeedsSetup -> SetupScreen(onSave = { viewModel.saveSetupAndLoad(it) })
                is HomeState.Error -> ErrorScreen(s.message, onRetry = { viewModel.retry() }, onSetup = { viewModel.saveSetupAndLoad("") /* Triggers NeedsSetup again if they want to reset */})
                is HomeState.Success -> {
                    HomeContent(s.config, onNavigateToWebView)
                    
                    if (!s.config.noticeText.isNullOrBlank() && !noticeDismissed) {
                        AlertDialog(
                            onDismissRequest = { viewModel.dismissNotice() },
                            title = { Text("Notice") },
                            text = { Text(s.config.noticeText) },
                            confirmButton = {
                                TextButton(onClick = { viewModel.dismissNotice() }) { Text("OK") }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SetupScreen(onSave: (String) -> Unit) {
    var url by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.padding(16.dp).fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Admin Setup", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Please enter the public CSV URL mapped from your Google Sheet Admin Panel.", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("Google Sheet CSV URL") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = { if (url.isNotBlank()) onSave(url) }) {
            Text("Save & Load")
        }
    }
}

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit, onSetup: () -> Unit) {
    Column(
        modifier = Modifier.padding(16.dp).fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Error", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(message)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text("Retry") }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onSetup) { Text("Change URL") }
    }
}

@Composable
fun HomeContent(config: AppConfig, onNavigateToWebView: (String) -> Unit) {
    val context = LocalContext.current as Activity
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalItemSpacing = 16.dp,
            modifier = Modifier.fillMaxSize()
        ) {
            if (!config.customAdImageUrl.isNullOrBlank()) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = listOf(androidx.compose.ui.graphics.Color(0xFF1E293B), androidx.compose.ui.graphics.Color(0xFF020617))
                            ))
                            .clickable {
                                if (!config.customAdTargetUrl.isNullOrBlank()) {
                                    onNavigateToWebView(config.customAdTargetUrl)
                                }
                            }
                    ) {
                        AsyncImage(
                            model = config.customAdImageUrl,
                            contentDescription = "Custom Ad",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("FEATURED", color = androidx.compose.ui.graphics.Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            itemsIndexed(config.buttons) { index, button ->
                ButtonCard(button, index) {
                    com.example.ads.AdManager.showVideoAd(context) {
                        onNavigateToWebView(button.actionUrl)
                    }
                }
            }

            item(span = StaggeredGridItemSpan.FullLine) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(androidx.compose.ui.graphics.Color(0xFF0F172A))
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("MONETAG READY", color = androidx.compose.ui.graphics.Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
            }
        }
    }
}

@Composable
fun ButtonCard(item: ButtonItem, index: Int, onClick: () -> Unit) {
    val styleIndex = index % 3
    val height = if (styleIndex == 0) 220.dp else 140.dp
    val bgColor = if (styleIndex == 1) androidx.compose.ui.graphics.Color(0xFFD3E2FF) else androidx.compose.ui.graphics.Color.White
    val textColor = if (styleIndex == 1) androidx.compose.ui.graphics.Color(0xFF1E1B4B) else androidx.compose.ui.graphics.Color(0xFF0F172A)
    val subTextColor = if (styleIndex == 1) androidx.compose.ui.graphics.Color(0xFF312E81) else androidx.compose.ui.graphics.Color(0xFF1E293B)
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (styleIndex == 0) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(androidx.compose.ui.graphics.Color(0xFFFFE4E6)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .offset(x = 2.dp)
                            .size(16.dp)
                            .drawBehind {
                                val canvasWidth = size.width
                                val canvasHeight = size.height
                                val path = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(0f, 0f)
                                    lineTo(canvasWidth, canvasHeight / 2f)
                                    lineTo(0f, canvasHeight)
                                    close()
                                }
                                drawPath(path, color = androidx.compose.ui.graphics.Color(0xFFE11D48))
                            }
                    ) 
                }
            } else if (styleIndex == 1) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(16.dp).border(2.dp, androidx.compose.ui.graphics.Color(0xFF4F46E5), androidx.compose.foundation.shape.CircleShape))
                }
            } else {
                 Spacer(modifier = Modifier.height(32.dp))
            }

            Column {
                Text(String.format("%02d", index + 1), fontSize = 24.sp, fontWeight = FontWeight.Black, color = textColor)
                Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = subTextColor)
                if (styleIndex == 0) {
                    Text("HD Stream | Auto-Ad", fontSize = 10.sp, color = androidx.compose.ui.graphics.Color(0xFF94A3B8))
                }
            }
        }
    }
}
