package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                SehatYukAppContainer()
            }
        }
    }

    // --- FUNGSI LOGIKA (Tetap Sama, Tidak Berubah) ---
    private fun validateInput(name: String, weight: String, height: String, age: String): Boolean {
        return name.isNotBlank() && weight.isNotBlank() && height.isNotBlank() && age.isNotBlank()
    }

    private fun calculateBMI(weight: Double, height: Double): String {
        val heightInMeters = height / 100
        val bmi = if (heightInMeters > 0) weight / (heightInMeters * heightInMeters) else 0.0
        val category = when {
            bmi < 18.5 -> "Kurus (Underweight)"
            bmi < 25.0 -> "Normal"
            else -> "Kelebihan Berat (Overweight)"
        }
        return "${String.format("%.1f", bmi)} ($category)"
    }

    private fun calculateBMR(weight: Double, height: Double, age: Int): Double {
        return (10 * weight) + (6.25 * height) - (5 * age) + 5
    }
    // ------------------------------------------------

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SehatYukAppContainer() {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MonitorHeart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SehatYuk", fontWeight = FontWeight.Bold)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        ) { innerPadding ->
            SehatYukAppContent(modifier = Modifier.padding(innerPadding))
        }
    }

    @Composable
    fun SehatYukAppContent(modifier: Modifier = Modifier) {
        var name by remember { mutableStateOf("") }
        var weight by remember { mutableStateOf("") }
        var height by remember { mutableStateOf("") }
        var age by remember { mutableStateOf("") }
        var bmiResult by remember { mutableStateOf("") }
        var bmrResult by remember { mutableStateOf("") }

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp) // Lebih lebar jarak samping
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp) // Lebih lapang
        ) {
            // Teks Sambutan
            Text(
                text = "Hallo! Yuk cek kesehatan kamu.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Start)
            )

            // --- BAGIAN INPUT (Rounded & Icon) ---
            StylishInputField(
                value = name,
                onValueChange = { name = it },
                label = "Nama",
                icon = Icons.Default.Person
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StylishInputField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = "Berat (kg)",
                    icon = Icons.Default.QueryStats,
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
                StylishInputField(
                    value = height,
                    onValueChange = { height = it },
                    label = "Tinggi (cm)",
                    icon = Icons.Default.Calculate,
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
            }
            StylishInputField(
                value = age,
                onValueChange = { age = it },
                label = "Umur (tahun)",
                icon = Icons.Default.QueryStats,
                keyboardType = KeyboardType.Number,
                modifier = Modifier.fillMaxWidth(0.5f) // Umur cuma setengah lebar
            )

            // --- BAGIAN TOMBOL (Modern Buttons) ---
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Tombol BMI (Primary)
                Button(
                    onClick = {
                        if (validateInput(name, weight, height, age)) {
                            val w = weight.toDoubleOrNull() ?: 0.0
                            val h = height.toDoubleOrNull() ?: 0.0
                            bmiResult = calculateBMI(w, h)
                        } else {
                            bmiResult = "Data tidak lengkap!"
                        }
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(25.dp) // Kapsul
                ) {
                    Text("Cek BMI")
                }

                // Tombol BMR (Secondary)
                OutlinedButton(
                    onClick = {
                        if (validateInput(name, weight, height, age)) {
                            val w = weight.toDoubleOrNull() ?: 0.0
                            val h = height.toDoubleOrNull() ?: 0.0
                            val a = age.toIntOrNull() ?: 0
                            val bmr = calculateBMR(w, h, a)
                            bmrResult = "${String.format("%.0f", bmr)} kkal"
                        } else {
                            bmrResult = "Data tidak lengkap!"
                        }
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text("Cek Kalori (BMR)")
                }
            }

            // --- BAGIAN HASIL (Card Gradient) ---
            if (bmiResult.isNotEmpty() || bmrResult.isNotEmpty()) {
                ResultDisplayCard(
                    title = if (name.isNotBlank()) "Hasil Untuk $name" else "Hasil Kesehatan",
                    bmi = bmiResult,
                    bmr = bmrResult
                )
            }

            Spacer(modifier = Modifier.height(24.dp)) // Jarak bawah
        }
    }

    // --- KOMPONEN UI TAMBAHAN AGAR KODE BERSIH ---

    @Composable
    fun StylishInputField(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        icon: ImageVector,
        keyboardType: KeyboardType = KeyboardType.Text,
        modifier: Modifier = Modifier
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = {
                Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            modifier = modifier,
            shape = RoundedCornerShape(25.dp), // Bentuk kapsul
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                disabledContainerColor = MaterialTheme.colorScheme.surface,
                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant
            )
        )
    }

    @Composable
    fun ResultDisplayCard(title: String, bmi: String, bmr: String) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            shape = RoundedCornerShape(25.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp) // Elevasi halus
        ) {
            Column(
                modifier = Modifier
                    .background(
                        // Gradien lembut
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    )
                    .padding(24.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))

                if (bmi.isNotEmpty()) {
                    ResultText(label = "Indeks Massa Tubuh (BMI):", value = bmi)
                }
                if (bmr.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    ResultText(label = "Kebutuhan Kalori Minimal (BMR):", value = bmr)
                }
            }
        }
    }

    @Composable
    fun ResultText(label: String, value: String) {
        Column {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

// --- FUNGSI PREVIEW YANG DIPERBAIKI ---
@Preview(showBackground = true)
@Composable
fun SehatYukPreview() {
    MyApplicationTheme {
        // Jangan panggil MainActivity(), langsung panggil kontainernya saja
        MainActivity().SehatYukAppContainer()
    }
}