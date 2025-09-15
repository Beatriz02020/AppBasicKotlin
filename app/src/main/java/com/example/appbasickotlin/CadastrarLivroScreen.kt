package com.example.appbasickotlin

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appbasickotlin.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import com.example.appbasickotlin.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CadastrarLivroScreen(onBack: () -> Unit, onRegisterComplete: () -> Unit) {
    var titulo by remember { mutableStateOf("") }
    var autor by remember { mutableStateOf("") }
    var quantidade by remember { mutableStateOf("") }
    var genero by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        visible = true
    }

    val animationSpec = tween<Float>(
        durationMillis = 800,
        easing = FastOutSlowInEasing
    )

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
                    Text(
                        "Novo Livro",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    ) 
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
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = gradient)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                
                // Header com ícone
                AnimatedVisibility(
                    visible = visible,
                    enter = slideInVertically(
                        animationSpec = tween(durationMillis = 1000, delayMillis = 100),
                        initialOffsetY = { -100 }
                    ) + fadeIn(animationSpec)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(BookWhite.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(50.dp),
                                tint = BookWhite
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Adicionar à Biblioteca",
                            style = MaterialTheme.typography.headlineMedium,
                            color = BookWhite,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        
                        Text(
                            text = "Expanda sua coleção digital",
                            style = MaterialTheme.typography.bodyLarge,
                            color = BookWhite.copy(alpha = 0.8f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Formulário
                AnimatedVisibility(
                    visible = visible,
                    enter = slideInVertically(
                        animationSpec = tween(durationMillis = 1000, delayMillis = 300),
                        initialOffsetY = { 100 }
                    ) + fadeIn(
                        animationSpec = tween(durationMillis = 1000, delayMillis = 300)
                    )
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = BookWhite.copy(alpha = 0.95f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp)
                        ) {
                            Text(
                                text = "Informações do Livro",
                                style = MaterialTheme.typography.headlineSmall,
                                color = BookDark,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 24.dp)
                            )

                            // Grid de campos em 2 colunas para otimizar espaço
                            Column(
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                // Título
                                OutlinedTextField(
                                    value = titulo,
                                    onValueChange = { titulo = it },
                                    label = { Text("Título do Livro") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.Edit,
                                            contentDescription = null,
                                            tint = BookBlue40
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BookBlue40,
                                        focusedLabelColor = BookBlue40,
                                        cursorColor = BookBlue40
                                    )
                                )

                                // Autor
                                OutlinedTextField(
                                    value = autor,
                                    onValueChange = { autor = it },
                                    label = { Text("Autor") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.Person,
                                            contentDescription = null,
                                            tint = BookBlue40
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BookBlue40,
                                        focusedLabelColor = BookBlue40,
                                        cursorColor = BookBlue40
                                    )
                                )

                                // Row para Gênero e Quantidade
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    OutlinedTextField(
                                        value = genero,
                                        onValueChange = { genero = it },
                                        label = { Text("Gênero") },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = BookBlue40
                                            )
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BookBlue40,
                                            focusedLabelColor = BookBlue40,
                                            cursorColor = BookBlue40
                                        )
                                    )

                                    OutlinedTextField(
                                        value = quantidade,
                                        onValueChange = { quantidade = it },
                                        label = { Text("Qtd") },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Filled.Info,
                                                contentDescription = null,
                                                tint = BookBlue40
                                            )
                                        },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(0.6f),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BookBlue40,
                                            focusedLabelColor = BookBlue40,
                                            cursorColor = BookBlue40
                                        )
                                    )
                                }

                                // Descrição
                                OutlinedTextField(
                                    value = descricao,
                                    onValueChange = { descricao = it },
                                    label = { Text("Descrição / Sinopse") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.Create,
                                            contentDescription = null,
                                            tint = BookBlue40
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp),
                                    maxLines = 4,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BookBlue40,
                                        focusedLabelColor = BookBlue40,
                                        cursorColor = BookBlue40
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(32.dp))

                            // Botões
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        when {
                                            titulo.isBlank() -> {
                                                coroutineScope.launch {
                                                    snackbarHostState.showSnackbar("Preencha o título do livro")
                                                }
                                            }
                                            autor.isBlank() -> {
                                                coroutineScope.launch {
                                                    snackbarHostState.showSnackbar("Preencha o nome do autor")
                                                }
                                            }
                                            quantidade.isBlank() -> {
                                                coroutineScope.launch {
                                                    snackbarHostState.showSnackbar("Preencha a quantidade")
                                                }
                                            }
                                            else -> {
                                                val userId = FirebaseAuth.getInstance().currentUser?.uid
                                                if (userId == null) {
                                                    coroutineScope.launch {
                                                        snackbarHostState.showSnackbar("Usuário não autenticado")
                                                    }
                                                    return@Button
                                                }
                                                
                                                loading = true
                                                val livroMap = hashMapOf(
                                                    "titulo" to titulo,
                                                    "autor" to autor,
                                                    "genero" to genero.ifBlank { "Não informado" },
                                                    "quantidade" to quantidade.toIntOrNull(),
                                                    "descricao" to descricao,
                                                    "userId" to userId,
                                                    "dataAdicao" to System.currentTimeMillis()
                                                )
                                                
                                                FirebaseFirestore.getInstance().collection("livros")
                                                    .add(livroMap)
                                                    .addOnSuccessListener {
                                                        loading = false
                                                        coroutineScope.launch {
                                                            snackbarHostState.showSnackbar("📚 Livro adicionado com sucesso!")
                                                        }
                                                        onRegisterComplete()
                                                    }
                                                    .addOnFailureListener { e ->
                                                        loading = false
                                                        coroutineScope.launch {
                                                            snackbarHostState.showSnackbar("Erro: ${e.message}")
                                                        }
                                                    }
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp),
                                    shape = RoundedCornerShape(28.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BookBlue40,
                                        contentColor = BookWhite
                                    ),
                                    enabled = !loading
                                ) {
                                    if (loading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            color = BookWhite,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            Icons.Filled.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "Adicionar à Biblioteca",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp),
                                    shape = RoundedCornerShape(28.dp),
                                    border = ButtonDefaults.outlinedButtonBorder.copy(
                                        width = 2.dp
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = BookGrey40
                                    )
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Cancelar",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
