
package com.example.appbasickotlin

import android.widget.Toast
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appbasickotlin.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.example.appbasickotlin.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(onRegisterComplete: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        visible = true
    }

    val animationSpec = tween<Float>(
        durationMillis = 1000,
        easing = FastOutSlowInEasing
    )

    val gradient = Brush.linearGradient(
        colors = listOf(
            GradientStart,
            GradientEnd
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = gradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            
            // Header animado
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(
                    animationSpec = tween(durationMillis = 1000, delayMillis = 100),
                    initialOffsetY = { -100 }
                ) + fadeIn(animationSpec)
            ) {
                val logoScale by animateFloatAsState(
                    targetValue = if (visible) 1f else 0.8f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ), label = ""
                )
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .scale(logoScale)
                            .clip(CircleShape)
                            .background(BookWhite.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_logo),
                            contentDescription = "Logo",
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "Criar Conta",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BookWhite,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        text = "Junte-se à nossa biblioteca digital",
                        style = MaterialTheme.typography.bodyLarge,
                        color = BookWhite.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Card de cadastro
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
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Text(
                            text = "Dados da Conta",
                            style = MaterialTheme.typography.headlineSmall,
                            color = BookDark,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "Preencha as informações abaixo",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BookGrey40
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Campo de nome
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = { Text("Nome completo") },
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

                        Spacer(modifier = Modifier.height(20.dp))

                        // Campo de email
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("E-mail") },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Email, 
                                    contentDescription = null,
                                    tint = BookBlue40
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BookBlue40,
                                focusedLabelColor = BookBlue40,
                                cursorColor = BookBlue40
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Campo de senha
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Senha") },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Lock, 
                                    contentDescription = null,
                                    tint = BookBlue40
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Filled.Lock else Icons.Filled.Lock,
                                        contentDescription = if (passwordVisible) "Ocultar senha" else "Mostrar senha",
                                        tint = BookGrey40
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BookBlue40,
                                focusedLabelColor = BookBlue40,
                                cursorColor = BookBlue40
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Campo de confirmar senha
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Confirmar senha") },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Lock, 
                                    contentDescription = null,
                                    tint = BookBlue40
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                    Icon(
                                        imageVector = if (confirmPasswordVisible) Icons.Filled.Lock else Icons.Filled.Lock,
                                        contentDescription = if (confirmPasswordVisible) "Ocultar senha" else "Mostrar senha",
                                        tint = BookGrey40
                                    )
                                }
                            },
                            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = if (password == confirmPassword && confirmPassword.isNotEmpty()) SuccessGreen else BookBlue40,
                                focusedLabelColor = if (password == confirmPassword && confirmPassword.isNotEmpty()) SuccessGreen else BookBlue40,
                                cursorColor = BookBlue40
                            ),
                            isError = confirmPassword.isNotEmpty() && password != confirmPassword,
                            supportingText = {
                                if (confirmPassword.isNotEmpty() && password != confirmPassword) {
                                    Text(
                                        text = "As senhas não coincidem",
                                        color = ErrorRed,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Botão de cadastrar
                        Button(
                            onClick = {
                                when {
                                    username.isBlank() -> {
                                        Toast.makeText(context, "Preencha o nome", Toast.LENGTH_SHORT).show()
                                    }
                                    email.isBlank() -> {
                                        Toast.makeText(context, "Preencha o e-mail", Toast.LENGTH_SHORT).show()
                                    }
                                    password.isBlank() -> {
                                        Toast.makeText(context, "Preencha a senha", Toast.LENGTH_SHORT).show()
                                    }
                                    password != confirmPassword -> {
                                        Toast.makeText(context, "Senhas não coincidem", Toast.LENGTH_SHORT).show()
                                    }
                                    password.length < 6 -> {
                                        Toast.makeText(context, "Senha deve ter pelo menos 6 caracteres", Toast.LENGTH_SHORT).show()
                                    }
                                    else -> {
                                        loading = true
                                        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                                            .addOnCompleteListener { task ->
                                                loading = false
                                                if (task.isSuccessful) {
                                                    val user = FirebaseAuth.getInstance().currentUser
                                                    val profileUpdates = UserProfileChangeRequest.Builder()
                                                        .setDisplayName(username)
                                                        .build()
                                                    user?.updateProfile(profileUpdates)?.addOnCompleteListener { _ ->
                                                        // Salva o usuário no Firestore
                                                        val userId = user.uid
                                                        val userMap = hashMapOf(
                                                            "username" to username,
                                                            "email" to email
                                                        )
                                                        FirebaseFirestore.getInstance().collection("usuarios")
                                                            .document(userId)
                                                            .set(userMap)
                                                            .addOnSuccessListener {
                                                                Toast.makeText(context, "Conta criada com sucesso!", Toast.LENGTH_SHORT).show()
                                                                onRegisterComplete()
                                                            }
                                                            .addOnFailureListener { e ->
                                                                Toast.makeText(context, "Erro ao salvar dados: ${e.message}", Toast.LENGTH_SHORT).show()
                                                            }
                                                    }
                                                } else {
                                                    Toast.makeText(context, "Erro ao criar conta: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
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
                                Text(
                                    "Criar Conta",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Divider
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Divider(
                                modifier = Modifier.weight(1f),
                                color = BookGrey40.copy(alpha = 0.3f)
                            )
                            Text(
                                text = "ou",
                                modifier = Modifier.padding(horizontal = 16.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = BookGrey40
                            )
                            Divider(
                                modifier = Modifier.weight(1f),
                                color = BookGrey40.copy(alpha = 0.3f)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Botão de voltar ao login
                        TextButton(
                            onClick = onRegisterComplete,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Já tem uma conta? Entre aqui",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BookBlue40,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
