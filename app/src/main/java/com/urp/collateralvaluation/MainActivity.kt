package com.urp.collateralvaluation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.urp.collateralvaluation.data.Valuation
import com.urp.collateralvaluation.data.ValuationApi
import com.urp.collateralvaluation.data.ValuationResult
import com.urp.collateralvaluation.ui.theme.CollateralValuationTheme
import kotlinx.coroutines.launch

private const val BASE_URL = "https://7k045efpne.execute-api.us-east-1.amazonaws.com/v1"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CollateralValuationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val api = remember { ValuationApi(BASE_URL) }
                    ValuationScreen(api = api, modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun ValuationScreen(api: ValuationApi, modifier: Modifier = Modifier) {
    var assetId by rememberSaveable { mutableStateOf("CAA-0001") }
    var valuationId by rememberSaveable { mutableStateOf("VAL-0001") }
    var loading by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<ValuationResult?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Collateral Asset Administration",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            "BIAN v12 · Valuation · Retrieve",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = assetId,
            onValueChange = { assetId = it },
            label = { Text("ID del activo en garantía") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = valuationId,
            onValueChange = { valuationId = it },
            label = { Text("ID de la valuación") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                scope.launch {
                    loading = true
                    result = null
                    result = api.retrieve(assetId, valuationId)
                    loading = false
                }
            },
            enabled = !loading && assetId.isNotBlank() && valuationId.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Consultar valuación")
        }

        if (loading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }

        when (val r = result) {
            is ValuationResult.Success -> ValuationCard(r.valuation)
            ValuationResult.NotFound -> MessageCard("No se encontró una valuación con esos IDs (404).")
            is ValuationResult.Error -> MessageCard(r.message)
            null -> Unit
        }
    }
}

@Composable
private fun ValuationCard(v: Valuation) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "Valuación ${v.valuationid}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider()
            DataRow("Activo", v.collateralassetadministrationid)
            DataRow("Tipo de activo", v.collateralAssetType)
            DataRow("Tipo de valuación", v.valuationType)
            DataRow("Fecha", v.valuationDate)
            DataRow(
                "Monto",
                v.valuationAmount?.let { "${v.currency ?: ""} ${"%,.2f".format(it)}" }
            )
            DataRow("Tasador", v.appraiser)
            DataRow("Estado", v.status)
        }
    }
}

@Composable
private fun DataRow(label: String, value: String?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value ?: "-",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MessageCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    ) {
        Text(message, modifier = Modifier.padding(16.dp))
    }
}