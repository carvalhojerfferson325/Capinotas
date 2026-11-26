package br.com.capinotas

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ink = Color(0xFF0D0B10)
private val surface = Color(0xFF1B1820)
private val purple = Color(0xFF9B55E8)
private val palette = listOf(0xFF9B55E8,0xFFE978A0,0xFFE84D4D,0xFFF18A25,0xFFF1B52E,0xFF91C85D,0xFF388C9D,0xFF4B8FE8)
private val cardPalette = listOf(0xFF49305F,0xFF69452F,0xFF315342,0xFF294D68,0xFF5B354B,0xFF3B4652)
private val designs = listOf("Flores","Grade","Ondas","Corações","Minimalista")
data class Note(val id:Long=System.currentTimeMillis(),val title:String="",val body:String="",val color:Long=cardPalette[0],val design:String=designs[0],val images:List<String> = emptyList(),val favorite:Boolean=false,val updated:Long=System.currentTimeMillis())

class MainActivity:ComponentActivity(){ override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{App()}} }

private fun load(c:Context):List<Note> = try {
 val a=JSONArray(c.getSharedPreferences("capi",0).getString("notes","[]"))
 List(a.length()){i-> val o=a.getJSONObject(i);val ar=o.optJSONArray("images")?:JSONArray()
 Note(o.optLong("id"),o.optString("title"),o.optString("body"),o.optLong("color",cardPalette[0]),o.optString("design",designs[0]),List(ar.length()){j->ar.getString(j)},o.optBoolean("favorite"),o.optLong("updated"))}
}catch(_:Exception){emptyList()}
private fun save(c:Context,ns:List<Note>){val a=JSONArray();ns.forEach{n->val im=JSONArray();n.images.forEach{im.put(it)}
a.put(JSONObject().put("id",n.id).put("title",n.title).put("body",n.body).put("color",n.color).put("design",n.design).put("images",im).put("favorite",n.favorite).put("updated",n.updated))}
c.getSharedPreferences("capi",0).edit().putString("notes",a.toString()).apply()}

@Composable fun App(){
 val ctx= LocalContext.current
 val notes= remember{mutableStateListOf<Note>().apply{addAll(load(ctx))}}
 var edit by remember{mutableStateOf<Note?>(null)}
 var page by remember{mutableStateOf("Início")}
 var search by remember{mutableStateOf("")}
 var filter by remember{mutableStateOf("Todas")}
 var light by remember{mutableStateOf(false)}
 var accent by remember{mutableLongStateOf(purple.value.toLong())}
 fun persist()=save(ctx,notes.toList())
 MaterialTheme(colorScheme=if(light) lightColorScheme(primary=Color(accent)) else darkColorScheme(primary=Color(accent),background=ink,surface=surface)){
 Surface(Modifier.fillMaxSize(),color=if(light)Color(0xFFF5F0F8) else ink){
 when{
 edit!=null -> Editor(edit!!,{edit=null},{n->val i=notes.indexOfFirst{it.id==n.id};if(i<0)notes.add(0,n)else notes[i]=n;persist();edit=null},{id->notes.removeAll{it.id==id};persist();edit=null})
 page=="Configurações" -> Settings(light,{light=it},accent,{accent=it},{page="Início"})
 else -> Home(notes,search,{search=it},filter,{filter=it},page,{page=it},{edit=Note()},{edit=it},{n->val i=notes.indexOfFirst{it.id==n.id};if(i>=0)notes[i]=n.copy(favorite=!n.favorite);persist()})
 }
 }
 }
}

