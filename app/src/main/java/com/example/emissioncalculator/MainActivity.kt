package com.example.emissioncalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                EmissionApp()
            }
        }
    }
}

@Composable
fun EmissionApp() {
    // cool scrollable container
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            "Emission Calculator",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // coal
        CoalSection()

        HorizontalDivider()

        // oil
        OilSection()

        HorizontalDivider()

        // gas
        GasSection()

        Spacer(modifier = Modifier.height(50.dp))
    }
}

// coal
@Composable
fun CoalSection() {
    var fuelAmount by remember { mutableStateOf("1096363") }

    val amount = fuelAmount.toDoubleOrNull() ?: 0.0
    val result = EmissionCalculator.calculateEmission(
        fuelAmount = amount,
        fuel = EmissionCalculator.donetskGasCoal,
        flyAshShare = 0.8, // a_vin
        flyAshCombustible = 1.5, // G_vin
        captureEfficiency = 0.985 // n_zu
    )

    CardSection(title = "Solid Fuel (Coal)") {
        OutlinedTextField(
            value = fuelAmount,
            onValueChange = { fuelAmount = it },
            label = { Text("Fuel Amount (Tonnes)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        ResultText("Emission Index", result.emissionIndex, "g/GJ")
        ResultText("Gross Emission", result.totalEmission, "Tonnes")
    }
}

// oil
@Composable
fun OilSection() {
    var fuelAmount by remember { mutableStateOf("70945") }


    val amount = fuelAmount.toDoubleOrNull() ?: 0.0
    val result = EmissionCalculator.calculateEmission(
        fuelAmount = amount,
        fuel = EmissionCalculator.highSulfurFuelOil,
        flyAshShare = 1.0,
        flyAshCombustible = 0.0,
        captureEfficiency = 0.985
    )

    CardSection(title = "Mazut") {
        OutlinedTextField(
            value = fuelAmount,
            onValueChange = { fuelAmount = it },
            label = { Text("Fuel Amount (Tonnes)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        ResultText("Emission Index", result.emissionIndex, "g/GJ")
        ResultText("Gross Emission", result.totalEmission, "Tonnes")
    }
}

// gas
@Composable
fun GasSection() {
    var fuelAmount by remember { mutableStateOf("84762") }

    // gas has 0 ash, so result is always 0
    val amount = fuelAmount.toDoubleOrNull() ?: 0.0
    val result = EmissionCalculator.calculateEmission(
        fuelAmount = amount,
        fuel = EmissionCalculator.naturalGas,
        flyAshShare = 1.0,
        flyAshCombustible = 0.0,
        captureEfficiency = 0.985
    )

    CardSection(title = "Natural Gas") {
        OutlinedTextField(
            value = fuelAmount,
            onValueChange = { fuelAmount = it },
            label = { Text("Fuel Amount (m³)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        ResultText("Emission Index", result.emissionIndex, "g/GJ")
        ResultText("Gross Emission", result.totalEmission, "Tonnes")

        Spacer(modifier = Modifier.height(16.dp))

        // the man, the myth, the legend. THE JOKE
        Text(
            text = "Should've learned at school. it's 0, lmaoo",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // funny monkey haha
        val image = painterResource(id = R.drawable.monkey)

        Image(
            painter = image,
            contentDescription = "Laughing Monkey",
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Fit
        )
    }
}

// helpers
@Composable
fun CardSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun ResultText(label: String, value: Double, unit: String) {
    Column(modifier = Modifier.padding(top = 8.dp)) {
        Text(text = "$label:", fontWeight = FontWeight.SemiBold)
        Text(
            text = "%.2f %s".format(Locale.US, value, unit),
            fontSize = 18.sp
        )
    }
}