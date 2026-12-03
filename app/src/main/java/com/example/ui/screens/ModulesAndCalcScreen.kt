package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CalculationType
import com.example.data.model.LegalAlert
import com.example.data.model.LegalCase
import com.example.data.model.LexModuleInfo
import com.example.data.model.LexParaguayCatalog
import com.example.data.model.SavedCalculation
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.openExternalSafely
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LineNavyGold
import com.example.ui.theme.Navy900
import com.example.ui.viewmodel.HonorariosInstancia
import com.example.ui.viewmodel.HonorariosModalidad
import com.example.ui.viewmodel.HonorariosResult
import com.example.ui.viewmodel.LaboralResult
import com.example.ui.viewmodel.UiState
import com.example.util.ExportHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModulesAndCalcScreen(
    initialSubTab: Int,
    initialCalcMode: Int = 0,
    calculationsState: UiState<List<SavedCalculation>>,
    casesState: UiState<List<LegalCase>>,
    alertsState: UiState<List<LegalAlert>>,
    onCalculateHonorarios: (Long, HonorariosInstancia, HonorariosModalidad) -> HonorariosResult,
    onCalculateLaboral: (Long, Int, Int, Boolean, Int) -> LaboralResult,
    onSaveCalculation: (CalculationType, String, Long, Long, Long, String, String) -> Unit,
    onDeleteCalculation: (String) -> Unit,
    onSendToLexia: (String) -> Unit,
    onGoToVigilancia: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var activeSubTab by rememberSaveable(initialSubTab) { mutableIntStateOf(initialSubTab) }
    var calcMode by rememberSaveable(initialCalcMode) { mutableIntStateOf(initialCalcMode) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var modulePage by rememberSaveable { mutableIntStateOf(0) }
    var selectedModule by remember { mutableStateOf<LexModuleInfo?>(null) }

    val openUrlSafely: (String) -> Unit = { url ->
        if (!openExternalSafely(context, url)) {
            onShowMessage("No se encontró un navegador para abrir $url")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Barra de pestañas superior sin scroll
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (activeSubTab == 0) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { activeSubTab = 0 }
                        .testTag("subtab_modules")
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "12 Módulos LEX IA",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (activeSubTab == 0) FontWeight.Bold else FontWeight.Medium,
                        color = if (activeSubTab == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (activeSubTab == 1) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { activeSubTab = 1 }
                        .testTag("subtab_calculators")
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Calculadoras",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (activeSubTab == 1) FontWeight.Bold else FontWeight.Medium,
                        color = if (activeSubTab == 1) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (activeSubTab == 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        modulePage = 0
                    },
                    placeholder = { Text("Buscar módulo, ley (1376, 213, 7593)...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("modules_search_input")
                )
            }

            val filteredModules = remember(searchQuery) {
                val q = searchQuery.trim().lowercase()
                if (q.isEmpty()) LexParaguayCatalog.modules
                else LexParaguayCatalog.modules.filter {
                    it.title.lowercase().contains(q) ||
                        it.summary.lowercase().contains(q) ||
                        it.legalBasis.lowercase().contains(q) ||
                        it.number.lowercase().contains(q)
                }
            }

            // Paginación compacta para cero scroll (6 módulos por vista en grid 2x3 / 3x2)
            val pageSize = 6
            val pageCount = ((filteredModules.size + pageSize - 1) / pageSize).coerceAtLeast(1)
            val safePage = modulePage.coerceIn(0, pageCount - 1)
            val pageItems = filteredModules.drop(safePage * pageSize).take(pageSize)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mostrando ${pageItems.size} de ${filteredModules.size} módulos",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (pageCount > 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = safePage == 0,
                            onClick = { modulePage = 0 },
                            label = { Text("01 – 06") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPrimary,
                                selectedLabelColor = Color(0xFF1A1408)
                            )
                        )
                        FilterChip(
                            selected = safePage == 1,
                            onClick = { modulePage = 1 },
                            label = { Text("07 – 12") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPrimary,
                                selectedLabelColor = Color(0xFF1A1408)
                            )
                        )
                    }
                }
            }

            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val columns = if (maxWidth >= 700.dp) 3 else 2
                val rows = pageItems.chunked(columns)

                if (filteredModules.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(15.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No se encontraron módulos para \"$searchQuery\".",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { mod ->
                                    ModuleGridCard(
                                        mod = mod,
                                        onClick = { selectedModule = mod },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                                repeat(columns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Box(modifier = Modifier.weight(1f)) {
                CalculatorsPane(
                    calcMode = calcMode,
                    onChangeCalcMode = { calcMode = it },
                    calculationsState = calculationsState,
                    casesState = casesState,
                    alertsState = alertsState,
                    onCalculateHonorarios = onCalculateHonorarios,
                    onCalculateLaboral = onCalculateLaboral,
                    onSaveCalculation = onSaveCalculation,
                    onDeleteCalculation = onDeleteCalculation,
                    onOpenUrl = openUrlSafely,
                    onShowMessage = onShowMessage
                )
            }
        }
    }

    // Hoja de detalle e interacción real del módulo seleccionado
    selectedModule?.let { mod ->
        var rawPrivacyInput by remember(mod.number) { mutableStateOf("") }
        var anonymizedPreview by remember(mod.number) { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { selectedModule = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${mod.number} · ${mod.title}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = mod.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Fundamento: ${mod.legalBasis}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                // Herramienta local interactiva para MÓDULO 12 Privacidad (Ley 7593/2025)
                if (mod.number == "MÓDULO 12") {
                    OutlinedTextField(
                        value = rawPrivacyInput,
                        onValueChange = { rawPrivacyInput = it },
                        label = { Text("Pega texto con C.I., RUC, correo o teléfono") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3
                    )
                    GoldPrimaryButton(
                        text = "Anonimizar localmente (Ley 7593/2025)",
                        icon = Icons.Default.Shield,
                        enabled = rawPrivacyInput.isNotBlank(),
                        onClick = { anonymizedPreview = anonymizeParaguayanPii(rawPrivacyInput) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (anonymizedPreview.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = anonymizedPreview,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                OutlinedButton(
                                    onClick = {
                                        val cleanPrompt = "Analiza jurídicamente el siguiente texto previamente anonimizado:\n$anonymizedPreview"
                                        selectedModule = null
                                        onSendToLexia(cleanPrompt)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Enviar anonimizado a Chat Lexia")
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoldPrimaryButton(
                        text = mod.actionHint,
                        icon = Icons.Default.AutoAwesome,
                        onClick = {
                            selectedModule = null
                            when (mod.number) {
                                "MÓDULO 01" -> {
                                    calcMode = 0
                                    activeSubTab = 1
                                }
                                "MÓDULO 07" -> {
                                    calcMode = 1
                                    activeSubTab = 1
                                }
                                "MÓDULO 03", "MÓDULO 09" -> onGoToVigilancia()
                                else -> onSendToLexia(mod.aiPromptTemplate)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { openUrlSafely(mod.officialUrl) },
                        shape = RoundedCornerShape(11.dp)
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Fuente")
                    }
                }
                if (mod.number in setOf("MÓDULO 01", "MÓDULO 03", "MÓDULO 07", "MÓDULO 09")) {
                    OutlinedButton(
                        onClick = {
                            selectedModule = null
                            onSendToLexia(mod.aiPromptTemplate)
                        },
                        shape = RoundedCornerShape(11.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Consultar también en Chat Lexia")
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun ModuleGridCard(
    mod: LexModuleInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(11.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = mod.number,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldDeep,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = GoldDeep,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column {
                Text(
                    text = mod.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = mod.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${mod.actionHint} →",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CalculatorsPane(
    calcMode: Int,
    onChangeCalcMode: (Int) -> Unit,
    calculationsState: UiState<List<SavedCalculation>>,
    casesState: UiState<List<LegalCase>>,
    alertsState: UiState<List<LegalAlert>>,
    onCalculateHonorarios: (Long, HonorariosInstancia, HonorariosModalidad) -> HonorariosResult,
    onCalculateLaboral: (Long, Int, Int, Boolean, Int) -> LaboralResult,
    onSaveCalculation: (CalculationType, String, Long, Long, Long, String, String) -> Unit,
    onDeleteCalculation: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    var montoText by rememberSaveable { mutableStateOf("50000000") }
    var instancia by rememberSaveable { mutableStateOf(HonorariosInstancia.PRIMERA) }
    var modalidad by rememberSaveable { mutableStateOf(HonorariosModalidad.PORCENTAJE) }
    var tituloHonorarios by rememberSaveable { mutableStateOf("Regulación de Honorarios") }

    var salarioText by rememberSaveable { mutableStateOf("3500000") }
    var aniosText by rememberSaveable { mutableStateOf("3") }
    var mesesAnioText by rememberSaveable { mutableStateOf("8") }
    var horasExtrasText by rememberSaveable { mutableStateOf("10") }
    var esDespido by rememberSaveable { mutableStateOf(true) }

    val savedList = (calculationsState as? UiState.Success)?.data ?: emptyList()
    val cases = (casesState as? UiState.Success)?.data ?: emptyList()
    val alerts = (alertsState as? UiState.Success)?.data ?: emptyList()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = calcMode == 0,
                onClick = { onChangeCalcMode(0) },
                label = { Text("Honorarios Ley 1376/88") },
                leadingIcon = { Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(15.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldPrimary,
                    selectedLabelColor = Color(0xFF1A1408)
                )
            )
            FilterChip(
                selected = calcMode == 1,
                onClick = { onChangeCalcMode(1) },
                label = { Text("Liquidación Ley 213/93") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldPrimary,
                    selectedLabelColor = Color(0xFF1A1408)
                )
            )
            FilterChip(
                selected = calcMode == 2,
                onClick = { onChangeCalcMode(2) },
                label = { Text("Historial (${savedList.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldPrimary,
                    selectedLabelColor = Color(0xFF1A1408)
                )
            )
        }

        when (calcMode) {
            0 -> {
                val monto = montoText.toLongOrNull() ?: 0L
                val res = remember(monto, instancia, modalidad) {
                    onCalculateHonorarios(monto, instancia, modalidad)
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = tituloHonorarios,
                                    onValueChange = { tituloHonorarios = it },
                                    label = { Text("Referencia") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = montoText,
                                    onValueChange = { montoText = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Monto (Gs.)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("honorarios_monto_input")
                                )
                            }

                            Text("Instancia procesal", style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                HonorariosInstancia.entries.forEach { item ->
                                    FilterChip(
                                        selected = instancia == item,
                                        onClick = { instancia = item },
                                        label = { Text(item.label) }
                                    )
                                }
                            }

                            Text("Modalidad de cálculo", style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                HonorariosModalidad.entries.forEach { mod ->
                                    FilterChip(
                                        selected = modalidad == mod,
                                        onClick = { modalidad = mod },
                                        label = { Text(mod.label) }
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(11.dp)) {
                                        Text("Mínimo estimado", style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            text = ExportHelper.formatGs(res.minGs),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Surface(
                                    color = Navy900,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, LineNavyGold),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(11.dp)) {
                                        Text(
                                            "Máximo estimado",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldLight
                                        )
                                        Text(
                                            text = ExportHelper.formatGs(res.maxGs),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color(0xFFF6EFDD)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Fundamento: ${res.fundamento} · Jornal MTESS ref.: Gs. 117.077",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GoldPrimaryButton(
                                    text = "Guardar en la nube",
                                    icon = Icons.Default.BookmarkAdd,
                                    onClick = {
                                        onSaveCalculation(
                                            CalculationType.HONORARIOS,
                                            tituloHonorarios.ifBlank { "Honorarios ${instancia.label}" },
                                            monto,
                                            res.minGs,
                                            res.maxGs,
                                            "${instancia.label} · ${modalidad.label}",
                                            res.fundamento
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("save_honorarios_button")
                                )
                                TextButton(onClick = { onOpenUrl("https://www.bacn.gov.py/leyes-paraguayas") }) {
                                    Text("BACN ↗", color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                val salario = salarioText.toLongOrNull() ?: 0L
                val anios = aniosText.toIntOrNull() ?: 0
                val meses = (mesesAnioText.toIntOrNull() ?: 1).coerceIn(1, 12)
                val hex = horasExtrasText.toIntOrNull() ?: 0
                val labRes = remember(salario, anios, meses, esDespido, hex) {
                    onCalculateLaboral(salario, anios, meses, esDespido, hex)
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = salarioText,
                                onValueChange = { salarioText = it.filter { c -> c.isDigit() } },
                                label = { Text("Salario mensual (Gs.)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = aniosText,
                                    onValueChange = { aniosText = it.filter { c -> c.isDigit() } },
                                    label = { Text("Años antig.") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = mesesAnioText,
                                    onValueChange = { mesesAnioText = it.filter { c -> c.isDigit() } },
                                    label = { Text("Meses año") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = horasExtrasText,
                                    onValueChange = { horasExtrasText = it.filter { c -> c.isDigit() } },
                                    label = { Text("H. extras") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (esDespido) "Motivo: Despido injustificado" else "Motivo: Renuncia voluntaria",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Switch(checked = esDespido, onCheckedChange = { esDespido = it })
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text("Preaviso: ${ExportHelper.formatGs(labRes.preavisoGs)}", style = MaterialTheme.typography.bodySmall)
                                Text("Indemnización: ${ExportHelper.formatGs(labRes.indemnizacionGs)}", style = MaterialTheme.typography.bodySmall)
                                Text("Vacaciones prop.: ${ExportHelper.formatGs(labRes.vacacionesGs)}", style = MaterialTheme.typography.bodySmall)
                                Text("Aguinaldo prop.: ${ExportHelper.formatGs(labRes.aguinaldoGs)}", style = MaterialTheme.typography.bodySmall)
                                Text("Horas extras (+50%): ${ExportHelper.formatGs(labRes.horasExtrasGs)}", style = MaterialTheme.typography.bodySmall)
                                HorizontalDivider(modifier = Modifier.padding(vertical = 3.dp))
                                Text(
                                    text = "Total estimado: ${ExportHelper.formatGs(labRes.totalGs)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldDeep
                                )
                            }
                        }

                        GoldPrimaryButton(
                            text = "Guardar liquidación en la nube",
                            icon = Icons.Default.BookmarkAdd,
                            onClick = {
                                onSaveCalculation(
                                    CalculationType.LABORAL,
                                    if (esDespido) "Liquidación por Despido" else "Liquidación por Renuncia",
                                    salario,
                                    labRes.totalGs,
                                    labRes.totalGs,
                                    "Antigüedad: $anios años · Meses: $meses · H. extras: $hex",
                                    labRes.fundamento
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            else -> {
                var historyPage by rememberSaveable { mutableIntStateOf(0) }
                val perPage = 4
                val totalPages = ((savedList.size + perPage - 1) / perPage).coerceAtLeast(1)
                val safePage = historyPage.coerceIn(0, totalPages - 1)
                val visibleCalcs = savedList.drop(safePage * perPage).take(perPage)

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Historial guardado (${savedList.size})",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = {
                                        ExportHelper.exportReportPdf(
                                            context = context,
                                            userName = "Profesional LEX IA",
                                            cases = cases,
                                            calculations = savedList,
                                            alerts = alerts
                                        ).onSuccess { context.startActivity(Intent.createChooser(it, "Compartir PDF")) }
                                            .onFailure { onShowMessage(it.localizedMessage ?: "Error PDF") }
                                    }
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Exportar PDF", tint = GoldDeep)
                                }
                                IconButton(
                                    onClick = {
                                        ExportHelper.exportReportCsv(
                                            context = context,
                                            cases = cases,
                                            calculations = savedList,
                                            alerts = alerts
                                        ).onSuccess { context.startActivity(Intent.createChooser(it, "Compartir CSV")) }
                                            .onFailure { onShowMessage(it.localizedMessage ?: "Error CSV") }
                                    }
                                ) {
                                    Icon(Icons.Default.TableChart, contentDescription = "Exportar CSV", tint = GoldDeep)
                                }
                            }
                        }

                        if (savedList.isEmpty()) {
                            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Todavía no guardaste cálculos en la nube.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                visibleCalcs.forEach { calc ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 11.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(calc.titulo, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(
                                                    text = "${ExportHelper.formatGs(calc.resultadoMin)} – ${ExportHelper.formatGs(calc.resultadoMax)}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = GoldDeep,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${calc.detalle} · ${calc.fundamentoLegal}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            IconButton(onClick = { onDeleteCalculation(calc.id) }) {
                                                Icon(
                                                    Icons.Default.DeleteOutline,
                                                    contentDescription = "Eliminar cálculo guardado",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (totalPages > 1) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = { historyPage = (safePage - 1).coerceAtLeast(0) },
                                        enabled = safePage > 0
                                    ) { Text("← Anterior") }
                                    Text(
                                        text = "Página ${safePage + 1} de $totalPages",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    TextButton(
                                        onClick = { historyPage = (safePage + 1).coerceAtMost(totalPages - 1) },
                                        enabled = safePage < totalPages - 1
                                    ) { Text("Siguiente →") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun anonymizeParaguayanPii(input: String): String {
    var out = input
    out = out.replace(Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"), "[EMAIL_ANONIMIZADO]")
    out = out.replace(Regex("\\b\\d{1,2}\\.?\\d{3}\\.?\\d{3}(?:-\\d)?\\b"), "[CI_RUC_ANONIMIZADO]")
    out = out.replace(Regex("(?:\\+?595|0)?\\s?9\\d{2}[\\s-]?\\d{3}[\\s-]?\\d{3}"), "[TELEFONO_ANONIMIZADO]")
    return out
}
