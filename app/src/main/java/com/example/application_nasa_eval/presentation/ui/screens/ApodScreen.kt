package com.example.application_nasa_eval.presentation.ui.screens

import android.content.Intent
import android.net.Uri
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.application_nasa_eval.presentation.viewmodel.MainViewModel

@Composable
fun ApodScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel()
) {
    val apodData = viewModel.apodData
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val context = LocalContext.current
    
    var isDescriptionExpanded by remember(apodData) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (errorMessage != null) {
            Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { viewModel.loadApod() }) {
                Text("Réessayer")
            }
        } else {
            apodData?.let { data ->
                Text(
                    text = data.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = data.date, style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(16.dp))

                if (data.mediaType == "image") {
                    AsyncImage(
                        model = data.url,
                        contentDescription = data.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                        contentScale = ContentScale.Crop
                    )
                } else if (data.mediaType == "video") {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clipToBounds()
                        ) {
                            VideoPlayer(url = data.url)
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        TextButton(onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(data.url))
                            context.startActivity(intent)
                        }) {
                            Text(
                                text = "Ouvrir la vidéo externe ↗",
                                textDecoration = TextDecoration.Underline
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = data.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = if (isDescriptionExpanded) Int.MAX_VALUE else 3,
                    overflow = if (isDescriptionExpanded) TextOverflow.Clip else TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { isDescriptionExpanded = !isDescriptionExpanded }
                )
                
                if (!isDescriptionExpanded) {
                    Text(
                        text = "Voir plus",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { isDescriptionExpanded = true }.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(onClick = { viewModel.loadApod() }) {
                        Text("Aujourd'hui")
                    }
                    Button(onClick = { viewModel.loadRandomApod() }) {
                        Text("Aléatoire")
                    }
                }
            }
        }
    }
}

@Composable
fun VideoPlayer(url: String) {
    val finalUrl = remember(url) {
        if (url.startsWith("//")) "https:$url" else url
    }

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    mediaPlaybackRequiresUserGesture = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                }
                
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()

                if (finalUrl.endsWith(".mp4") || finalUrl.contains(".mp4?")) {
                    val html = """
                        <html>
                        <body style="margin:0;padding:0;background:blue;display:flex;align-items:center;justify-content:center;height:100vh;">
                            <video width="100%" height="auto" controls autoplay style="max-width:100%;max-height:100%;">
                                <source src="$finalUrl" type="video/mp4">
                                Votre navigateur ne supporte pas la lecture vidéo.
                            </video>
                        </body>
                        </html>
                    """.trimIndent()
                    loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
                } else {
                    var embedUrl = finalUrl
                    if (embedUrl.contains("youtube.com/watch?v=")) {
                        embedUrl = embedUrl.replace("watch?v=", "embed/")
                    } else if (embedUrl.contains("vimeo.com/") && !embedUrl.contains("player.vimeo.com")) {
                        embedUrl = embedUrl.replace("vimeo.com/", "player.vimeo.com/video/")
                    }
                    loadUrl(embedUrl)
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}
