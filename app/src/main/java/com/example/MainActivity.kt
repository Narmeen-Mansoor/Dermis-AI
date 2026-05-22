package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ui.theme.CharcoalSlate
import com.example.ui.theme.DarkBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OrangeWarning
import com.example.ui.theme.TextGrayDark
import com.example.ui.theme.TextGrayLight
import com.example.ui.theme.TextGrayMedium
import com.example.ui.theme.TextWhite
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: DermisViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DermisAppScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DermisAppScreen(viewModel: DermisViewModel) {
    val context = LocalContext.current
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val scanState by viewModel.scanState.collectAsStateWithLifecycle()
    val carouselIndex by viewModel.carouselIndex.collectAsStateWithLifecycle()
    val checkedItems by viewModel.checkedWellnessItems.collectAsStateWithLifecycle()
    val claimedPromo by viewModel.claimedPromoCode.collectAsStateWithLifecycle()

    var showHeaderDropdown by remember { mutableStateOf(false) }

    // Use direct Retrofit service client if a user has configured their credentials
    val apiService = RetrofitClient.service
    val apiKey = BuildConfig.GEMINI_API_KEY

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CharcoalSlate,
                    titleContentColor = TextWhite
                ),
                title = {
                    Column(modifier = Modifier.clickable { showHeaderDropdown = !showHeaderDropdown }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "AI Dermatologist & Beauty care",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EmeraldGreen
                            )
                            Icon(
                                imageVector = if (showHeaderDropdown) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                contentDescription = "Toggle Clinic Profiles",
                                tint = EmeraldGreen,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "DermisAI: Skin & Holistic Suite",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = TextGrayMedium
                        )
                    }
                },
                actions = {
                    Surface(
                        color = Color(0xFF10B981).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CLOUD SYNC",
                                color = EmeraldGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = CharcoalSlate,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    icon = { Icon(Icons.Outlined.Analytics, contentDescription = "Analytic Scanner") },
                    label = { Text("Scanner", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldGreen,
                        selectedTextColor = EmeraldGreen,
                        indicatorColor = EmeraldGreen.copy(alpha = 0.2f),
                        unselectedIconColor = TextGrayMedium,
                        unselectedTextColor = TextGrayMedium
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    icon = { Icon(Icons.Outlined.RestaurantMenu, contentDescription = "Nutritional Planner") },
                    label = { Text("Holistic Planner", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldGreen,
                        selectedTextColor = EmeraldGreen,
                        indicatorColor = EmeraldGreen.copy(alpha = 0.2f),
                        unselectedIconColor = TextGrayMedium,
                        unselectedTextColor = TextGrayMedium
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    icon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = "Product Curation") },
                    label = { Text("Product Deck", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = EmeraldGreen,
                        selectedTextColor = EmeraldGreen,
                        indicatorColor = EmeraldGreen.copy(alpha = 0.2f),
                        unselectedIconColor = TextGrayMedium,
                        unselectedTextColor = TextGrayMedium
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBg)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Persistent Dropdown override panel
                DropdownMenu(
                    expanded = showHeaderDropdown,
                    onDismissRequest = { showHeaderDropdown = false },
                    modifier = Modifier
                        .background(CharcoalSlate)
                        .width(280.dp)
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Acne & Micro-sebum Mode",
                                color = TextWhite,
                                fontWeight = if (viewModel.selectedConcern == SkinConcern.ACNE_BREAKOUTS) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            viewModel.selectedConcern = SkinConcern.ACNE_BREAKOUTS
                            showHeaderDropdown = false
                        },
                        leadingIcon = { Text("🌿") }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Dehydration Mode",
                                color = TextWhite,
                                fontWeight = if (viewModel.selectedConcern == SkinConcern.DEHYDRATION) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            viewModel.selectedConcern = SkinConcern.DEHYDRATION
                            showHeaderDropdown = false
                        },
                        leadingIcon = { Text("💧") }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Rosacea & Redness Mode",
                                color = TextWhite,
                                fontWeight = if (viewModel.selectedConcern == SkinConcern.REDNESS_SENSITIVITY) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            viewModel.selectedConcern = SkinConcern.REDNESS_SENSITIVITY
                            showHeaderDropdown = false
                        },
                        leadingIcon = { Text("🛡️") }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Dullness & Hyper-keratin Mode",
                                color = TextWhite,
                                fontWeight = if (viewModel.selectedConcern == SkinConcern.DULLNESS_TEXTURE) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            viewModel.selectedConcern = SkinConcern.DULLNESS_TEXTURE
                            showHeaderDropdown = false
                        },
                        leadingIcon = { Text("✨") }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Mature Collagen Loss Mode",
                                color = TextWhite,
                                fontWeight = if (viewModel.selectedConcern == SkinConcern.AGING_ELASTICITY) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            viewModel.selectedConcern = SkinConcern.AGING_ELASTICITY
                            showHeaderDropdown = false
                        },
                        leadingIcon = { Text("⏳") }
                    )
                }

                // Main body pane split based on active Navigation Bar
                Crossfade(targetState = currentTab, label = "Tab Transition") { tab ->
                    when (tab) {
                        0 -> ScannerPane(
                            viewModel = viewModel,
                            scanState = scanState,
                            onExecute = { viewModel.executeSkinAnalysis(apiService, apiKey) }
                        )

                        1 -> PlannerPane(
                            scanState = scanState,
                            checkedItems = checkedItems,
                            onToggle = { viewModel.toggleWellnessItem(it) }
                        )

                        2 -> ProductCurationPane(
                            scanState = scanState,
                            selectedIndex = carouselIndex,
                            onNext = {
                                val size = when (val s = scanState) {
                                    is ScanState.Success -> s.result.topicals.size
                                    else -> 5
                                }
                                viewModel.nextProduct(size)
                            },
                            onPrev = {
                                val size = when (val s = scanState) {
                                    is ScanState.Success -> s.result.topicals.size
                                    else -> 5
                                }
                                viewModel.prevProduct(size)
                            },
                            onDotTap = { viewModel.setCarouselIndex(it) },
                            onClaim = { link ->
                                viewModel.claimPromo("DERMIS_GLOW_20")
                                Toast.makeText(context, "Deep link claimed: $link", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }

            // High Fidelity claim code promo alert sheet overlay
            if (claimedPromo != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.65f))
                        .clickable { viewModel.dismissPromo() },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CharcoalSlate, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                            .border(1.dp, EmeraldGreen.copy(alpha = 0.3f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                            .padding(24.dp)
                            .clickable(enabled = false) {}
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.ConfirmationNumber,
                                contentDescription = "Coupon Icon",
                                tint = EmeraldGreen,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Deep Link Claim Authorized",
                                color = TextWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "You've unlocked an exclusive clinical partner prescription rate! Use the coupon code below at diagnostic checkouts for 20% off your dynamic topical curation formula.",
                            color = TextGrayLight,
                            fontSize = 14.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            color = DarkBg,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, EmeraldGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = claimedPromo ?: "",
                                    color = EmeraldGreen,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp
                                )
                                Button(
                                    onClick = {
                                        viewModel.dismissPromo()
                                        Toast.makeText(context, "Coupon code copied to clipboard!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text("Copy Code", color = DarkBg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(
                            onClick = { viewModel.dismissPromo() },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("Dismiss", color = TextGrayMedium, textDecoration = TextDecoration.Underline)
                        }
                    }
                }
            }
        }
    }
}