@Composable private fun Brand(){
 Row(verticalAlignment=Alignment.CenterVertically){
 Box(Modifier.size(43.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFF332044)),contentAlignment=Alignment.Center){Text("🦫",fontSize=27.sp)}
 Spacer(Modifier.width(9.dp));Text("Capi",fontSize=25.sp,fontWeight=FontWeight.ExtraBold,color=Color.White);Text("notas",fontSize=25.sp,fontWeight=FontWeight.ExtraBold,color=purple)
 }
}
@Composable private fun Home(ns:List<Note>,query:String,onQuery:(String)->Unit,filter:String,onFilter:(String)->Unit,page:String,onPage:(String)->Unit,onNew:()->Unit,onOpen:(Note)->Unit,onFav:(Note)->Unit){
 val filtered=ns.filter{(filter!="Favoritas"||it.favorite)&&(filter!="Com imagem"||it.images.isNotEmpty())&&(it.title.contains(query,true)||it.body.contains(query,true))}.sortedByDescending{it.updated}
 Column(Modifier.fillMaxSize().padding(horizontal=17.dp)){
 Row(Modifier.fillMaxWidth().padding(top=18.dp,bottom=17.dp),verticalAlignment=Alignment.CenterVertically){Brand();Spacer(Modifier.weight(1f));IconButton(onClick={onPage("Configurações")}){Icon(Icons.Default.Settings,null,tint=Color.White)}}
 Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(surface).padding(14.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Search,null,tint=Color.LightGray);Spacer(Modifier.width(9.dp));Box(Modifier.weight(1f)){if(query.isEmpty())Text("Pesquisar notas...",color=Color.Gray);BasicTextField(query,onQuery,singleLine=true,textStyle=LocalTextStyle.current.copy(color=Color.White))}}
 Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical=13.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
 listOf("Todas","Favoritas","Com imagem").forEach{f->FilterChip(filter==f,{onFilter(f)},label={Text(when(f){"Todas"->"▣  Todas";"Favoritas"->"★  Favoritas";else->"▧  Com imagem"})},colors=FilterChipDefaults.filterChipColors(selectedContainerColor=purple,selectedLabelColor=Color.White))}
 }
 LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(11.dp),contentPadding=PaddingValues(bottom=12.dp)){
 items(filtered,key={it.id}){n->
 Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Color(n.color)).clickable{onOpen(n)}.padding(13.dp),verticalAlignment=Alignment.CenterVertically){
 Column(Modifier.weight(1f)){
 Row(verticalAlignment=Alignment.CenterVertically){Text(if(n.favorite)"★" else "✦",color=Color(0xFFFFC84A));Spacer(Modifier.width(8.dp));Text(n.title.ifBlank{"Sem título"},fontWeight=FontWeight.Bold,color=Color.White,fontSize=16.sp,maxLines=1)}
 if(n.body.isNotBlank())Text(n.body,color=Color.White.copy(alpha=.78f),maxLines=2,modifier=Modifier.padding(top=6.dp))
 Text(SimpleDateFormat("dd/MM/yyyy",Locale("pt","BR")).format(Date(n.updated)),color=Color.White.copy(alpha=.65f),fontSize=11.sp,modifier=Modifier.padding(top=7.dp))
 }
 if(n.images.isNotEmpty()) AsyncImage(n.images.first(),null,Modifier.padding(start=8.dp).size(76.dp).clip(RoundedCornerShape(12.dp)),contentScale=ContentScale.Crop)
 IconButton(onClick={onFav(n)}){Icon(if(n.favorite)Icons.Default.Favorite else Icons.Default.MoreVert,null,tint=Color.White)}
 }
 }
 }
 if(filtered.isEmpty())Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center){Text("Suas ideias começam aqui.\nToque em + para criar uma nota.",color=Color.LightGray)}
 Row(Modifier.fillMaxWidth().padding(top=8.dp,bottom=8.dp),horizontalArrangement=Arrangement.SpaceAround,verticalAlignment=Alignment.CenterVertically){
 listOf("Início","Favoritos","Configurações").forEach{item->TextButton(onClick={if(item=="Favoritos")onFilter("Favoritas")else if(item=="Início")onFilter("Todas");onPage(item)}){Column(horizontalAlignment=Alignment.CenterHorizontally){Icon(when(item){"Início"->Icons.Default.Home;"Favoritos"->Icons.Default.Star;else->Icons.Default.Settings},null,tint=if(page==item)purple else Color.Gray);Text(item,fontSize=10.sp,color=if(page==item)purple else Color.Gray)}}}
 }
 }
 Box(Modifier.fillMaxSize(),contentAlignment=Alignment.BottomEnd){FloatingActionButton(onClick=onNew,modifier=Modifier.padding(end=20.dp,bottom=76.dp),containerColor=purple,contentColor=Color.White){Icon(Icons.Default.Add,null)}}
}

