package com.animeflix.app

import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

private const val GOKU_IMAGE = "https://dragonball-api.com/characters/goku_normal.webp"

private data class TitleItem(val name: String, val type: String, val genre: String, val year: String, val description: String)
private data class VideoItem(val name: String, val show: String, val videoId: String, val language: String)

private val officialVideos = listOf(
    VideoItem("The Beginning After the End — Episódio 1", "The Beginning After the End", "38HUKzKrA7Q", "Episódio completo • Crunchyroll Brasil"),
    VideoItem("My Dress-Up Darling — Episódio 1", "My Dress-Up Darling", "RwrRr3NJ4gs", "Episódio • Crunchyroll Brasil"),
    VideoItem("Hana-Kimi — Episódio 1", "Hana-Kimi", "-seAxviwepg", "Episódio • Crunchyroll Brasil")
)

private val catalog = listOf(
    TitleItem("One Piece", "Anime", "Aventura", "1999", "Acompanhe Luffy e sua tripulação em busca do maior tesouro dos mares."),
    TitleItem("Demon Slayer", "Anime", "Ação", "2019", "Tanjiro luta contra demônios para salvar sua irmã."),
    TitleItem("Jujutsu Kaisen", "Anime", "Ação", "2020", "Jovens feiticeiros enfrentam maldições perigosas."),
    TitleItem("Naruto Shippuden", "Anime", "Aventura", "2007", "Naruto continua sua jornada para se tornar Hokage."),
    TitleItem("Attack on Titan", "Anime", "Drama", "2013", "A humanidade luta para sobreviver cercada por titãs."),
    TitleItem("Spy x Family", "Anime", "Comédia", "2022", "Uma família improvável esconde segredos e vive missões."),
    TitleItem("The Beginning After the End", "Anime", "Fantasia", "2026", "Arthur Leywin renasce em um continente mágico e começa uma nova vida."),
    TitleItem("My Dress-Up Darling", "Anime", "Romance", "2022", "Wakana e Marin descobrem juntos o mundo do cosplay."),
    TitleItem("Hana-Kimi", "Anime", "Comédia", "2026", "Mizuki se transfere para uma escola masculina para ficar perto de seu ídolo."),
    TitleItem("Interestelar", "Filme", "Ficção científica", "2014", "Uma equipe viaja pelo espaço em busca de um futuro para a humanidade."),
    TitleItem("A Origem", "Filme", "Suspense", "2010", "Um especialista invade sonhos para realizar uma missão impossível."),
    TitleItem("Stranger Things", "Série", "Mistério", "2016", "Um grupo de amigos encontra fenômenos sobrenaturais em sua cidade."),
    TitleItem("Wandinha", "Série", "Mistério", "2022", "Wandinha investiga mistérios em uma escola nada comum.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MobileAds.initialize(this) {}
        setContent { AnimeFlixApp() }
    }
}

