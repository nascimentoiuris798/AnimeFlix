package com.animeflix.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

private data class TitleItem(val name: String, val type: String, val genre: String, val year: String, val description: String)

private val catalog = listOf(
    TitleItem("One Piece", "Anime", "Aventura", "1999", "Acompanhe Luffy e sua tripulação em busca do maior tesouro dos mares."),
    TitleItem("Demon Slayer", "Anime", "Ação", "2019", "Tanjiro luta contra demônios para salvar sua irmã."),
    TitleItem("Jujutsu Kaisen", "Anime", "Ação", "2020", "Jovens feiticeiros enfrentam maldições perigosas."),
    TitleItem("Naruto Shippuden", "Anime", "Aventura", "2007", "Naruto continua sua jornada para se tornar Hokage."),
    TitleItem("Attack on Titan", "Anime", "Drama", "2013", "A humanidade luta para sobreviver cercada por titãs."),
    TitleItem("Spy x Family", "Anime", "Comédia", "2022", "Uma família improvável esconde segredos e vive missões."),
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
    val bg = Color(0xFF090910)
    val purple = Color(0xFF8B5CF6)
    val filtered = catalog.filter {
        (selectedType == "Todos" || it.type == selectedType) &&
        (it.name.contains(search, true) || it.genre.contains(search, true))
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = purple, background = bg, surface = Color(0xFF171522))) {
        Surface(modifier = Modifier.fillMaxSize(), color = bg) {
            if (selected != null) {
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
                        Text("ANIMEFLIX", color = purple, fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Text("Filmes, séries e animes em um só lugar", color = Color.LightGray, fontSize = 13.sp)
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
                        items(filtered) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { selected = item },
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
        }
    }
}

@Composable
private fun AdBanner() {
    val context = LocalContext.current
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