@Composable
private fun Editor(
    n: Note,
    onBack: () -> Unit,
    onSave: (Note) -> Unit,
    onDelete: (Long) -> Unit
) {
    var title by remember(n.id) { mutableStateOf(n.title) }
    var body by remember(n.id) { mutableStateOf(n.body) }
    var color by remember(n.id) { mutableLongStateOf(n.color) }
    var design by remember(n.id) { mutableStateOf(n.design) }
    val images = remember(n.id) { mutableStateListOf<String>().apply { addAll(n.images) } }
    val imagesScrollState = rememberScrollState()
    val colorsScrollState = rememberScrollState()
    val designsScrollState = rememberScrollState()
    val ctx = LocalContext.current

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.forEach { u ->
            try {
                ctx.contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
            }
            if (images.size < 8) images.add(u.toString())
        }
    }

    fun applyEasterEggs(input: String): String {
        return input
            .replace("{capivara}", "🦫🌿", ignoreCase = true)
            .replace("{Minecraft}", "🟩", ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = {}) {
                Icon(Icons.Default.Undo, contentDescription = null, tint = Color.Gray)
            }
            IconButton(onClick = {}) {
                Icon(Icons.Default.Redo, contentDescription = null, tint = Color.Gray)
            }
            IconButton(
                onClick = {
                    onSave(
                        n.copy(
                            title = title,
                            body = body,
                            color = color,
                            design = design,
                            images = images.toList(),
                            updated = System.currentTimeMillis()
                        )
                    )
                }
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("✎  Título da nota...") },
            singleLine = true,
            shape = RoundedCornerShape(15.dp)
        )

        Spacer(Modifier.height(9.dp))

        OutlinedTextField(
            value = body,
            onValueChange = { novoTexto ->
                body = applyEasterEggs(novoTexto)
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            placeholder = { Text("Digite sua nota aqui...") },
            shape = RoundedCornerShape(15.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("B", "I", "U", "S", "☷", "↗").forEach { item ->
                Text(
                    text = item,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        OutlinedButton(
            onClick = { picker.launch(arrayOf("image/*")) },
            shape = RoundedCornerShape(30.dp)
        ) {
            Icon(Icons.Default.Image, contentDescription = null)
            Spacer(Modifier.width(7.dp))
            Text("Adicionar imagem")
        }

        if (images.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 7.dp)
                    .horizontalScroll(imagesScrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                images.forEachIndexed { i, u ->
                    Box {
                        AsyncImage(
                            model = u,
                            contentDescription = null,
                            modifier = Modifier
                                .size(width = 150.dp, height = 88.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        IconButton(
                            onClick = { images.removeAt(i) },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
        }

        Text(
            text = "Cor da nota",
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp)
                .horizontalScroll(colorsScrollState),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            palette.forEach { c ->
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(c))
                        .clickable { color = c },
                    contentAlignment = Alignment.Center
                ) {
                    if (color == c) Text("✓", color = Color.White)
                }
            }
        }

        Text(
            text = "Design da nota",
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp)
                .horizontalScroll(designsScrollState),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            designs.forEach { d ->
                Column(
                    modifier = Modifier
                        .width(66.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF3B3442))
                        .clickable { design = d }
                        .padding(7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = when (d) {
                            "Flores" -> "❀"
                            "Grade" -> "▦"
                            "Ondas" -> "≋"
                            "Corações" -> "♡"
                            else -> "◻"
                        },
                        fontSize = 24.sp,
                        color = Color.White
                    )
                    Text(d, fontSize = 9.sp, color = Color.White)
                    if (design == d) Text("✓", color = purple)
                }
            }
        }

        if (n.title.isNotBlank() || n.body.isNotBlank()) {
            TextButton(onClick = { onDelete(n.id) }) {
                Text("Excluir nota", color = Color(0xFFE97878))
            }
        }
    }
}

@Composable
private fun Settings(
    light: Boolean,
    onLight: (Boolean) -> Unit,
    accent: Long,
    onAccent: (Long) -> Unit,
    onBack: () -> Unit
) {
    val mainScroll = rememberScrollState()
    val paletteScroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(mainScroll)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
            }
            Text("Configurações", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("🦫", fontSize = 30.sp)
        }
        Text("Personalização", color = Color.White, fontWeight = FontWeight.Bold)
        Text("Deixe o app com a sua cara!", color = Color.Gray, fontSize = 12.sp)

        listOf(
            "Tema" to "Claro / Escuro / Automático",
            "Cores principais" to "Escolha sua cor favorita",
            "Estilo dos cartões" to "Moderno, Clássico, Minimalista",
            "Ícone do app" to "Escolha um estilo de ícone"
        ).forEach { (a, b) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 9.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(surface)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (a) {
                        "Tema" -> "☾"
                        "Cores principais" -> "🎨"
                        "Estilo dos cartões" -> "▣"
                        else -> "🦫"
                    },
                    fontSize = 25.sp
                )
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text(a, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(b, color = Color.Gray, fontSize = 11.sp)
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Salvar automaticamente", color = Color.White, modifier = Modifier.weight(1f))
            Switch(checked = true, onCheckedChange = {})
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Tema claro", color = Color.White, modifier = Modifier.weight(1f))
            Switch(checked = light, onCheckedChange = onLight)
        }

        Text(
            text = "Cores principais",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 18.dp)
        )

        Row(
            modifier = Modifier
                .padding(vertical = 12.dp)
                .horizontalScroll(paletteScroll),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            palette.forEach { c ->
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(c))
                        .clickable { onAccent(c.toLong()) }
                )
            }
        }

        Text(
            text = "Capinotas • Suas ideias, do seu jeito!",
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 18.dp)
        )
    }
}