// ------------------- SCANNER WORKSPACE PANE -------------------
@Composable
fun ScannerPane(
    viewModel: DermisViewModel,
    scanState: ScanState,
    onExecute: () -> Unit
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CharcoalSlate),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Dermal Telemetry Integrator",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = EmeraldGreen,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Configure patient diagnostics before launching AI evaluation sweeps.",
                    fontSize = 12.sp,
                    color = TextGrayMedium
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Selector: Age Range
                Text(text = "Target Age Scale", color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("18 - 24", "25 - 34", "35 - 54").forEach { age ->
                        val selected = viewModel.selectedAgeGroup == age
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.selectedAgeGroup = age },
                            color = if (selected) EmeraldGreen.copy(alpha = 0.15f) else DarkBg,
                            border = BorderStroke(1.dp, if (selected) EmeraldGreen else Color.Transparent),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = age,
                                color = if (selected) EmeraldGreen else TextGrayLight,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Selector: Climate Zone
                Text(text = "Ambient Zone Climate", color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Arid / Desert", "Temperate / Urban", "Humid Tropical").forEach { climate ->
                        val selected = viewModel.selectedClimate == climate
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.selectedClimate = climate },
                            color = if (selected) ElectricBlue.copy(alpha = 0.15f) else DarkBg,
                            border = BorderStroke(1.dp, if (selected) ElectricBlue else Color.Transparent),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = climate,
                                color = if (selected) ElectricBlue else TextGrayLight,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(vertical = 10.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Image Scanner Drop-Zone Grid
        Text(
            text = "Dermal Camera Scanner Interface",
            color = TextWhite,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = CharcoalSlate),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Dashed Dropzone Border
                val stroke = Stroke(
                    width = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkBg)
                        .drawBehind {
                            drawRoundRect(
                                color = EmeraldGreen.copy(alpha = 0.6f),
                                style = stroke
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (scanState is ScanState.Scanning) {
                        ScannerLaserAnimation(progress = scanState.progress)
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DocumentScanner,
                                contentDescription = "Scanner Target",
                                tint = EmeraldGreen.copy(alpha = 0.8f),
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "DermisAI Sub-Dermal Target Locking Active",
                                color = TextWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Choose a sample scanning segment quadrant below to initiate analysis:",
                                color = TextGrayMedium,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Selectable Sample Profiles below mapping closeups
                Text(
                    text = "Select Scanning Target Quadrant",
                    color = TextGrayLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    viewModel.sampleFaceImages.forEach { item ->
                        val isSelected = viewModel.selectedSampleScanId == item.id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) EmeraldGreen.copy(alpha = 0.2f) else DarkBg)
                                .border(
                                    1.dp,
                                    if (isSelected) EmeraldGreen else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { viewModel.selectedSampleScanId = item.id }
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Surface(
                                    shape = CircleShape,
                                    color = CharcoalSlate,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = "F${item.id}", color = EmeraldGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.name,
                                    fontSize = 9.sp,
                                    color = if (isSelected) TextWhite else TextGrayMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Run Diagnostic Scan CTA button
                Button(
                    onClick = onExecute,
                    enabled = scanState !is ScanState.Scanning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("scan_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreen,
                        disabledContainerColor = TextGrayDark
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = "Sweep Scan",
                            tint = DarkBg,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (scanState is ScanState.Scanning) "RUNNING TELEMETRY SWEP..." else "RUN AI DIAGNOSTIC SYSTEM",
                            color = DarkBg,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Output Panel displays when scan runs successfully
        when (scanState) {
            is ScanState.Scanning -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalSlate),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = EmeraldGreen)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = scanState.statusMessage,
                            color = TextWhite,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = scanState.progress,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp),
                            color = EmeraldGreen,
                            trackColor = DarkBg,
                        )
                    }
                }
            }

            is ScanState.Success -> {
                val result = scanState.result
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Clinical Diagnostic Results",
                        color = TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CharcoalSlate),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // SubHeader summary with detected attributes
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "DETECTED SKIN CLASSIFICATION", color = TextGrayMedium, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    Text(text = result.skinType, color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                                Surface(
                                    color = EmeraldGreen.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(start = 12.dp)
                                ) {
                                    Text(
                                        text = "STABLE PROFILE",
                                        color = EmeraldGreen,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "FITZPATRICK SKU CLASSIFICATION", color = TextGrayMedium, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    Text(text = result.skinTone, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = TextGrayDark.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(12.dp))

                            // Score Rings Visual Row
                            Text(text = "CORE TELEMETRY HEALTH SCORES", color = TextGrayMedium, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                HealthScoreRing(score = result.hydrationScore, title = "Hydration", accentColor = ElectricBlue)
                                HealthScoreRing(score = result.textureScore, title = "Texture", accentColor = OrangeWarning)
                                HealthScoreRing(score = result.barrierScore, title = "Barrier", accentColor = EmeraldGreen)
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = TextGrayDark.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "EXPERT DERMATOLOGIST SUMMARY DESCRIPTION",
                                color = TextGrayMedium,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = result.explanation,
                                color = TextGrayLight,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = EmeraldGreen.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.MedicalServices, contentDescription = "Active Advice", tint = EmeraldGreen)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Tip: Detailed Nutrition Protocols have been dynamic generated in the 'Planner' tab.",
                                color = TextGrayLight,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            is ScanState.Error -> {
                Surface(
                    color = Color.Red.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, Color.Red),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = scanState.message,
                        color = Color.Red,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            else -> {
                // Idle state placeholder guides
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalSlate.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Pending Diagnostic Scan",
                            tint = TextGrayMedium,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Pending Medical Evaluation",
                            color = TextWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Launch the AI Diagnostic System scanner above to generate custom product formulations and split dietary plans.",
                            color = TextGrayMedium,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(60.dp))
    }
}

@Composable
fun ScannerLaserAnimation(progress: Float) {
    val infiniteTransition = rememberInfiniteTransition(label = "Laser Loop")
    val laserYOffset by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 170f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Laser Slide"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Overlay Glowing Radar Grid
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = EmeraldGreen.copy(alpha = 0.05f),
                radius = size.width / 3f,
                center = center
            )
            drawCircle(
                color = EmeraldGreen.copy(alpha = 0.05f),
                radius = size.width / 2f,
                center = center
            )
        }

        // Simulating scrolling background segments
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            EmeraldGreen.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Text display on bottom left
        Text(
            text = "SCANNING ACTIVE RECEPTORS...",
            color = EmeraldGreen,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        )

        // Laser scan line
        Surface(
            color = EmeraldGreen,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .height(2.dp)
                .offset(y = laserYOffset.dp)
        ) {}
    }
}

@Composable
fun HealthScoreRing(
    score: Int,
    title: String,
    accentColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(70.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Background Track
                drawArc(
                    color = Color.DarkGray.copy(alpha = 0.5f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 6.dp.toPx())
                )
                // Active Score Sweep Arc
                drawArc(
                    color = accentColor,
                    startAngle = -90f,
                    sweepAngle = (score * 360f) / 100f,
                    useCenter = false,
                    style = Stroke(width = 6.dp.toPx())
                )
            }
            Text(
                text = "$score%",
                color = TextWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            color = TextGrayLight,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}


// ------------------- HOLISTIC PLANNER WORKSPACE PANE -------------------
@Composable
fun PlannerPane(
    scanState: ScanState,
    checkedItems: Set<String>,
    onToggle: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    val activeResult = when (scanState) {
        is ScanState.Success -> scanState.result
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        if (activeResult != null) {
            Text(
                text = "Dynamic Dietary Optimization Matrix",
                color = TextWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Foods split grid column
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Column A: Green Items to Optimize
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = EmeraldGreen.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Optimize Intake",
                            color = EmeraldGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    activeResult.foodsToOptimize.forEach { food ->
                        FoodProfileCard(food = food, isBenefit = true)
                    }
                }

                // Column B: Warning Items to Avoid
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = OrangeWarning.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, OrangeWarning.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Avoid Triggers",
                            color = OrangeWarning,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    activeResult.foodsToAvoid.forEach { food ->
                        FoodProfileCard(food = food, isBenefit = false)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Supplements Mapping Section
            Text(
                text = "Clinical Supplement Mapping",
                color = TextWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))

            activeResult.supplements.forEach { supplement ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalSlate),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = DarkBg,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = supplement.icon, fontSize = 20.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = supplement.name,
                                    color = TextWhite,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = supplement.dosage,
                                    color = EmeraldGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Cell Action: ${supplement.targetCellMechanism}",
                                color = TextGrayLight,
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Daily Session Habit Actions Pane
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily Cellular Habits Tracker",
                    color = TextWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${checkedItems.size}/${activeResult.dailyWellnessChecklist.size} Finished",
                    color = EmeraldGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))

            activeResult.dailyWellnessChecklist.forEachIndexed { idx, checklist ->
                val isChecked = checkedItems.contains(checklist)
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isChecked) CharcoalSlate.copy(alpha = 0.5f) else CharcoalSlate
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onToggle(checklist) }
                        .testTag("wellness_check_$idx"),
                    border = if (isChecked) BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.3f)) else null
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { onToggle(checklist) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = EmeraldGreen,
                                checkmarkColor = DarkBg,
                                uncheckedColor = TextGrayMedium
                            )
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = checklist,
                            color = if (isChecked) TextGrayMedium else TextWhite,
                            fontSize = 12.sp,
                            textDecoration = if (isChecked) TextDecoration.LineThrough else null,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        } else {
            // No results active warning guides
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Kitchen,
                    contentDescription = "No data active",
                    tint = TextGrayMedium,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No Holistic Protocol Configured",
                    color = TextWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Launch and execute the AI Diagnostic scan system on the 'Scanner' tab to compile coordinates and compute your personalized nutritional protocol profile.",
                    color = TextGrayMedium,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(60.dp))
    }
}