@Composable
private fun AnimeFlixApp() {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("Todos") }
    var selected by remember { mutableStateOf<TitleItem?>(null) }
    var selectedVideo by remember { mutableStateOf<VideoItem?>(null) }
    var profileOpen by remember { mutableStateOf(false) }
    var profileName by remember { mutableStateOf("Meu perfil") }
    val bg = Color(0xFF090910)
    val purple = Color(0xFF8B5CF6)
    val filtered = catalog.filter {
        (selectedType == "Todos" || it.type == selectedType) &&
        (it.name.contains(search, true) || it.genre.contains(search, true))
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = purple, background = bg, surface = Color(0xFF171522))) {
        Surface(modifier = Modifier.fillMaxSize(), color = bg) {
            if (selectedVideo != null) {
                Column(Modifier.fillMaxSize().padding(16.dp)) {
                    Text("‹  Voltar aos vídeos", color = purple, fontSize = 18.sp,
                        modifier = Modifier.clickable { selectedVideo = null })
                    Spacer(Modifier.height(12.dp))
                    Text(selectedVideo!!.name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(selectedVideo!!.language, color = Color.LightGray, fontSize = 13.sp)
                    Spacer(Modifier.height(14.dp))
                    OfficialYouTubePlayer(videoId = selectedVideo!!.videoId, modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f))
                    Spacer(Modifier.height(12.dp))
                    Text("Player integrado do AnimeFlix. O episódio abre nesta tela, sem mandar você para outro aplicativo.",
                        color = Color.LightGray, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("A disponibilidade de reprodução incorporada depende das permissões do vídeo publicadas pelo canal.",
                        color = Color.Gray, fontSize = 11.sp)
                }
            } else if (selected != null) {
                Column(Modifier.fillMaxSize().padding(20.dp)) {
                    Text("‹  Voltar", color = purple, fontSize = 18.sp, modifier = Modifier.clickable { selected = null })
                    Spacer(Modifier.height(28.dp))
                    Text(selected!!.name, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("${selected!!.type} • ${selected!!.year} • ${selected!!.genre}", color = Color.LightGray)
                    Spacer(Modifier.height(18.dp))
                    Text(selected!!.description, color = Color.White, fontSize = 17.sp)
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = {
                        val url = "https://www.justwatch.com/br/busca?q=" + java.net.URLEncoder.encode(selected!!.name, "UTF-8")
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }) { Text("Encontrar onde assistir legalmente") }
                    Spacer(Modifier.height(12.dp))
                    Text("O AnimeFlix não hospeda filmes ou episódios. A disponibilidade depende dos serviços oficiais.", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                Column {
                    Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("ANIMEFLIX", color = purple, fontSize = 27.sp, fontWeight = FontWeight.Black)
                                Text("Filmes, séries e animes em um só lugar", color = Color.LightGray, fontSize = 13.sp)
                            }
                            AsyncImage(
                                model = GOKU_IMAGE,
                                contentDescription = "Foto de perfil do Goku",
                                modifier = Modifier.size(54.dp).clip(CircleShape).background(Color(0xFF29203D))
                                    .clickable { profileOpen = true }
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(
                            value = search, onValueChange = { search = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Buscar título ou gênero") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                focusedBorderColor = purple, unfocusedBorderColor = Color.DarkGray
                            )
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Todos", "Anime", "Filme", "Série").forEach { type ->
                                FilterChip(selected = selectedType == type, onClick = { selectedType = type }, label = { Text(type) })
                            }
                        }
                    }
                    LazyColumn(contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Text("EPISÓDIOS OFICIAIS GRÁTIS", color = purple, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Vídeos publicados oficialmente no YouTube", color = Color.LightGray, fontSize = 12.sp)
                        }
                        items(officialVideos.filter { it.name.contains(search, true) || it.show.contains(search, true) }) { video ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { selectedVideo = video },
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF191725)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(52.dp).background(purple.copy(alpha = .2f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                        Text("▶", color = purple, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(video.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(video.language, color = Color.LightGray, fontSize = 11.sp)
                                    }
                                    Text("Assistir", color = purple, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        item {
                            Text("MAIS SERVIÇOS", color = purple, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://watch.plex.tv/pt-BR/on-demand/category/anime"))) }) { Text("Plex") }
                                OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.mercadolivre.com.br/"))) }) { Text("Mercado Play") }
                            }
                        }
                        item { Text("CATÁLOGO", color = purple, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                        items(filtered) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    val playable = officialVideos.firstOrNull { it.show == item.name }
                                    if (playable != null) selectedVideo = playable else selected = item
                                },
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF191725)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(54.dp).background(purple.copy(alpha = .2f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                        Text(if (item.type == "Anime") "ア" else if (item.type == "Filme") "▶" else "TV", color = purple, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(item.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                        Text("${item.type} • ${item.genre} • ${item.year}", color = Color.LightGray, fontSize = 12.sp)
                                    }
                                    Text("›", color = purple, fontSize = 26.sp)
                                }
                            }
                        }
                        if (filtered.isEmpty()) item { Text("Nenhum título encontrado.", color = Color.White) }
                        item { AdBanner() }
                        item { Text("Anúncio de teste • O app é gratuito", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
                    }
                }
            }

            if (profileOpen) {
                AlertDialog(
                    onDismissRequest = { profileOpen = false },
                    containerColor = Color(0xFF191725),
                    title = { Text("Meu perfil", color = Color.White) },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            AsyncImage(
                                model = GOKU_IMAGE,
                                contentDescription = "Goku",
                                modifier = Modifier.size(116.dp).clip(CircleShape)
                            )
                            Spacer(Modifier.height(14.dp))
                            OutlinedTextField(
                                value = profileName,
                                onValueChange = { profileName = it },
                                label = { Text("Nome do perfil") },
                                singleLine = true
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("Sua foto de perfil é do Goku!", color = Color.LightGray, fontSize = 13.sp)
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { profileOpen = false }) { Text("Salvar", color = purple) }
                    },
                    dismissButton = {
                        TextButton(onClick = { profileOpen = false }) { Text("Fechar", color = Color.LightGray) }
                    }
                )
            }
        }
    }
}

@Composable
private fun AdBanner() {
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(60.dp),
        factory = {
            AdView(it).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = "ca-app-pub-3940256099942544/9214589741"
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}


@Composable
private fun OfficialYouTubePlayer(videoId: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val webView = remember(videoId) {
        WebView(context).apply {
            setBackgroundColor(android.graphics.Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?
                ): Boolean {
                    val host = request?.url?.host.orEmpty()
                    // Keep YouTube player navigation inside this WebView; never launch another app.
                    return host.isNotEmpty() && host != "youtube.com" &&
                        !host.endsWith(".youtube.com") && host != "youtube-nocookie.com" &&
                        !host.endsWith(".youtube-nocookie.com")
                }
            }
            android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            val html = """
                <!doctype html>
                <html><head><meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>html,body{margin:0;padding:0;background:#000;width:100%;height:100%;overflow:hidden}
                iframe{border:0;width:100%;height:100%}</style></head>
                <body><iframe src="https://www.youtube.com/embed/$videoId?autoplay=1&playsinline=1&controls=1&rel=0&fs=1"
                title="AnimeFlix player" allow="autoplay; encrypted-media; picture-in-picture; fullscreen"
                referrerpolicy="strict-origin-when-cross-origin" allowfullscreen></iframe></body></html>
            """.trimIndent()
            loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null)
        }
    }
    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }
    AndroidView(factory = { webView }, modifier = modifier)
}
