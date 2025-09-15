@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.appbasickotlin

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.example.appbasickotlin.ui.theme.*

@ExperimentalMaterial3Api
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListarLivrosScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val userId = FirebaseAuth.getInstance().currentUser?.uid
    val livros = remember { mutableStateListOf<Livro>() }
    var livroEmEdicao by remember { mutableStateOf<Livro?>(null) }
    var titulo by remember { mutableStateOf("") }
    var autor by remember { mutableStateOf("") }
    var genero by remember { mutableStateOf("") }
    var quantidade by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var docIdEmEdicao by remember { mutableStateOf<String?>(null) }
    var visible by remember { mutableStateOf(false) }
    
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        visible = true
    }

    // Listener para Firestore
    DisposableEffect(userId) {
        var registration: ListenerRegistration? = null
        if (userId != null) {
            registration = FirebaseFirestore.getInstance()
                .collection("livros")
                .whereEqualTo("userId", userId)
                .addSnapshotListener { snapshot, _ ->
                    livros.clear()
                    snapshot?.documents?.forEach { doc ->
                        val titulo = doc.getString("titulo") ?: ""
                        val autor = doc.getString("autor") ?: ""
                        val genero = doc.getString("genero") ?: ""
                        val quantidade = doc.getLong("quantidade")?.toInt() ?: 0
                        val descricao = doc.getString("descricao") ?: ""
                        livros.add(Livro(doc.id, titulo, autor, genero, quantidade, descricao))
                    }
                }
        }
        onDispose { registration?.remove() }
    }

    val gradient = Brush.linearGradient(
        colors = listOf(
            GradientStart,
            GradientEnd
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(
                            "Minha Biblioteca",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${livros.size} ${if (livros.size == 1) "livro" else "livros"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BookWhite,
                    titleContentColor = BookDark
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = gradient)
                .padding(innerPadding)
        ) {
            if (livros.isEmpty()) {
                // Estado vazio
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(1000))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(BookWhite.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Home,
                                contentDescription = null,
                                modifier = Modifier.size(60.dp),
                                tint = BookWhite
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Text(
                            text = "Sua biblioteca está vazia",
                            style = MaterialTheme.typography.headlineMedium,
                            color = BookWhite,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        
                        Text(
                            text = "Comece adicionando seu primeiro livro",
                            style = MaterialTheme.typography.bodyLarge,
                            color = BookWhite.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        horizontal = 20.dp,
                        vertical = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(livros, key = { it.id }) { livro ->
                        AnimatedVisibility(
                            visible = visible,
                            enter = slideInHorizontally(
                                animationSpec = tween(
                                    durationMillis = 500,
                                    delayMillis = livros.indexOf(livro) * 100
                                )
                            ) { it } + fadeIn()
                        ) {
                            ModernBookCard(
                                livro = livro,
                                onEdit = {
                                    livroEmEdicao = livro
                                    titulo = livro.titulo
                                    autor = livro.autor
                                    genero = livro.genero
                                    quantidade = livro.quantidade.toString()
                                    descricao = livro.descricao
                                    docIdEmEdicao = livro.id
                                },
                                onDelete = {
                                    FirebaseFirestore.getInstance().collection("livros")
                                        .document(livro.id)
                                        .delete()
                                        .addOnFailureListener {
                                            Toast.makeText(context, "Erro ao excluir livro", Toast.LENGTH_SHORT).show()
                                        }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog de edição
    if (livroEmEdicao != null) {
        AlertDialog(
            onDismissRequest = { livroEmEdicao = null },
            title = { 
                Text(
                    "Editar Livro",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                ) 
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = { Text("Título") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    OutlinedTextField(
                        value = autor,
                        onValueChange = { autor = it },
                        label = { Text("Autor") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = genero,
                            onValueChange = { genero = it },
                            label = { Text("Gênero") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        
                        OutlinedTextField(
                            value = quantidade,
                            onValueChange = { quantidade = it },
                            label = { Text("Qtd") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.5f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    
                    OutlinedTextField(
                        value = descricao,
                        onValueChange = { descricao = it },
                        label = { Text("Descrição") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val docId = docIdEmEdicao
                        if (docId != null) {
                            val livroAtualizado = hashMapOf(
                                "titulo" to titulo,
                                "autor" to autor,
                                "genero" to genero,
                                "quantidade" to quantidade.toIntOrNull(),
                                "descricao" to descricao,
                                "userId" to userId
                            )
                            FirebaseFirestore.getInstance().collection("livros")
                                .document(docId)
                                .set(livroAtualizado)
                                .addOnSuccessListener {
                                    livroEmEdicao = null
                                    Toast.makeText(context, "Livro atualizado!", Toast.LENGTH_SHORT).show()
                                }
                                .addOnFailureListener {
                                    Toast.makeText(context, "Erro ao atualizar", Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BookBlue40
                    )
                ) { 
                    Text("Salvar") 
                }
            },
            dismissButton = {
                TextButton(onClick = { livroEmEdicao = null }) { 
                    Text("Cancelar", color = BookGrey40) 
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
fun ModernBookCard(
    livro: Livro,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = ""
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = BookWhite.copy(alpha = 0.95f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header do livro
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = livro.titulo,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = BookDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = "por ${livro.autor}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = BookBlue40,
                        fontWeight = FontWeight.Medium
                    )
                    
                    if (livro.genero.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Surface(
                            color = BookBlue40.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = livro.genero,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = BookBlue40,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                // Quantidade em destaque
                Surface(
                    color = if (livro.quantidade > 0) SoftMint.copy(alpha = 0.2f) else ErrorRed.copy(alpha = 0.2f),
                    shape = CircleShape
                ) {
                    Text(
                        text = "${livro.quantidade}",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (livro.quantidade > 0) SoftMint else ErrorRed
                    )
                }
            }
            
            // Descrição
            if (livro.descricao.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = livro.descricao,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BookGrey40,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 20.sp
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Botões de ação
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = BookBlue40
                    )
                ) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar", style = MaterialTheme.typography.labelMedium)
                }
                
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ErrorRed
                    )
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Excluir", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

data class Livro(
    val id: String = "",
    val titulo: String,
    val autor: String,
    val genero: String = "",
    val quantidade: Int,
    val descricao: String
)