@Composable
fun FoodProfileCard(food: FoodItem, isBenefit: Boolean) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CharcoalSlate),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.04f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = food.name,
                color = TextWhite,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Surface(
                color = (if (isBenefit) EmeraldGreen else OrangeWarning).copy(alpha = 0.1f),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = food.category.uppercase(),
                    color = if (isBenefit) EmeraldGreen else OrangeWarning,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = food.physiologicalImpact,
                color = TextGrayLight,
                fontSize = 10.sp,
                lineHeight = 13.sp
            )
        }
    }
}


// ------------------- PRODUCT SUITE CAROUSEL PANE -------------------
@Composable
fun ProductCurationPane(
    scanState: ScanState,
    selectedIndex: Int,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onDotTap: (Int) -> Unit,
    onClaim: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    val activeResult = when (scanState) {
        is ScanState.Success -> scanState.result
        else -> null
    }

    // High fidelity default products deck in case Scanner is empty
    val defaultProductList = listOf(
        ProductCuration(
            id = "P1",
            name = "Morus Alba Hydrating Serum",
            category = "Hydration Active",
            benefitTags = listOf("Barrier Support", "74% Hydration", "Morus Root Extract"),
            description = "Optimizes core subcutaneous water pathways. Rejuvenates dull epidermal cells using rare mountain mulberry botanical extracts.",
            rating = 4.8,
            priceString = "$46.00",
            deepLinkUrl = "dermisai://curation/product/morus_alba",
            imagePlaceholderText = "💧 MORUS ALBA"
        ),
        ProductCuration(
            id = "P2",
            name = "Rosemary-Green Tea Shield",
            category = "Sebum Control / Protection",
            benefitTags = listOf("Sebum Control", "Antioxidant Barrier", "SPF 50 Outlined"),
            description = "Combats lipid oxidation, refines enlarged pores, and delivers optimal broad-spectrum protection in humid climates.",
            rating = 4.9,
            priceString = "$38.00",
            deepLinkUrl = "dermisai://curation/product/rosemary_shield",
            imagePlaceholderText = "🌿 ECO PROTECT"
        ),
        ProductCuration(
            id = "P3",
            name = "Ceramide Restorative Balm",
            category = "Barrier Repairing Cream",
            benefitTags = listOf("Barrier Support", "Sensory Soothing", "3x Ceramides"),
            description = "Intensively nourishes damaged skin barrier layers, minimizing trans-epidermal moisture loss (TEWL) during stress cycles.",
            rating = 4.7,
            priceString = "$52.00",
            deepLinkUrl = "dermisai://curation/product/ceramide_balm",
            imagePlaceholderText = "🛡️ CERAMIDE 3X"
        ),
        ProductCuration(
            id = "P4",
            name = "Prickly Pear Cell Booster",
            category = "Rejuvenative Elixir",
            benefitTags = listOf("High-Plump", "Antioxidant", "Opuntia Ficus-Indica"),
            description = "Imparts natural skin-plumping benefits, addressing fine line visibility by infusing dense multi-peptides and cold-pressed cactus oils.",
            rating = 4.9,
            priceString = "$64.00",
            deepLinkUrl = "dermisai://curation/product/prickly_pear",
            imagePlaceholderText = "✨ OPUNTIA GLOW"
        ),
        ProductCuration(
            id = "P5",
            name = "Centella Sensitivity Cream",
            category = "Calming Recovery Complex",
            benefitTags = listOf("Sensitive Relief", "Anti-Redness", "Madecassoside"),
            description = "Soothes hot, inflamed capillary networks instantly. Formulated specifically for rosacea-prone or hyper-sensitive skin conditions.",
            rating = 4.6,
            priceString = "$42.00",
            deepLinkUrl = "dermisai://curation/product/centella_relief",
            imagePlaceholderText = "🟢 CENTELLA BOTANIC"
        )
    )

    val currentProducts = activeResult?.topicals ?: defaultProductList
    val activeProduct = currentProducts[selectedIndex % currentProducts.size]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AI Dermatologist Product Deck",
                    color = TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Curated prescription-grade topical treatments.",
                    color = TextGrayMedium,
                    fontSize = 11.sp
                )
            }
            if (activeResult != null) {
                Surface(
                    color = ElectricBlue.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "DYNAMIC MATCH",
                        color = ElectricBlue,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large display product card with carousel transition
        Card(
            colors = CardDefaults.cardColors(containerColor = CharcoalSlate),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Product Thumbnail Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkBg),
                    contentAlignment = Alignment.Center
                ) {
                    // Modern dynamic text icon art container mimicking deep-branding values
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = CharcoalSlate,
                            modifier = Modifier.size(72.dp),
                            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.4f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = activeProduct.imagePlaceholderText.split(" ").firstOrNull() ?: "🧪",
                                    fontSize = 32.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = activeProduct.category.uppercase(),
                            color = EmeraldGreen,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activeProduct.name,
                            color = TextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Detail categories star scores
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeProduct.category,
                        color = TextGrayMedium,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = OrangeWarning,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${activeProduct.rating} / 5.0",
                            color = TextWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Morus Root and specific dynamic tags
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    activeProduct.benefitTags.forEach { tag ->
                        Surface(
                            color = CharcoalSlate,
                            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = tag,
                                color = TextGrayLight,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = activeProduct.description,
                    color = TextGrayLight,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = TextGrayDark.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(16.dp))

                // Price deep link action labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "SUGGESTED RETAIL RATE", color = TextGrayMedium, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        Text(text = activeProduct.priceString, color = TextWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onClaim(activeProduct.deepLinkUrl) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("promo_claim")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AddShoppingCart, contentDescription = "Add Cart", tint = DarkBg)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "GET FORMULA", color = DarkBg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Replicating arrows & progressive indicator pattern exactly from "1000195629.jpg"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left navigation arrow button
            IconButton(
                onClick = onPrev,
                modifier = Modifier
                    .size(48.dp)
                    .background(CharcoalSlate, CircleShape)
                    .testTag("carousel_prev")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Previous slide",
                    tint = EmeraldGreen
                )
            }

            // Interactive progressive dots indicating indexes
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                currentProducts.forEachIndexed { idx, _ ->
                    val isActive = idx == selectedIndex % currentProducts.size
                    Box(
                        modifier = Modifier
                            .size(width = if (isActive) 20.dp else 8.dp, height = 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isActive) EmeraldGreen else TextGrayDark)
                            .clickable { onDotTap(idx) }
                    )
                }
            }

            // Right navigation arrow button
            IconButton(
                onClick = onNext,
                modifier = Modifier
                    .size(48.dp)
                    .background(CharcoalSlate, CircleShape)
                    .testTag("carousel_next")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Next slide",
                    tint = EmeraldGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
}
