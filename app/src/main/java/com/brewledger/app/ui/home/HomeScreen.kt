package com.brewledger.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Coffee
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brewledger.app.data.local.entity.CoffeeWithStats
import com.brewledger.app.domain.RestTimeEstimator
import com.brewledger.app.ui.components.CoffeeBeanIcon
import com.brewledger.app.ui.components.DailyWallpaperBackground
import com.brewledger.app.ui.components.GlassCard
import com.brewledger.app.ui.components.V60DripperIcon
import com.brewledger.app.ui.theme.BrewThemeMode
import com.brewledger.app.ui.theme.LocalBrewThemeMode
import com.brewledger.app.ui.theme.ThemePreferenceStore
import com.brewledger.app.ui.theme.CopperAccent
import com.brewledger.app.ui.theme.MutedSand
import com.brewledger.app.ui.theme.PositiveSage
import com.brewledger.app.ui.theme.SoftCream
import com.brewledger.app.ui.theme.WarmAmber
import com.brewledger.app.ui.theme.WarningCoral
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    onOpenCoffee: (Long) -> Unit,
    onStartBrew: (Long) -> Unit,
    onOpenExplorer: () -> Unit,
    onOpenRecipes: () -> Unit,
    onOpenInsights: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var showCoffeePicker by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    val currentTheme = LocalBrewThemeMode.current
    var replaceOnImport by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackup { json ->
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val json = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.getOrNull()
            if (!json.isNullOrBlank()) {
                viewModel.importBackup(json, replaceExisting = replaceOnImport)
            }
        }
    }

    val greeting = remember {
        when (LocalTime.now().hour) {
            in 4..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    val todayLabel = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMM", Locale.getDefault()))
    }

    DailyWallpaperBackground(scrimAlpha = 0.22f) {
        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = {
                        when {
                            state.coffees.isEmpty() -> showAddDialog = true
                            state.coffees.size == 1 -> onStartBrew(state.coffees.first().id)
                            else -> showCoffeePicker = true
                        }
                    },
                    containerColor = CopperAccent,
                    contentColor = Color(0xFF1A110A),
                    icon = { Icon(Icons.Rounded.LocalCafe, contentDescription = null) },
                    text = { Text("New Brew", fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = todayLabel.uppercase(Locale.getDefault()),
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmAmber
                            )
                            IconButton(onClick = { showAddDialog = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add Coffee",
                                    tint = CopperAccent
                                )
                            }
                        }
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.displaySmall,
                            color = SoftCream,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Coffee shelf, rest tracker & inventory",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSand
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 18.dp,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { showThemeDialog = true }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Palette,
                                        contentDescription = "Choose Theme",
                                        tint = WarmAmber
                                    )
                                }
                                IconButton(onClick = onOpenInsights) {
                                    Icon(
                                        imageVector = Icons.Rounded.BarChart,
                                        contentDescription = "Insights",
                                        tint = PositiveSage
                                    )
                                }
                                IconButton(onClick = onOpenRecipes) {
                                    Icon(
                                        imageVector = Icons.Rounded.MenuBook,
                                        contentDescription = "Pour-Over Recipes",
                                        tint = CopperAccent
                                    )
                                }
                                IconButton(onClick = { showBackupDialog = true }) {
                                    Icon(
                                        imageVector = Icons.Rounded.ImportExport,
                                        contentDescription = "Export / Import Backup",
                                        tint = MutedSand
                                    )
                                }
                                IconButton(onClick = onOpenExplorer) {
                                    Icon(
                                        imageVector = Icons.Rounded.FilterList,
                                        contentDescription = "Explore & Filter All Brews",
                                        tint = WarmAmber
                                    )
                                }
                            }
                        }
                    }
                }

                // Shelf filter strip + Explore shortcut
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ShelfFilter.entries.forEach { filter ->
                            FilterChip(
                                selected = state.shelfFilter == filter,
                                onClick = { viewModel.setShelfFilter(filter) },
                                label = { Text(filter.label) }
                            )
                        }
                    }
                }

                if (state.coffees.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CoffeeBeanIcon(size = 30.dp)
                                V60DripperIcon(size = 30.dp)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = when (state.shelfFilter) {
                                    ShelfFilter.ARCHIVED -> "No archived coffees yet"
                                    ShelfFilter.RESTING -> "No coffees currently resting"
                                    ShelfFilter.READY -> "No rested coffees ready yet"
                                    ShelfFilter.ALL -> "Your coffee shelf is empty"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = SoftCream
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Add a newly ordered coffee to get its estimated rest time, countdown, and automatic gram inventory tracking.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSand
                            )
                            if (state.shelfFilter != ShelfFilter.ARCHIVED) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(onClick = { showAddDialog = true }) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Add Coffee Order")
                                }
                            }
                        }
                    }
                } else {
                    items(state.coffees, key = { it.id }) { coffee ->
                        CoffeeSummaryCard(
                            coffee = coffee,
                            onClick = { onOpenCoffee(coffee.id) },
                            onToggleArchive = { viewModel.toggleArchive(coffee.id, !coffee.isArchived) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddCoffeeDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, roaster, origin, estate, coffeeType, varietal, alt, process, roast, date, restDays, weight, price, notes ->
                viewModel.addCoffee(name, roaster, origin, estate, coffeeType, varietal, alt, process, roast, date, restDays, weight, price, notes)
                showAddDialog = false
            }
        )
    }

    if (showCoffeePicker) {
        AlertDialog(
            onDismissRequest = { showCoffeePicker = false },
            title = { Text("Select Coffee to Brew") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.coffees.forEach { coffee ->
                        val restHint = if (coffee.isResting()) " · Resting (${coffee.restDaysRemaining()}d)" else " · ${coffee.remainingGrams.roundToInt()}g left"
                        OutlinedButton(
                            onClick = {
                                showCoffeePicker = false
                                onStartBrew(coffee.id)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${coffee.name}$restHint")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCoffeePicker = false }) { Text("Cancel") }
            }
        )
    }

    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = {
                showBackupDialog = false
                viewModel.clearBackupStatus()
            },
            title = { Text("Backup & Restore") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Export all coffees, recipes, brew logs, and saved YouTube tracks to a single JSON file so you can move them to a new phone anytime.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSand
                    )
                    Button(
                        onClick = {
                            exportLauncher.launch("brewledger-backup-${LocalDate.now()}.json")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Export Backup (.json)")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !replaceOnImport,
                            onClick = { replaceOnImport = false },
                            label = { Text("Merge") }
                        )
                        FilterChip(
                            selected = replaceOnImport,
                            onClick = { replaceOnImport = true },
                            label = { Text("Replace All") }
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            importLauncher.launch(arrayOf("application/json", "*/*"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Import Backup (.json)")
                    }
                    state.backupStatusMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelMedium,
                            color = PositiveSage
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showBackupDialog = false
                    viewModel.clearBackupStatus()
                }) { Text("Close") }
            }
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Choose Glass Theme") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BrewThemeMode.entries.forEach { mode ->
                        val selected = mode == currentTheme
                        val swatchColor = Color(mode.swatchHex)
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp,
                            borderColor = if (selected) swatchColor else swatchColor.copy(alpha = 0.28f),
                            onClick = {
                                ThemePreferenceStore.setTheme(context, mode)
                                showThemeDialog = false
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                androidx.compose.foundation.Canvas(modifier = Modifier.size(16.dp)) {
                                    drawCircle(color = swatchColor)
                                }
                                Column {
                                    Text(
                                        text = if (selected) "✓ ${mode.displayName}" else mode.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (selected) swatchColor else SoftCream
                                    )
                                    Text(
                                        text = mode.tagline,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSand
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) { Text("Close") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CoffeeSummaryCard(
    coffee: CoffeeWithStats,
    onClick: () -> Unit,
    onToggleArchive: () -> Unit
) {
    val daysOffRoast = coffee.daysOffRoast()
    val restRemaining = coffee.restDaysRemaining()
    val isResting = coffee.isResting()
    val isEmpty = coffee.remainingGrams <= 0.1f

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = coffee.roaster.uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmAmber
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = coffee.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = SoftCream
                )
                Spacer(modifier = Modifier.height(4.dp))
                val altStr = if (coffee.altitudeMasl > 0) " · ${coffee.altitudeMasl}m" else ""
                Text(
                    text = "${coffee.coffeeType} · ${coffee.origin}$altStr · ${coffee.process} · ${coffee.roastLevel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSand
                )
            }
            IconButton(onClick = onToggleArchive, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = if (coffee.isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                    contentDescription = "Archive",
                    tint = MutedSand,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Resting Status + Inventory Bar
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = when {
                        isEmpty -> WarningCoral
                        isResting -> WarmAmber
                        else -> PositiveSage
                    },
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = when {
                        isEmpty -> "Empty · 0g remaining"
                        isResting -> "Resting · ${restRemaining}d left (Day $daysOffRoast/${coffee.estimatedRestDays})"
                        else -> "Ready · ${daysOffRoast}d off roast"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = when {
                        isEmpty -> WarningCoral
                        isResting -> WarmAmber
                        else -> PositiveSage
                    }
                )
            }
            Text(
                text = "${coffee.remainingGrams.roundToInt()}g / ${coffee.bagWeightGrams.roundToInt()}g${coffee.formattedCostTag()}",
                style = MaterialTheme.typography.labelMedium,
                color = if (isEmpty) WarningCoral else SoftCream
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { coffee.inventoryFraction() },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp),
            color = when {
                isEmpty -> WarningCoral
                isResting -> WarmAmber
                else -> PositiveSage
            },
            trackColor = Color.White.copy(alpha = 0.10f)
        )

        if (coffee.bagTastingNotes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                coffee.bagTastingNotes.take(4).forEach { note ->
                    AssistChip(
                        onClick = onClick,
                        label = { Text(note, style = MaterialTheme.typography.labelMedium) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color.White.copy(alpha = 0.06f),
                            labelColor = SoftCream
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (coffee.brewCount == 1) "1 brew logged" else "${coffee.brewCount} brews logged",
                style = MaterialTheme.typography.labelMedium,
                color = MutedSand
            )
            if (coffee.latestRating != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = CopperAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = String.format(Locale.ROOT, "%.1f", coffee.latestRating),
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftCream
                    )
                }
            } else {
                Text("Not brewed yet", style = MaterialTheme.typography.labelMedium, color = MutedSand)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCoffeeDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, Int, String, String, LocalDate, Int, Float, Float, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var roaster by remember { mutableStateOf("") }
    var origin by remember { mutableStateOf("") }
    var estate by remember { mutableStateOf("") }
    var coffeeType by remember { mutableStateOf("Arabica") }
    var varietal by remember { mutableStateOf("") }
    var altitudeText by remember { mutableStateOf("") }
    var process by remember { mutableStateOf("Natural") }
    var roastLevel by remember { mutableStateOf("Light-Medium") }
    var roastDateText by remember { mutableStateOf(LocalDate.now().toString()) }
    var bagWeightText by remember { mutableStateOf("250") }
    var bagPriceText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val altitudeInt = altitudeText.toIntOrNull() ?: 0
    val autoEstimate = remember(roastLevel, process, altitudeInt) {
        RestTimeEstimator.estimate(roastLevel, process, altitudeInt)
    }
    var restDaysText by remember { mutableStateOf(autoEstimate.recommendedDays.toString()) }
    var userEditedRestDays by remember { mutableStateOf(false) }

    LaunchedEffect(autoEstimate.recommendedDays) {
        if (!userEditedRestDays) {
            restDaysText = autoEstimate.recommendedDays.toString()
        }
    }

    val coffeeTypes = listOf("Arabica", "Robusta", "Excelsa", "Liberica", "Blend")
    val processes = listOf("Natural", "Washed", "Honey", "Anaerobic", "Carbonic")
    val roastLevels = listOf("Light", "Light-Medium", "Medium", "Medium-Dark", "Dark")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Coffee Order") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Coffee Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = roaster,
                    onValueChange = { roaster = it },
                    label = { Text("Roaster *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = origin,
                        onValueChange = { origin = it },
                        label = { Text("Origin") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = altitudeText,
                        onValueChange = { altitudeText = it },
                        label = { Text("Altitude (m)") },
                        placeholder = { Text("1650") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = estate,
                        onValueChange = { estate = it },
                        label = { Text("Estate / Lot") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = varietal,
                        onValueChange = { varietal = it },
                        label = { Text("Varietal") },
                        placeholder = { Text("SL28, S9") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Coffee Type / Species", style = MaterialTheme.typography.labelMedium, color = MutedSand)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    coffeeTypes.forEach { t ->
                        FilterChip(
                            selected = coffeeType == t,
                            onClick = { coffeeType = t },
                            label = { Text(t) }
                        )
                    }
                }

                Text("Process", style = MaterialTheme.typography.labelMedium, color = MutedSand)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    processes.forEach { p ->
                        FilterChip(
                            selected = process == p,
                            onClick = { process = p },
                            label = { Text(p) }
                        )
                    }
                }

                Text("Roast Level", style = MaterialTheme.typography.labelMedium, color = MutedSand)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    roastLevels.forEach { r ->
                        FilterChip(
                            selected = roastLevel == r,
                            onClick = { roastLevel = r },
                            label = { Text(r) }
                        )
                    }
                }

                // Bag Weight quick presets + custom gram input
                Text("Bag Weight (grams)", style = MaterialTheme.typography.labelMedium, color = MutedSand)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("100", "150", "200", "250", "500", "1000").forEach { preset ->
                        FilterChip(
                            selected = bagWeightText.trim() == preset,
                            onClick = { bagWeightText = preset },
                            label = { Text(if (preset == "1000") "1 kg" else "${preset}g") }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bagWeightText,
                        onValueChange = { bagWeightText = it },
                        label = { Text("Bag Weight (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bagPriceText,
                        onValueChange = { bagPriceText = it },
                        label = { Text("Price ₹ (opt)") },
                        placeholder = { Text("580") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Auto-estimated rest time + editable override
                Text(
                    text = autoEstimate.rationale,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmAmber
                )
                OutlinedTextField(
                    value = restDaysText,
                    onValueChange = {
                        restDaysText = it
                        userEditedRestDays = true
                    },
                    label = { Text("Estimated Rest Days (editable)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = roastDateText,
                    onValueChange = { roastDateText = it },
                    label = { Text("Roast Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Bag Tasting Notes (comma-separated)") },
                    placeholder = { Text("Berry, Cocoa, Jasmine") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedDate = runCatching { LocalDate.parse(roastDateText.trim()) }
                        .getOrDefault(LocalDate.now())
                    val restDays = restDaysText.toIntOrNull() ?: autoEstimate.recommendedDays
                    val weight = bagWeightText.toFloatOrNull() ?: 250f
                    val price = bagPriceText.toFloatOrNull() ?: 0f
                    onSave(
                        name, roaster, origin, estate, coffeeType, varietal,
                        altitudeInt, process, roastLevel, parsedDate,
                        restDays, weight, price, notes
                    )
                },
                enabled = name.isNotBlank() && roaster.isNotBlank()
            ) {
                Text("Save Order")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
