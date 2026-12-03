package com.bharatseva.hub.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.WindowCompat
import android.app.Activity
import android.content.ContextWrapper
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.bharatseva.hub.BuildConfig
import com.bharatseva.hub.data.CatalogEntity
import com.bharatseva.hub.data.AppLanguages
import com.bharatseva.hub.data.CatalogSearch
import com.bharatseva.hub.data.CatalogVisibility
import com.bharatseva.hub.data.ExamDirectory
import com.bharatseva.hub.data.InteractionEntity
import com.bharatseva.hub.data.Jurisdictions
import com.bharatseva.hub.data.JobsDirectory
import com.bharatseva.hub.data.ServiceIconMappings
import com.bharatseva.hub.data.UserSettings
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay

private const val DISCLAIMER = "Unofficial directory. Not affiliated with any government body. We only link to official apps and sites."
private const val DISCLAIMER_HI = "अनौपचारिक निर्देशिका। किसी सरकारी निकाय से संबद्ध नहीं। हम केवल आधिकारिक ऐप और वेबसाइटों के लिंक देते हैं।"
private val BrandForest = Color(0xFF063F2A)
private val BrandGreen = Color(0xFF087A45)
private val BrandOrange = Color(0xFFFF921E)
private val TextInk = Color(0xFF111D39)

private data class ServiceCategory(
    val key: String, val english: String, val hindi: String,
    val icon: ImageVector, val iconColor: Color, val pale: Color, val paleEnd: Color
)

private val categories = listOf(
    ServiceCategory("travel", "Travel", "यात्रा", Icons.Filled.Train, Color(0xFF00723E), Color(0xFFEFF9ED), Color(0xFFE0F4E5)),
    ServiceCategory("documents", "Documents", "दस्तावेज़", Icons.Filled.Article, Color(0xFF3074E4), Color(0xFFF0F7FF), Color(0xFFDEECFF)),
    ServiceCategory("jobs", "Jobs", "नौकरियाँ", Icons.Filled.BusinessCenter, Color(0xFFF07A00), Color(0xFFFFF8EA), Color(0xFFFFEDD3)),
    ServiceCategory("exams", "Exams", "परीक्षाएँ", Icons.Filled.School, Color(0xFF6732B9), Color(0xFFF7F0FF), Color(0xFFECE3FF)),
    ServiceCategory("health", "Health", "स्वास्थ्य", Icons.Filled.Favorite, Color(0xFFF15B61), Color(0xFFFFF2F1), Color(0xFFFFE5E5)),
    ServiceCategory("farming", "Farming", "कृषि", Icons.Filled.Agriculture, Color(0xFF30A23F), Color(0xFFF5FAED), Color(0xFFE8F5E2)),
    ServiceCategory("money", "Money", "पैसे", Icons.Filled.Paid, Color(0xFFEC9A00), Color(0xFFFFFAE9), Color(0xFFFFEECF)),
    ServiceCategory("state_services", "States", "राज्य", Icons.Filled.LocationOn, Color(0xFF1A69D7), Color(0xFFF0F7FF), Color(0xFFE1EDFF)),
    ServiceCategory("results", "Results", "परिणाम", Icons.Filled.Article, Color(0xFF8D51BF), Color(0xFFF5ECFF), Color(0xFFE8DAF9)),
    ServiceCategory("welfare", "Welfare", "योजनाएँ", Icons.Filled.Favorite, Color(0xFF008F83), Color(0xFFE9F9F4), Color(0xFFD9F3EC)),
    ServiceCategory("education", "Learning", "शिक्षा", Icons.Filled.School, Color(0xFF3C75DE), Color(0xFFEEF5FF), Color(0xFFDEEAFF))
)

private data class LanguageText(val language: String = "en", val phrases: Map<String, String> = emptyMap(),
    val identities: Map<String, String> = emptyMap())
private val LocalLanguageText = staticCompositionLocalOf { LanguageText() }
private data class IconFiles(val apps: Set<String> = emptySet(), val websites: Set<String> = emptySet(),
    val illustrations: Set<String> = emptySet(), val reviewedWebsites: Map<String, String> = emptyMap())
private val LocalIconFiles = staticCompositionLocalOf { IconFiles() }

@Composable
private fun tr(hi: Boolean, en: String, hindi: String): String {
    val local = LocalLanguageText.current
    return when (local.language) {
        "hi" -> hindi
        "en" -> en
        else -> local.phrases[en] ?: en
    }
}

@Composable
private fun localizedHelp(entry: CatalogEntity, hi: Boolean): String {
    val local = LocalLanguageText.current
    return if (local.language != "en" && local.language != "hi") local.phrases[entry.helpEnglish] ?: entry.helpEnglish else entry.help(hi)
}
@Composable
private fun identityPreview(original: String): String? = LocalLanguageText.current.identities[original]
    ?.takeIf { it.isNotBlank() && !it.equals(original, ignoreCase = true) }
private val hindiStates = mapOf(
    "Andaman and Nicobar Islands" to "अंडमान और निकोबार द्वीपसमूह", "Andhra Pradesh" to "आंध्र प्रदेश",
    "Arunachal Pradesh" to "अरुणाचल प्रदेश", "Assam" to "असम", "Bihar" to "बिहार",
    "Chandigarh" to "चंडीगढ़", "Chhattisgarh" to "छत्तीसगढ़", "Delhi" to "दिल्ली",
    "Dadra and Nagar Haveli and Daman and Diu" to "दादरा और नगर हवेली और दमन और दीव",
    "Goa" to "गोवा", "Gujarat" to "गुजरात", "Haryana" to "हरियाणा",
    "Himachal Pradesh" to "हिमाचल प्रदेश", "Jammu and Kashmir" to "जम्मू और कश्मीर",
    "Jharkhand" to "झारखंड", "Karnataka" to "कर्नाटक", "Kerala" to "केरल", "Ladakh" to "लद्दाख",
    "Lakshadweep" to "लक्षद्वीप", "Madhya Pradesh" to "मध्य प्रदेश", "Maharashtra" to "महाराष्ट्र",
    "Manipur" to "मणिपुर", "Meghalaya" to "मेघालय", "Mizoram" to "मिज़ोरम", "Nagaland" to "नागालैंड",
    "Odisha" to "ओडिशा", "Puducherry" to "पुदुचेरी", "Punjab" to "पंजाब", "Rajasthan" to "राजस्थान",
    "Sikkim" to "सिक्किम", "Tamil Nadu" to "तमिलनाडु", "Telangana" to "तेलंगाना", "Tripura" to "त्रिपुरा",
    "Uttar Pradesh" to "उत्तर प्रदेश", "Uttarakhand" to "उत्तराखंड", "West Bengal" to "पश्चिम बंगाल"
)
@Composable
private fun stateLabel(state: String, hi: Boolean): String {
    val local = LocalLanguageText.current
    return when (local.language) {
        "hi" -> hindiStates[state] ?: state
        "en" -> state
        else -> local.phrases[state] ?: state
    }
}
private val isSevaDark @Composable get() = MaterialTheme.colorScheme.background.luminance() < 0.35f
private val ink @Composable get() = if (isSevaDark) Color(0xFFECF4EE) else TextInk
private val subInk @Composable get() = if (isSevaDark) Color(0xFFB0C1B8) else Color(0xFF57645F)
private val cardSurface @Composable get() = if (isSevaDark) Color(0xFF192B24) else Color.White
private val softBorder @Composable get() = if (isSevaDark) Color(0xFF365044) else Color(0xFFE0E5E2)
private val actionGreen @Composable get() = if (isSevaDark) Color(0xFF6FE5B0) else Color(0xFF047645)

@Composable
fun BharatSevaRoot(viewModel: CatalogViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsState()
    val allItems by viewModel.items.collectAsState()
    val interactions by viewModel.interactions.collectAsState()
    val message by viewModel.remoteMessage.collectAsState()
    val refreshing by viewModel.refreshing.collectAsState()
    val query by viewModel.search.collectAsState()

    BharatSevaTheme(settings?.theme ?: "system") {
        val nav = rememberNavController()
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val snackbar = remember { SnackbarHostState() }
        val hi = settings?.language == "hi"
        val language = settings?.language ?: "en"
        var iconFiles by remember(context) { mutableStateOf(IconFiles()) }
        LaunchedEffect(context) {
            iconFiles = withContext(Dispatchers.IO) {
                fun names(directory: String) = runCatching { context.assets.list(directory)?.toSet().orEmpty() }
                    .getOrDefault(emptySet())
                val reviewed = runCatching {
                    val index = org.json.JSONObject(context.assets.open("website_icons.json").bufferedReader().use { it.readText() })
                    index.keys().asSequence().associateWith { index.getJSONObject(it).getString("website") }
                }.getOrDefault(emptyMap())
                IconFiles(names("official_icons"), names("website_icons"), names("icons"), reviewed)
            }
        }
        var loadedTranslations by remember { mutableStateOf<LanguageText?>(null) }
        LaunchedEffect(context, language) {
            val assets = withContext(Dispatchers.IO) {
                fun readPack(path: String): Map<String, String> = runCatching {
                    val json = org.json.JSONObject(context.assets.open(path).bufferedReader().use { it.readText() })
                    val values = json.getJSONObject("translations")
                    values.keys().asSequence().associateWith { values.getString(it) }
                }.getOrDefault(emptyMap())
                val phrases = if (language == "en" || language == "hi" || language !in AppLanguages.names) emptyMap()
                    else readPack("translations/$language.json")
                val identities = if (language == "en") emptyMap() else readPack("identity_translations/$language.json")
                LanguageText(language, phrases, identities)
            }
            loadedTranslations = assets
        }
        // Never show the previous language's phrases while the new file is loading.
        val translations = loadedTranslations?.takeIf { it.language == language }
        CompositionLocalProvider(LocalLanguageText provides (translations ?: LanguageText(language)),
            LocalIconFiles provides iconFiles,
            LocalLayoutDirection provides if (language in AppLanguages.rightToLeft) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        ConfigureSystemBars()
        if (settings == null || translations == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { BrandSymbol(72.dp) }
            return@CompositionLocalProvider
        }
        if (settings?.acceptedDisclaimer == false) {
            FirstLaunchScreen(settings!!.language, { viewModel.setLanguage(it) }) { viewModel.acceptDisclaimer() }
            return@CompositionLocalProvider
        }
        val localizedMessage = when (val current = message) {
            DirectoryMessage.BootstrapFailed -> tr(hi, "Offline directory could not load.", "ऑफ़लाइन सूची लोड नहीं हो सकी।")
            DirectoryMessage.RefreshNotConfigured -> tr(hi, "Updates are not configured. The offline directory is available.", "अपडेट सेट नहीं हैं। ऑफ़लाइन सूची उपलब्ध है।")
            DirectoryMessage.RefreshFailed -> tr(hi, "Unable to update. The offline directory is still available.", "अपडेट नहीं हो सका। ऑफ़लाइन सूची अभी भी उपलब्ध है।")
            is DirectoryMessage.RefreshSucceeded -> "${current.count} ${tr(hi, "listings updated", "सूचियाँ अपडेट हुईं")}"
            null -> null
        }
        val openError = tr(hi, "Unable to open this service.", "यह सेवा खोली नहीं जा सकी।")
        LaunchedEffect(message, localizedMessage) {
            if (localizedMessage != null) {
                snackbar.showSnackbar(localizedMessage)
                viewModel.clearRemoteMessage()
            }
        }
        fun navigate(route: String) = nav.navigate(route) { launchSingleTop = true }
        fun open(entry: CatalogEntity) {
            runCatching { LinkActions.open(context, entry) }
                .onSuccess { viewModel.markOpened(entry.id) }
                .onFailure { scope.launch { snackbar.showSnackbar(openError) } }
        }
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = { BrandedBottomBar(nav, hi) },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            NavHost(nav, startDestination = "home", modifier = Modifier.padding(innerPadding)) {
                composable("home") {
                    HomeScreen(allItems, query, { viewModel.search.value = it }, settings!!, refreshing,
                        { viewModel.refresh() }, { navigate("category/$it") }, { navigate("detail/$it") },
                        { navigate("jobs_results") }, { navigate("exams") }, { navigate("settings") },
                        { viewModel.setState(it) })
                }
                composable("categories") {
                    CategoriesScreen(allItems, settings!!, { navigate("category/$it") },
                        { navigate("exams") }, { navigate("jobs_results") })
                }
                composable("category/{key}", arguments = listOf(navArgument("key") { type = NavType.StringType })) { entry ->
                    CategoryListScreen(entry.arguments?.getString("key").orEmpty(), allItems, settings!!,
                        { nav.popBackStack() }, { navigate("detail/$it") })
                }
                composable("detail/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    val selected = allItems.firstOrNull { it.id == entry.arguments?.getString("id") &&
                        CatalogVisibility.canShowDetail(it, settings!!.state) }
                    if (selected == null && allItems.isEmpty()) LoadingDirectory(hi)
                    else if (selected == null) Column(Modifier.fillMaxSize().padding(16.dp)) {
                        PageHeader(tr(hi, "Service details", "सेवा विवरण"), "", { nav.popBackStack() })
                        EmptyState(tr(hi, "This service is not available for the selected government.", "यह सेवा चुनी गई सरकार के लिए उपलब्ध नहीं है।"))
                    }
                    else ItemDetailScreen(
                        selected, allItems, settings!!, interactions[selected.id]?.favorite == true,
                        { nav.popBackStack() }, { viewModel.toggleFavorite(selected.id) }, ::open,
                        { navigate("detail/$it") }, { error -> scope.launch { snackbar.showSnackbar(error) } }
                    )
                }
                composable("exams") { ExamLinksScreen(allItems, settings!!, { navigate("detail/$it") }) }
                composable("jobs_results") { JobsResultsScreen(allItems, settings!!, { navigate("detail/$it") }) }
                composable("favorites") { SavedScreen(allItems, interactions, settings!!, { navigate("detail/$it") }) }
                composable("settings") {
                    SettingsScreen(settings!!, allItems, refreshing, { viewModel.setLanguage(it) },
                        { viewModel.setTheme(it) }, { viewModel.setState(it) }, { viewModel.refresh() },
                        { navigate("privacy") })
                }
                composable("privacy") { PrivacyScreen(hi) { nav.popBackStack() } }
            }
        }
        }
    }
}

@Composable
private fun ConfigureSystemBars() {
    val view = LocalView.current
    val dark = isSevaDark
    SideEffect {
        var current = view.context
        while (current is ContextWrapper && current !is Activity) current = current.baseContext
        val window = (current as? Activity)?.window
        if (window != null) {
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
}

/** An original abstract orange-and-green brand shape; deliberately not a state or national emblem. */
@Composable
private fun BrandSymbol(size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val s = this.size.width
        // Keep the white ribbon between the two colours in both light and dark themes.
        val stripe = Path().apply {
            moveTo(s * .08f, s * .63f)
            cubicTo(s * .16f, s * .50f, s * .29f, s * .47f, s * .55f, s * .48f)
            cubicTo(s * .78f, s * .48f, s * .86f, s * .44f, s * .92f, s * .35f)
            cubicTo(s * .86f, s * .47f, s * .72f, s * .54f, s * .49f, s * .54f)
            cubicTo(s * .22f, s * .54f, s * .08f, s * .62f, s * .08f, s * .87f)
            close()
        }
        val upper = Path().apply {
            moveTo(s * .08f, s * .63f)
            lineTo(s * .08f, s * .46f)
            cubicTo(s * .08f, s * .15f, s * .30f, s * .08f, s * .51f, s * .08f)
            lineTo(s * .92f, s * .08f)
            cubicTo(s * .93f, s * .35f, s * .78f, s * .48f, s * .55f, s * .48f)
            cubicTo(s * .29f, s * .47f, s * .16f, s * .50f, s * .08f, s * .63f)
            close()
        }
        val lower = Path().apply {
            moveTo(s * .08f, s * .87f)
            cubicTo(s * .08f, s * .62f, s * .22f, s * .54f, s * .49f, s * .54f)
            cubicTo(s * .72f, s * .54f, s * .86f, s * .47f, s * .92f, s * .35f)
            lineTo(s * .92f, s * .57f)
            cubicTo(s * .92f, s * .84f, s * .77f, s * .94f, s * .51f, s * .94f)
            lineTo(s * .08f, s * .94f)
            close()
        }
        drawPath(stripe, Color.White)
        drawPath(upper, BrandOrange)
        drawPath(lower, BrandGreen)
    }
}

@Composable
private fun FirstLaunchScreen(language: String, onLanguage: (String) -> Unit, onAccept: () -> Unit) {
    val hi = language == "hi"
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CornerDecoration(Modifier.fillMaxWidth().height(210.dp))
        Column(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState()).padding(horizontal = 26.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            BrandSymbol(90.dp)
            Spacer(Modifier.height(18.dp))
            Text("BharatSeva Hub", fontSize = 30.sp, color = ink, fontWeight = FontWeight.ExtraBold)
            Text(tr(hi, "U N O F F I C I A L   D I R E C T O R Y", "अनौपचारिक निर्देशिका"), letterSpacing = 1.sp, fontSize = 12.sp,
                color = subInk, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Text(tr(hi, "Find the right official services, faster.", "सही आधिकारिक सेवाएँ जल्दी खोजें।"), fontSize = 16.sp, color = subInk,
                textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))
            Text(tr(hi, "Choose the app language", "ऐप की भाषा चुनें"), color = ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            LanguageSelector(language, onLanguage)
            Spacer(Modifier.height(20.dp))
            SoftCard {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Info, null, tint = actionGreen)
                        Spacer(Modifier.width(8.dp))
                        Text(tr(hi, "Before you begin", "शुरू करने से पहले"), color = ink, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    }
                    Text(tr(hi, DISCLAIMER, DISCLAIMER_HI), color = ink, fontSize = 15.sp, lineHeight = 23.sp)
                    Text(tr(hi, "Always check the official destination before submitting personal information.", "व्यक्तिगत जानकारी देने से पहले हमेशा आधिकारिक वेबसाइट या ऐप की जाँच करें।"),
                        color = subInk, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(22.dp))
            SolidAction(tr(hi, "I understand", "मैं समझ गया/गई"), onAccept)
            Spacer(Modifier.height(14.dp))
            Text(tr(hi, "No login · No ads · Works offline", "लॉगिन नहीं · विज्ञापन नहीं · ऑफलाइन उपलब्ध"), color = subInk, fontSize = 12.sp)
        }
    }
}

@Composable
private fun CornerDecoration(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width; val h = size.height
        val orange = Path().apply {
            moveTo(0f, 0f)
            lineTo(w * .36f, 0f)
            cubicTo(w * .26f, h * .10f, w * .13f, h * .03f, w * .07f, h * .10f)
            lineTo(0f, h * .18f); close()
        }
        val green = Path().apply {
            moveTo(w, h * .40f)
            cubicTo(w * .90f, h * .61f, w * .90f, h * .80f, w * .76f, h)
            lineTo(w, h); close()
        }
        drawPath(orange, Color(0xFFFFA735))
        drawPath(green, Color(0xFF75B755))
    }
}

@Composable
private fun BrandedBottomBar(nav: NavHostController, hi: Boolean) {
    val backstack by nav.currentBackStackEntryAsState()
    val route = backstack?.destination?.route.orEmpty()
    val tabs = listOf(
        Triple("home", tr(hi, "Home", "होम"), Icons.Outlined.Home),
        Triple("categories", tr(hi, "Categories", "श्रेणियाँ"), Icons.Outlined.GridView),
        Triple("favorites", tr(hi, "Favourites", "पसंदीदा"), Icons.Outlined.FavoriteBorder),
        Triple("settings", tr(hi, "Settings", "सेटिंग"), Icons.Outlined.Settings)
    )
    Surface(
        modifier = Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = cardSurface
    ) {
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 5.dp).selectableGroup(),
            horizontalArrangement = Arrangement.SpaceBetween) {
            tabs.forEach { (destination, label, icon) ->
                val chosen = route == destination || (destination == "categories" && route.startsWith("category/"))
                Column(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).selectable(selected = chosen, role = Role.Tab) {
                        if (destination == "home") {
                            nav.popBackStack("home", inclusive = false)
                        } else {
                            nav.navigate(destination) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                restoreState = true; launchSingleTop = true
                            }
                        }
                    }.padding(vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.width(58.dp).height(38.dp).clip(RoundedCornerShape(25.dp))
                            .background(if (chosen) (if (isSevaDark) Color(0xFF244D3B) else Color(0xFFDDF3DD)) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) { Icon(icon, contentDescription = null, modifier = Modifier.size(25.dp),
                        tint = if (chosen) actionGreen else subInk) }
                    Spacer(Modifier.height(3.dp))
                    Text(label, fontSize = 11.sp, maxLines = 2, textAlign = TextAlign.Center,
                        overflow = TextOverflow.Ellipsis, color = if (chosen) actionGreen else subInk,
                        fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(hi: Boolean, onJobs: () -> Unit, onSettings: () -> Unit) {
    val compactLayout = LocalConfiguration.current.let { it.screenWidthDp < 360 || it.fontScale >= 1.4f }
    Box(Modifier.fillMaxWidth().heightIn(min = 132.dp)) {
        CornerDecoration(Modifier.matchParentSize())
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandSymbol(52.dp)
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text("BharatSeva Hub", fontSize = 26.sp, color = if (isSevaDark) ink else BrandForest,
                        letterSpacing = (-.8).sp, lineHeight = 29.sp, fontWeight = FontWeight.ExtraBold,
                        maxLines = if (compactLayout) 2 else 1,
                        overflow = TextOverflow.Ellipsis)
                    Text(tr(hi, "U N O F F I C I A L   D I R E C T O R Y", "अनौपचारिक निर्देशिका"), fontSize = 8.5.sp,
                        color = subInk, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                IconButton(onClick = onJobs, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Outlined.NotificationsNone, contentDescription = tr(hi, "Jobs & results", "भर्ती और परिणाम"), tint = ink)
                }
                IconButton(onClick = onSettings, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.MoreVert, contentDescription = tr(hi, "Settings", "सेटिंग्स"), tint = ink)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(tr(hi, "Find official government apps and websites for travel, documents, jobs, exams, schemes and more.",
                "यात्रा, दस्तावेज़, नौकरियों, परीक्षाओं, योजनाओं और अन्य सेवाओं के आधिकारिक ऐप और वेबसाइट खोजें।"),
                fontSize = 15.sp, lineHeight = 21.sp, color = ink)
        }
    }
}

@Composable
private fun SearchField(value: String, onValue: (String) -> Unit, placeholder: String,
    modifier: Modifier = Modifier) {
    val hi = LocalLanguageText.current.language == "hi"
    val keyboard = LocalSoftwareKeyboardController.current
    Surface(modifier = modifier.heightIn(min = 56.dp), shape = RoundedCornerShape(17.dp),
        color = cardSurface, border = BorderStroke(1.25.dp, softBorder), shadowElevation = 2.dp) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Search, null, tint = ink, modifier = Modifier.size(23.dp))
            Spacer(Modifier.width(11.dp))
            androidx.compose.foundation.text.BasicTextField(
                value = value, onValueChange = onValue, singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                textStyle = TextStyle(color = ink, fontSize = 14.sp),
                modifier = Modifier.weight(1f).semantics { contentDescription = placeholder },
                decorationBox = { inner ->
                    Box {
                        if (value.isBlank()) Text(placeholder, modifier = Modifier.clearAndSetSemantics { }, color = subInk, fontSize = 13.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        inner()
                    }
                }
            )
            if (value.isNotBlank()) IconButton(onClick = { onValue("") }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Outlined.Close, contentDescription = tr(hi, "Clear search", "खोज साफ़ करें"), tint = subInk,
                    modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun StateSelector(settings: UserSettings, onState: (String) -> Unit,
    modifier: Modifier = Modifier, compact: Boolean = false) {
    var expanded by remember { mutableStateOf(false) }
    val states = Jurisdictions.states
    Box(modifier) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(56.dp).clickable(role = Role.Button) { expanded = true },
            shape = RoundedCornerShape(18.dp),
            color = if (isSevaDark) Color(0xFF244535) else Color(0xFFF2F9EE),
            border = BorderStroke(1.dp, if (isSevaDark) softBorder else Color(0xFFCAD8C7))
        ) {
            Row(Modifier.fillMaxSize().padding(horizontal = if (compact) 9.dp else 15.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Filled.LocationOn, null, tint = actionGreen, modifier = Modifier.size(18.dp))
                Text(if (settings.state == "central") tr(settings.language == "hi", "Central", "केंद्र") else stateLabel(settings.state, settings.language == "hi"),
                    color = ink, fontSize = if (compact) 12.sp else 14.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(Icons.Outlined.KeyboardArrowDown, null, tint = ink, modifier = Modifier.size(17.dp))
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 430.dp).widthIn(min = 210.dp)) {
            (listOf("central") + states).forEach { state ->
                DropdownMenuItem(
                    text = { Text(if (state == "central") tr(settings.language == "hi", "Central Government", "केंद्र सरकार") else stateLabel(state, settings.language == "hi")) },
                    onClick = { onState(state); expanded = false })
            }
        }
    }
}

/** Search can grow to thousands of entries; don't tokenize and rank them on the UI thread. */
@Composable
private fun rememberVisibleEntries(entries: List<CatalogEntity>, state: String, category: String? = null,
    search: String = "", translatedPhrases: Map<String, String> = emptyMap()): List<CatalogEntity>? {
    LaunchedEffect(entries, state, translatedPhrases, search.isBlank()) {
        if (search.isBlank()) {
            // Let the screen render first; stop preparation as soon as the user types.
            delay(350)
            withContext(Dispatchers.Default) {
                val context = currentCoroutineContext()
                CatalogSearch.prepare(entries, state, translatedPhrases) { context.ensureActive() }
            }
        }
    }
    val request = remember(entries, state, category, search, translatedPhrases) { Any() }
    var result by remember { mutableStateOf<Pair<Any, List<CatalogEntity>>?>(null) }
    LaunchedEffect(request) {
        val matches = withContext(Dispatchers.Default) {
            val context = currentCoroutineContext()
            CatalogSearch.find(entries, state, category, search, translatedPhrases) { context.ensureActive() }
        }
        result = request to matches
    }
    return result?.takeIf { it.first === request }?.second
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun HomeScreen(items: List<CatalogEntity>, query: String, onSearch: (String) -> Unit,
    settings: UserSettings, refreshing: Boolean, onRefresh: () -> Unit,
    onCategory: (String) -> Unit, onDetail: (String) -> Unit, onJobs: () -> Unit,
    onExams: () -> Unit, onSettings: () -> Unit, onState: (String) -> Unit) {
    val hi = settings.language == "hi"
    val localText = LocalLanguageText.current
    val phrases = remember(localText) { localText.phrases + localText.identities }
    val searchResult = rememberVisibleEntries(items, settings.state, search = query, translatedPhrases = phrases)
    val visible = searchResult.orEmpty()
    val centralResult = if (settings.state != "central" && query.isNotBlank() && searchResult?.isEmpty() == true)
        rememberVisibleEntries(items, "central", search = query, translatedPhrases = phrases) else null
    val configuration = LocalConfiguration.current
    val categoryColumns = if (configuration.screenWidthDp < 360 || configuration.fontScale >= 1.4f) 2 else 4
    val featured = listOf("railone", "digilocker", "nta")
        .mapNotNull { id -> visible.firstOrNull { it.id == id } }
    val curated = if (featured.isEmpty()) visible.take(3) else featured
    val pull = rememberPullRefreshState(refreshing, onRefresh)
    Box(Modifier.fillMaxSize().pullRefresh(pull)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item { HomeHeader(hi, onJobs, onSettings) }
            item {
                if (categoryColumns == 2) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SearchField(query, onSearch, tr(hi, "Find a service, exam or app", "सेवा, परीक्षा या ऐप खोजें"), Modifier.fillMaxWidth())
                        StateSelector(settings, onState, Modifier.fillMaxWidth())
                    }
                } else {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SearchField(query, onSearch, tr(hi, "Find a service, exam or app", "सेवा, परीक्षा या ऐप खोजें"), Modifier.weight(1f))
                        StateSelector(settings, onState, Modifier.width(116.dp), compact = true)
                    }
                }
            }
            if (query.isBlank()) {
                item { Spacer(Modifier.height(18.dp)) }
                categories.take(8).chunked(categoryColumns).forEach { group ->
                    item {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            group.forEach { category ->
                                CategoryTile(category, hi, Modifier.weight(1f)) { onCategory(category.key) }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(17.dp)) }
                item {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(tr(hi, "Useful now", "अभी उपयोगी"), fontSize = 23.sp, fontWeight = FontWeight.ExtraBold,
                            color = ink, modifier = Modifier.weight(1f))
                        TextButton(onClick = { onCategory("all") }) {
                            Text(tr(hi, "See all", "सभी देखें"), color = actionGreen, fontSize = 14.sp,
                                fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(5.dp))
                            Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = actionGreen, modifier = Modifier.size(19.dp))
                        }
                    }
                }
                item { Spacer(Modifier.height(7.dp)) }
                lazyItems(curated, key = { it.id }) { entry ->
                    Box(Modifier.padding(horizontal = 12.dp, vertical = 5.dp)) {
                        ServiceRow(entry, hi, true) { onDetail(entry.id) }
                    }
                }
            } else {
                item { Spacer(Modifier.height(23.dp)) }
                if (searchResult != null) item { Text("${visible.size} ${tr(hi, "official-source listings", "आधिकारिक स्रोत लिंक")}",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = ink,
                    fontWeight = FontWeight.Bold, fontSize = 17.sp) }
                lazyItems(visible, key = { it.id }) { e ->
                    Box(Modifier.padding(horizontal = 12.dp, vertical = 5.dp)) { ServiceRow(e, hi) { onDetail(e.id) } }
                }
                if (searchResult == null) item { LoadingDirectory(hi) }
                else if (visible.isEmpty()) item {
                    EmptyState(tr(hi, "No matching services in this selection.", "इस चयन में कोई मिलती सेवा नहीं मिली।"))
                    if (!centralResult.isNullOrEmpty()) {
                        TextButton(onClick = { onState("central") }, modifier = Modifier.fillMaxWidth()) {
                            Text(tr(hi, "Search Central Government", "केंद्र सरकार में खोजें"))
                        }
                    }
                }
            }
            item { Box(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) { DisclaimerNote(hi) } }
        }
        PullRefreshIndicator(refreshing, pull, modifier = Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun CategoryTile(category: ServiceCategory, hi: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = if (isSevaDark) listOf(category.iconColor.copy(alpha = .20f), category.iconColor.copy(alpha = .09f))
                 else listOf(category.pale, category.paleEnd)
    Column(
        modifier = modifier.fillMaxHeight().heightIn(min = 96.dp).clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(colors)).clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 3.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
    ) {
        val tint = if (isSevaDark) category.iconColor.copy(alpha = .95f) else category.iconColor
        when (category.key) {
            "health" -> Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                Icon(category.icon, null, tint = tint, modifier = Modifier.fillMaxSize())
                Canvas(Modifier.size(17.dp)) {
                    val width = size.width * .22f
                    drawLine(Color.White, Offset(size.width / 2, size.height * .18f), Offset(size.width / 2, size.height * .82f), width, StrokeCap.Round)
                    drawLine(Color.White, Offset(size.width * .18f, size.height / 2), Offset(size.width * .82f, size.height / 2), width, StrokeCap.Round)
                }
            }
            "farming" -> Canvas(Modifier.size(38.dp)) {
                val w = size.width; val h = size.height
                drawLine(tint, Offset(w * .5f, h * .88f), Offset(w * .5f, h * .43f), w * .09f, StrokeCap.Round)
                drawPath(Path().apply { moveTo(w * .5f, h * .52f); cubicTo(w * .16f, h * .5f, w * .1f, h * .31f, w * .1f, h * .19f); cubicTo(w * .36f, h * .17f, w * .5f, h * .26f, w * .5f, h * .52f); close() }, tint)
                drawPath(Path().apply { moveTo(w * .5f, h * .48f); cubicTo(w * .51f, h * .19f, w * .7f, h * .09f, w * .91f, h * .1f); cubicTo(w * .91f, h * .34f, w * .79f, h * .5f, w * .5f, h * .48f); close() }, tint)
            }
            "money" -> Canvas(Modifier.size(38.dp)) {
                val w = size.width; val h = size.height
                fun coinStack(x: Float, y: Float, count: Int) {
                    repeat(count) { i ->
                        val top = y - i * h * .14f
                        drawRoundRect(tint, Offset(x, top), Size(w * .42f, h * .23f), androidx.compose.ui.geometry.CornerRadius(w * .08f))
                        drawOval(tint, Offset(x, top - h * .05f), Size(w * .42f, h * .19f))
                        if (i > 0) drawLine(Color.White, Offset(x + w * .04f, top + h * .15f), Offset(x + w * .38f, top + h * .15f), w * .025f)
                    }
                }
                coinStack(w * .05f, h * .7f, 3); coinStack(w * .52f, h * .6f, 4)
            }
            else -> Icon(category.icon, null, tint = tint, modifier = Modifier.size(38.dp))
        }
        Text(tr(hi, category.english, category.hindi), fontSize = 11.sp, lineHeight = 13.sp, color = ink,
            maxLines = 2, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SmallShortcut(title: String, icon: ImageVector, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Row(modifier.height(59.dp).clip(RoundedCornerShape(17.dp))
        .background(if (isSevaDark) tint.copy(alpha = .16f) else tint.copy(alpha = .09f))
        .clickable(onClick = onClick).padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(25.dp)); Spacer(Modifier.width(7.dp))
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ink,
            modifier = Modifier.weight(1f), maxLines = 1)
        Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = subInk, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun ServiceIcon(entry: CatalogEntity, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val packageId = ServiceIconMappings.appPackage(entry)
    val iconFiles = LocalIconFiles.current
    var installedResult by remember(context) { mutableStateOf<Pair<String?, ImageBitmap?>?>(null) }
    LaunchedEffect(context, packageId) {
        val bitmap = withContext(Dispatchers.IO) {
            if (packageId.isNullOrBlank()) null else runCatching {
                context.packageManager.getApplicationIcon(packageId).toBitmap(110, 110).asImageBitmap()
            }.getOrNull()
        }
        installedResult = packageId to bitmap
    }
    val installed = installedResult?.takeIf { it.first == packageId }?.second
    val featured = when (entry.id) {
        "railone" -> Triple(Icons.Filled.Train, Color(0xFF047B46), Color.White)
        "digilocker" -> Triple(Icons.Filled.Cloud, Color(0xFF5A31D7), Color.White)
        "nta", "jee-main" -> Triple(Icons.Filled.School, Color(0xFF075ED7), Color.White)
        else -> null
    }
    val officialBundled = packageId != null && "$packageId.png" in iconFiles.apps
    val officialWebsiteIcon = "${entry.id}.png" in iconFiles.websites &&
        ServiceIconMappings.hasDirectWebsiteIcon(entry, iconFiles.reviewedWebsites)
    val relatedWebsiteIcon = ServiceIconMappings.relatedWebsiteIcon(entry)
        ?.takeIf { "$it.png" in iconFiles.websites }
    val relatedAppIcon = ServiceIconMappings.relatedAppIcon(entry)
        ?.takeIf { "$it.png" in iconFiles.apps }
    val bundled = packageId != null && "$packageId.png" in iconFiles.illustrations
    Box(
        modifier.size(54.dp).clip(RoundedCornerShape(15.dp))
            .background(if (featured == null) (if (isSevaDark) Color(0xFF274F3B) else Color(0xFFE6F5E9))
                        else featured.second),
        contentAlignment = Alignment.Center
    ) {
        when {
            installed != null -> Image(installed, contentDescription = null,
                modifier = Modifier.fillMaxSize().padding(5.dp))
            officialBundled && packageId != null -> AsyncImage("file:///android_asset/official_icons/$packageId.png",
                contentDescription = null, modifier = Modifier.fillMaxSize())
            officialWebsiteIcon -> AsyncImage("file:///android_asset/website_icons/${entry.id}.png",
                contentDescription = null, modifier = Modifier.fillMaxSize().background(Color.White).padding(5.dp))
            relatedWebsiteIcon != null -> AsyncImage("file:///android_asset/website_icons/$relatedWebsiteIcon.png",
                contentDescription = null, modifier = Modifier.fillMaxSize().background(Color.White).padding(5.dp))
            relatedAppIcon != null -> AsyncImage("file:///android_asset/official_icons/$relatedAppIcon.png",
                contentDescription = null, modifier = Modifier.fillMaxSize())
            featured != null -> Icon(featured.first, contentDescription = null, tint = featured.third,
                modifier = Modifier.size(35.dp))
            bundled && packageId != null -> AsyncImage("file:///android_asset/icons/$packageId.png",
                contentDescription = null,
                modifier = Modifier.fillMaxSize().padding(7.dp))
            else -> Text(entry.name.take(1).uppercase(), fontSize = 22.sp, color = actionGreen,
                fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SoftCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(modifier = modifier.fillMaxWidth(), color = cardSurface,
        shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, softBorder),
        shadowElevation = if (isSevaDark) 0.dp else 1.dp, content = content)
}

@Composable
private fun TypePill(type: String, hi: Boolean) {
    val app = type == "app"
    Box(Modifier.clip(RoundedCornerShape(24.dp)).background(
        if (isSevaDark) (if (app) Color(0xFF244A37) else Color(0xFF24395A))
        else (if (app) Color(0xFFE2F6E4) else Color(0xFFE0EDFF)))
        .padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(if (app) tr(hi, "App", "ऐप") else tr(hi, "Website", "वेबसाइट"), fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (app) (if (isSevaDark) Color(0xFF8EE1B4) else Color(0xFF086039))
                    else (if (isSevaDark) Color(0xFFAAD2FF) else Color(0xFF1654AC)))
    }
}

@Composable
private fun ServiceRow(entry: CatalogEntity, hi: Boolean, featured: Boolean = false, onClick: () -> Unit) {
    SoftCard(modifier = Modifier.clickable(role = Role.Button, onClick = onClick)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            ServiceIcon(entry); Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val translatedName = identityPreview(entry.name)
                Text(translatedName ?: entry.name, color = ink, fontWeight = FontWeight.ExtraBold,
                    fontSize = if (featured) 17.sp else 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (translatedName != null) Text(entry.name, color = subInk, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(localizedHelp(entry, hi), color = subInk, fontSize = 11.5.sp, lineHeight = 16.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (!featured) Text("${tr(hi, "Source checked", "स्रोत जाँच")}: ${entry.lastVerified}", color = subInk, fontSize = 10.sp)
            }
            Spacer(Modifier.width(7.dp))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Center) {
                TypePill(entry.type, hi)
                Spacer(Modifier.height(8.dp))
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null,
                    tint = ink, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun PageHeader(title: String, subtitle: String, onBack: (() -> Unit)? = null,
    icon: ImageVector? = null, tint: Color = BrandGreen) {
    val hi = LocalLanguageText.current.language == "hi"
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        if (onBack != null) IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, tr(hi, "Go back", "वापस जाएँ"), tint = ink)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 25.sp, lineHeight = 31.sp, color = ink,
                    fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, color = subInk, fontSize = 12.5.sp)
            }
            if (icon != null) Box(Modifier.size(52.dp).clip(RoundedCornerShape(18.dp))
                .background(tint.copy(alpha = if (isSevaDark) .22f else .11f)),
                contentAlignment = Alignment.Center) { Icon(icon, null, tint = tint, modifier = Modifier.size(30.dp)) }
        }
    }
}

@Composable
private fun ColoredBanner(title: String, body: String, color: Color, icon: ImageVector = Icons.Outlined.Info) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp))
        .background(color.copy(alpha = if (isSevaDark) .18f else .10f))
        .padding(16.dp), verticalAlignment = Alignment.Top) {
        Icon(icon, null, tint = color, modifier = Modifier.size(24.dp)); Spacer(Modifier.width(11.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ink)
            Text(body, fontSize = 12.sp, lineHeight = 18.sp, color = subInk)
        }
    }
}

@Composable
private fun PillFilter(selected: Boolean, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.clip(RoundedCornerShape(24.dp))
        .background(if (selected) (if (isSevaDark) Color(0xFF24553E) else Color(0xFFDDF3E4)) else cardSurface)
        .selectable(selected = selected, role = Role.RadioButton, onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center) {
        Text(label, fontSize = 12.sp, color = if (selected) actionGreen else subInk,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
private fun CategoriesScreen(items: List<CatalogEntity>, settings: UserSettings,
    onCategory: (String) -> Unit, onExams: () -> Unit, onJobs: () -> Unit) {
    val hi = settings.language == "hi"
    LazyColumn(contentPadding = PaddingValues(horizontal = 15.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)) {
        item { PageHeader(tr(hi, "Explore services", "सेवाएँ खोजें"),
            tr(hi, "Choose a category to find the right official source", "श्रेणी चुनें और आधिकारिक लिंक पाएँ"),
            icon = Icons.Outlined.GridView) }
        item { ColoredBanner(tr(hi, "One place. Trusted destinations.", "एक जगह, भरोसेमंद स्रोत।"),
            tr(hi, "We link to government-owned services; we are not a government app.", "हम सरकारी सेवाओं के लिंक देते हैं; यह सरकारी ऐप नहीं है।"), BrandGreen, Icons.Outlined.VerifiedUser) }
        categories.chunked(3).forEach { chunk ->
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    chunk.forEach { category ->
                        CategoryTile(category, hi, Modifier.weight(1f)) { onCategory(category.key) }
                    }
                    repeat(3 - chunk.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        item { Text(tr(hi, "Quick access", "त्वरित पहुँच"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ink,
            modifier = Modifier.padding(top = 8.dp)) }
        item { SmallShortcut(tr(hi, "Official exam links", "आधिकारिक परीक्षा लिंक"), Icons.Filled.School, Color(0xFF6732B9), Modifier.fillMaxWidth(), onExams) }
        item { SmallShortcut(tr(hi, "Jobs & results", "नौकरियाँ और परिणाम"), Icons.Filled.BusinessCenter, Color(0xFFE38F00), Modifier.fillMaxWidth(), onJobs) }
        item { DisclaimerNote(hi) }
    }
}

@Composable
private fun CategoryListScreen(key: String, items: List<CatalogEntity>, settings: UserSettings,
    onBack: () -> Unit, onDetail: (String) -> Unit) {
    val hi = settings.language == "hi"
    val category = categories.firstOrNull { it.key == key }
    val localText = LocalLanguageText.current
    val phrases = remember(localText) { localText.phrases + localText.identities }
    var query by remember(key) { mutableStateOf("") }
    var type by remember(key) { mutableStateOf("all") }
    val searchResult = rememberVisibleEntries(items, settings.state, if (key in setOf("all", "exams", "jobs")) null else key, query, phrases)
    val filtered = remember(searchResult, type, key) { searchResult.orEmpty().filter {
        (key != "exams" || ExamDirectory.matches(it, "All")) &&
            (key != "jobs" || JobsDirectory.matches(it)) && (type == "all" || it.type == type)
    } }
    LazyColumn(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PageHeader((category?.let { tr(hi, it.english, it.hindi) } ?: tr(hi, "All", "सभी")) + tr(hi, " services", " सेवाएँ"),
            if (searchResult == null) "" else "${filtered.size} ${tr(hi, "official-source listings", "आधिकारिक स्रोत लिंक")}", onBack,
            icon = category?.icon ?: Icons.Outlined.Apps,
            tint = category?.iconColor ?: BrandGreen) }
        item { SearchField(query, { query = it }, tr(hi, "Search services here", "इस श्रेणी में खोजें")) }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("all", "app", "site").forEach { choice ->
                    PillFilter(type == choice, when (choice) {
                        "app" -> tr(hi, "Apps", "ऐप")
                        "site" -> tr(hi, "Websites", "वेबसाइट")
                        else -> tr(hi, "All", "सभी")
                    }) { type = choice }
                }
            }
        }
        lazyItems(filtered, key = { it.id }) { entry -> ServiceRow(entry, hi) { onDetail(entry.id) } }
        if (searchResult == null) item { LoadingDirectory(hi) }
        else if (filtered.isEmpty()) item { EmptyState(tr(hi, "No listings found for this selection.", "इस चयन में कोई सेवा नहीं मिली।")) }
        item { DisclaimerNote(hi) }
    }
}

@Composable
private fun SolidAction(label: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    icon: ImageVector? = null) {
    Button(onClick = onClick, modifier = modifier.fillMaxWidth().heightIn(min = 54.dp),
        shape = RoundedCornerShape(15.dp),
        colors = ButtonDefaults.buttonColors(containerColor = actionGreen,
            contentColor = if (isSevaDark) Color(0xFF0B261A) else Color.White)) {
        if (icon != null) { Icon(icon, null, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(9.dp)) }
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun OutlineAction(label: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    icon: ImageVector? = null, enabled: Boolean = true) {
    OutlinedButton(onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 50.dp),
        shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, softBorder),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = ink)) {
        if (icon != null) { Icon(icon, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(7.dp)) }
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ItemDetailScreen(item: CatalogEntity, all: List<CatalogEntity>, settings: UserSettings,
    isFavorite: Boolean, onBack: () -> Unit, onToggleFavorite: () -> Unit,
    onOpen: (CatalogEntity) -> Unit, onDetail: (String) -> Unit, onActionError: (String) -> Unit) {
    val hi = settings.language == "hi"
    val context = LocalContext.current
    val replacement = all.firstOrNull { it.id == item.replacedBy && it.status == "live" &&
        CatalogVisibility.canShowDetail(it, settings.state) }
    val predecessors = all.filter { it.replacedBy == item.id && it.status == "merged" &&
        CatalogVisibility.canShowDetail(it, settings.state) }
    val shareHelp = localizedHelp(item, hi)
    val shareDisclaimer = tr(hi, DISCLAIMER, DISCLAIMER_HI)
    val shareTitle = tr(hi, "Share", "साझा करें")
    val shareError = tr(hi, "Unable to share this link.", "यह लिंक साझा नहीं किया जा सका।")
    val reportError = tr(hi, "Unable to create a report.", "रिपोर्ट नहीं बनाई जा सकी।")
    val goToService = tr(hi, "Go to service", "सेवा पर जाएँ")
    val reportLabels = ReportLabels(
        title = tr(hi, "Report broken link", "टूटा लिंक रिपोर्ट करें"),
        fallbackTitle = tr(hi, "Copy or share report", "रिपोर्ट कॉपी या साझा करें"),
        subject = tr(hi, "Broken directory link", "निर्देशिका का टूटा लिंक"),
        service = tr(hi, "Service", "सेवा"),
        publisher = tr(hi, "Publisher", "प्रकाशक"),
        sourceChecked = tr(hi, "Source checked", "स्रोत जाँच"),
        issueObserved = tr(hi, "Issue observed", "देखी गई समस्या")
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        .padding(horizontal = 15.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        PageHeader(tr(hi, "Service details", "सेवा विवरण"),
            tr(hi, "Check the publisher before continuing", "आगे बढ़ने से पहले स्रोत जाँचें"), onBack)
        SoftCard {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                ServiceIcon(item, Modifier.size(76.dp)); Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    val translatedName = identityPreview(item.name)
                    val translatedOwner = identityPreview(item.officialOwner)
                    Text(translatedName ?: item.name, fontSize = 22.sp, color = ink, fontWeight = FontWeight.ExtraBold,
                        lineHeight = 26.sp)
                    if (translatedName != null) Text(item.name, fontSize = 13.sp, color = subInk)
                    TypePill(item.type, hi)
                    Text(translatedOwner ?: item.officialOwner, fontSize = 11.sp, lineHeight = 15.sp,
                        color = subInk, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    if (translatedOwner != null) Text(item.officialOwner, fontSize = 11.sp, color = subInk)
                }
            }
        }
        ColoredBanner(tr(hi, "Why this is helpful", "यह क्यों उपयोगी है"),
            localizedHelp(item, hi), BrandGreen, Icons.Outlined.Lightbulb)
        SoftCard {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(hi, "Status", "स्थिति"), color = subInk, fontSize = 13.sp,
                        modifier = Modifier.weight(1f))
                    Box(Modifier.clip(RoundedCornerShape(25.dp))
                        .background(if (item.status == "live") Color(0xFFDFF5E6) else Color(0xFFFFE4D7))
                        .padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text(if (item.status == "live") tr(hi, "Listed as live", "सक्रिय सूची में") else tr(hi, "Replaced / retired", "बदली गई / बंद"),
                            color = if (item.status == "live") Color(0xFF12683A) else Color(0xFF9E431F),
                            fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
                HorizontalDivider(color = softBorder)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(hi, "Last source check", "स्रोत की अंतिम जाँच"), color = subInk, fontSize = 13.sp,
                        modifier = Modifier.weight(1f))
                    Text(item.lastVerified, fontSize = 12.sp, color = ink, fontWeight = FontWeight.Bold)
                }
                Text(tr(hi, "This date records source research, not a live availability check.",
                    "यह तारीख स्रोत की जाँच की है; इससे सेवा अभी उपलब्ध होने की पुष्टि नहीं होती।"),
                    color = subInk, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
        if (item.status == "live") SolidAction(
            if (item.type == "app") tr(hi, "Open app / Play Store", "ऐप / प्ले स्टोर खोलें")
            else tr(hi, "Open official website", "आधिकारिक वेबसाइट खोलें"),
            { onOpen(item) }, icon = Icons.Outlined.OpenInNew)
        else {
            ColoredBanner(tr(hi, "Historical listing", "पुरानी सूची"), tr(hi, "This service is not an active recommendation.", "यह सेवा अब सक्रिय अनुशंसा नहीं है।"),
                Color(0xFFE2762E), Icons.Outlined.WarningAmber)
            if (replacement != null) SolidAction("$goToService: ${identityPreview(replacement.name) ?: replacement.name}", { onDetail(replacement.id) },
                icon = Icons.AutoMirrored.Outlined.ArrowForward)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            OutlineAction(if (isFavorite) tr(hi, "Saved", "सहेजा गया") else tr(hi, "Save", "सहेजें"), onToggleFavorite, Modifier.weight(1f),
                if (isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder)
            OutlineAction(shareTitle, { runCatching { LinkActions.share(context, item, shareHelp, shareDisclaimer, shareTitle) }
                .onFailure { onActionError(shareError) } }, Modifier.weight(1f), Icons.Outlined.Share)
        }
        OutlineAction(reportLabels.title,
            { runCatching { LinkActions.reportBrokenLink(context, item, reportLabels) }
                .onFailure { onActionError(reportError) } }, Modifier.fillMaxWidth(), Icons.Outlined.ReportProblem)
        if (BuildConfig.REPORT_EMAIL.isBlank()) Text(
            tr(hi, "Reporting opens an email draft or share sheet; no support email is configured.", "रिपोर्ट से ईमेल ड्राफ्ट या साझा करने का विकल्प खुलेगा; सहायता ईमेल अभी सेट नहीं है।"),
            fontSize = 11.sp, color = subInk)
        Text("${tr(hi, "Evidence", "स्रोत")}: ${item.sourceUrl}", color = subInk, fontSize = 10.5.sp, lineHeight = 15.sp)
        if (predecessors.isNotEmpty()) {
            Text(tr(hi, "Older / replaced services", "पुरानी / बदली गई सेवाएँ"), fontSize = 19.sp, color = ink, fontWeight = FontWeight.Bold)
            predecessors.forEach { old -> ServiceRow(old, hi) { onDetail(old.id) } }
        }
        DisclaimerNote(hi)
    }
}

@Composable
private fun ExamLinksScreen(items: List<CatalogEntity>, settings: UserSettings,
    onDetail: (String) -> Unit) {
    val hi = settings.language == "hi"
    val localText = LocalLanguageText.current
    val phrases = remember(localText) { localText.phrases + localText.identities }
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    val searchResult = rememberVisibleEntries(items, settings.state, search = search, translatedPhrases = phrases)
    val list = remember(searchResult, filter) {
        searchResult.orEmpty().filter { ExamDirectory.matches(it, filter) }
    }
    LazyColumn(contentPadding = PaddingValues(horizontal = 15.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item { PageHeader(tr(hi, "Exam links", "परीक्षा लिंक"),
            tr(hi, "Official notifications, admissions and results", "आधिकारिक नोटिस और परिणाम"),
            icon = Icons.Filled.School, tint = Color(0xFF7038C2)) }
        item { ColoredBanner(tr(hi, "Check the official source", "आधिकारिक स्रोत जाँचें"), tr(hi, "No unofficial answer-key mirrors. Dates are not live alerts.", "अनौपचारिक उत्तर-कुंजी वेबसाइटें शामिल नहीं हैं। तारीखों की लाइव सूचना नहीं दी जाती।"),
            Color(0xFF7038C2), Icons.Outlined.VerifiedUser) }
        item { SearchField(search, { search = it }, tr(hi, "Search JEE, NEET, CUET, GATE…", "JEE, NEET, CUET, GATE खोजें…")) }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("All", "NTA", "UPSC", "SSC", "GATE", "NEET").forEach { option ->
                    PillFilter(filter == option, if (option == "All") tr(hi, "All", "सभी") else option) { filter = option }
                }
            }
        }
        if (searchResult != null) item { Text("${list.size} ${tr(hi, "official pages", "आधिकारिक पृष्ठ")}", color = subInk, fontSize = 12.sp) }
        lazyItems(list, key = { it.id }) { entry -> ServiceRow(entry, hi) { onDetail(entry.id) } }
        if (searchResult == null) item { LoadingDirectory(hi) }
        else if (list.isEmpty()) item { EmptyState(tr(hi, "No matching official exam pages found.", "मिलते हुए आधिकारिक परीक्षा पृष्ठ नहीं मिले।")) }
        item { DisclaimerNote(hi) }
    }
}

@Composable
private fun JobsResultsScreen(items: List<CatalogEntity>, settings: UserSettings,
    onDetail: (String) -> Unit) {
    val hi = settings.language == "hi"
    val localText = LocalLanguageText.current
    val phrases = remember(localText) { localText.phrases + localText.identities }
    var tab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    val category = if (tab == 0) null else "results"
    val searchResult = rememberVisibleEntries(items, settings.state, category, search, phrases)
    val list = remember(searchResult, tab) { searchResult.orEmpty().filter { tab != 0 || JobsDirectory.matches(it) } }
    LazyColumn(contentPadding = PaddingValues(horizontal = 15.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { PageHeader(tr(hi, "Jobs & results", "भर्ती और परिणाम"),
            tr(hi, "Official notices from their source", "सीधे आधिकारिक वेबसाइट से"),
            icon = Icons.Filled.BusinessCenter, tint = BrandOrange) }
        item {
            Row(Modifier.fillMaxWidth().selectableGroup().clip(RoundedCornerShape(18.dp))
                .background(if (isSevaDark) Color(0xFF23352C) else Color(0xFFF0F5F0))
                .padding(5.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(tr(hi, "Jobs", "भर्ती"), tr(hi, "Results", "परिणाम")).forEachIndexed { index, title ->
                    Box(Modifier.weight(1f).heightIn(min = 44.dp).clip(RoundedCornerShape(14.dp))
                        .background(if (tab == index) cardSurface else Color.Transparent)
                        .selectable(selected = tab == index, role = Role.Tab) { tab = index }.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                            color = if (tab == index) actionGreen else subInk)
                    }
                }
            }
        }
        item { ColoredBanner(tr(hi, "Important", "महत्वपूर्ण"), tr(hi, "These are official portals, not real-time vacancy or result alerts.", "ये आधिकारिक पोर्टल हैं; रिक्तियों या परिणामों की लाइव सूचना नहीं है।"),
            Color(0xFFE08B00), Icons.Outlined.NotificationsNone) }
        item { SearchField(search, { search = it }, tr(hi, "Search UPSC, SSC, state portals…", "UPSC, SSC, राज्य पोर्टल खोजें…")) }
        if (searchResult != null) item { Text("${list.size} ${tr(hi, "official sources", "आधिकारिक स्रोत")}", color = subInk, fontSize = 12.sp) }
        lazyItems(list, key = { it.id }) { entry -> ServiceRow(entry, hi) { onDetail(entry.id) } }
        if (searchResult == null) item { LoadingDirectory(hi) }
        else if (list.isEmpty()) item { EmptyState(tr(hi, "No matching portals. Try a different state or search.", "मिलता हुआ पोर्टल नहीं मिला। दूसरा राज्य या खोज आज़माएँ।")) }
        item { DisclaimerNote(hi) }
    }
}

@Composable
private fun SavedScreen(items: List<CatalogEntity>, interactions: Map<String, InteractionEntity>,
    settings: UserSettings, onDetail: (String) -> Unit) {
    val hi = settings.language == "hi"
    val scoped = rememberVisibleEntries(items, settings.state)
    val favorites = remember(scoped, interactions) { scoped.orEmpty().filter { interactions[it.id]?.favorite == true } }
    val recent = remember(scoped, interactions) {
        scoped.orEmpty().filter { (interactions[it.id]?.openedAt ?: 0L) > 0L }
            .sortedByDescending { interactions[it.id]?.openedAt }.take(10)
    }
    LazyColumn(contentPadding = PaddingValues(horizontal = 15.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PageHeader(tr(hi, "Favourites", "पसंदीदा"),
            tr(hi, "Your useful links, saved on this device", "इस डिवाइस पर सहेजे गए लिंक") + " · " +
                if (settings.state == "central") tr(hi, "Central Government", "केंद्र सरकार") else stateLabel(settings.state, hi),
            icon = Icons.Filled.Favorite, tint = Color(0xFFE86676)) }
        item { ColoredBanner(tr(hi, "Quick access", "त्वरित पहुँच"), tr(hi, "Saved links are visible offline. Opening online services requires a connection.", "सहेजे लिंक ऑफलाइन दिखते हैं। ऑनलाइन सेवाएँ खोलने के लिए इंटरनेट चाहिए।"),
            Color(0xFFE86676), Icons.Outlined.BookmarkBorder) }
        item { Text(tr(hi, "Saved services", "सहेजी गई सेवाएँ"), fontWeight = FontWeight.ExtraBold, color = ink, fontSize = 20.sp) }
        lazyItems(favorites, key = { "fav-${it.id}" }) { e -> ServiceRow(e, hi) { onDetail(e.id) } }
        if (scoped == null) item { LoadingDirectory(hi) }
        else if (favorites.isEmpty()) item { EmptyState(tr(hi, "Save a service from its details page to find it here.", "किसी सेवा के विवरण में उसे सहेजें, फिर वह यहाँ मिलेगी।")) }
        item { Spacer(Modifier.height(7.dp)); Text(tr(hi, "Recently opened", "हाल में खोली गई सेवाएँ"), fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold, color = ink) }
        lazyItems(recent, key = { "recent-${it.id}" }) { e -> ServiceRow(e, hi) { onDetail(e.id) } }
        if (scoped != null && recent.isEmpty()) item { EmptyState(tr(hi, "Links you open will appear here.", "आपके खोले गए लिंक यहाँ दिखेंगे।")) }
        item { DisclaimerNote(hi) }
    }
}

@Composable
private fun SettingPanel(title: String, icon: ImageVector, tint: Color,
    subtitle: String? = null, content: @Composable ColumnScope.() -> Unit) {
    SoftCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = if (isSevaDark) .22f else .10f)),
                    contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = tint, modifier = Modifier.size(21.dp))
                }
                Spacer(Modifier.width(11.dp))
                Column {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ink)
                    if (subtitle != null) Text(subtitle, fontSize = 11.sp, color = subInk)
                }
            }
            content()
        }
    }
}

@Composable
private fun LanguageSelector(language: String, onLanguage: (String) -> Unit) {
    val hi = language == "hi"
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val bundled = remember { context.assets.list("translations")?.toSet().orEmpty() }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(AppLanguages.names[language] ?: "English", modifier = Modifier.weight(1f))
                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.heightIn(max = 400.dp)) {
                AppLanguages.available(bundled)
                    .forEach { (code, label) -> DropdownMenuItem(text = { Text(label) }, onClick = { onLanguage(code); expanded = false }) }
            }
        }
        if (language != "en") Text(tr(hi, "Machine translation; awaiting review.", "मशीनी अनुवाद; समीक्षा बाकी है।"),
            fontSize = 11.sp, color = subInk)
    }
}

@Composable
private fun SettingsScreen(settings: UserSettings, items: List<CatalogEntity>, refreshing: Boolean,
    onLanguage: (String) -> Unit, onTheme: (String) -> Unit, onState: (String) -> Unit,
    onRefresh: () -> Unit, onPrivacy: () -> Unit) {
    val hi = settings.language == "hi"
    LazyColumn(contentPadding = PaddingValues(horizontal = 15.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { PageHeader(tr(hi, "Settings", "सेटिंग"),
            tr(hi, "Make the directory yours", "ऐप अपनी पसंद के अनुसार सेट करें"),
            icon = Icons.Outlined.Settings) }
        item { Text(tr(hi, "Preferences", "पसंद"), fontSize = 19.sp, color = ink, fontWeight = FontWeight.ExtraBold) }
        item { SettingPanel(tr(hi, "Language", "भाषा"), Icons.Outlined.Language, Color(0xFF2476D4),
            tr(hi, "Choose the app language", "ऐप की भाषा चुनें")) {
            LanguageSelector(settings.language, onLanguage)
        } }
        item { SettingPanel(tr(hi, "Appearance", "रूप"), Icons.Outlined.Palette, Color(0xFF8E54C9),
            tr(hi, "Choose your preferred theme", "अपनी पसंद का रूप चुनें")) {
            Row(Modifier.horizontalScroll(rememberScrollState()).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("system", "light", "dark").forEach { option ->
                    PillFilter(settings.theme == option, when (option) {
                        "system" -> tr(hi, "System", "सिस्टम")
                        "light" -> tr(hi, "Light", "हल्का")
                        else -> tr(hi, "Dark", "गहरा")
                    }) {
                        onTheme(option)
                    }
                }
            }
        } }
        item { SettingPanel(tr(hi, "Your state", "आपका राज्य"), Icons.Filled.LocationOn, Color(0xFF1A76D0),
            tr(hi, "Show services for one government at a time", "एक बार में एक सरकार की सेवाएँ देखें")) {
            StateSelector(settings, onState)
        } }
        item { SettingPanel(tr(hi, "Refresh directory", "लिंक अपडेट करें"), Icons.Outlined.Refresh, BrandGreen,
            if (BuildConfig.CATALOG_URL.isBlank()) tr(hi, "Remote hosting not configured. Offline copy available.", "ऑनलाइन होस्टिंग सेट नहीं है। ऑफलाइन सूची उपलब्ध है।")
            else tr(hi, "Download updated publisher catalogue", "प्रकाशक की अपडेट की गई सूची डाउनलोड करें")) {
            OutlineAction(if (refreshing) tr(hi, "Updating…", "अपडेट हो रहा है…") else tr(hi, "Check for updates", "अपडेट जाँचें"),
                { if (!refreshing && BuildConfig.CATALOG_URL.isNotBlank()) onRefresh() },
                Modifier.fillMaxWidth(), Icons.Outlined.Refresh,
                enabled = !refreshing && BuildConfig.CATALOG_URL.isNotBlank())
        } }
        item {
            SoftCard(modifier = Modifier.clickable(onClick = onPrivacy)) {
                Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.PrivacyTip, null, tint = actionGreen)
                    Spacer(Modifier.width(12.dp))
                    Text(tr(hi, "Privacy policy", "गोपनीयता नीति"), fontWeight = FontWeight.Bold, color = ink,
                        fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = subInk)
                }
            }
        }
        item { ColoredBanner(tr(hi, "About BharatSeva Hub", "भारतसेवा हब के बारे में"), tr(hi, DISCLAIMER, DISCLAIMER_HI) + "\n\n" +
            "v${BuildConfig.VERSION_NAME}  ·  " + tr(hi, "No login · No ads", "लॉगिन नहीं · विज्ञापन नहीं"), BrandGreen) }
    }
}

@Composable
private fun PrivacyScreen(hi: Boolean, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        .padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PageHeader(tr(hi, "Privacy policy", "गोपनीयता नीति"), tr(hi, "Effective 13 November 2026", "13 नवंबर 2026 से प्रभावी"), onBack, Icons.Outlined.PrivacyTip)
        ColoredBanner(tr(hi, "Independent directory", "स्वतंत्र निर्देशिका"), tr(hi, DISCLAIMER, DISCLAIMER_HI), BrandGreen)
        Text(tr(hi, "No account, analytics SDKs or advertising are used in this release.", "इस संस्करण में खाता, विश्लेषण SDK या विज्ञापन इस्तेमाल नहीं होते।"), color = ink)
        Text(tr(hi, "Your favourites, recently opened services, language, theme and state preferences are stored on your device using Room and DataStore.", "आपकी पसंदीदा और हाल में खोली गई सेवाएँ, भाषा, थीम और राज्य की पसंद आपके डिवाइस पर Room और DataStore में रखी जाती हैं।"), color = ink)
        Text(tr(hi, "If a publisher-hosted catalogue URL is configured, requesting it may expose standard network information such as an IP address to its hosting provider. Searches and favourites are not sent in the request.", "यदि प्रकाशक की ऑनलाइन सूची सेट है, तो उसे खोलने पर होस्टिंग प्रदाता को IP पते जैसी नेटवर्क जानकारी मिल सकती है। खोज और पसंदीदा सेवाएँ अनुरोध में नहीं भेजी जातीं।"), color = ink)
        Text(tr(hi, "When you open an official website or app, its publisher has its own privacy policies. A broken-link report creates an email or share draft and sends nothing automatically.", "आधिकारिक वेबसाइट या ऐप खोलने पर उसके प्रकाशक की अपनी गोपनीयता नीति लागू होती है। टूटे लिंक की रिपोर्ट ईमेल या साझा करने का ड्राफ्ट बनाती है; कुछ भी अपने आप नहीं भेजा जाता।"), color = ink)
        DisclaimerNote(hi)
    }
}

@Composable
private fun DisclaimerNote(hi: Boolean) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
        .background(if (isSevaDark) Color(0xFF244335) else Color(0xFFE7F3E6))
        .padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Info, null, tint = actionGreen, modifier = Modifier.size(25.dp))
        Spacer(Modifier.width(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(tr(hi, "Unofficial directory. Not affiliated with any government body.", "अनौपचारिक निर्देशिका। किसी सरकारी निकाय से संबद्ध नहीं।"),
                fontSize = 12.sp, color = ink, fontWeight = FontWeight.Bold, lineHeight = 17.sp)
            Text(tr(hi, "We only link to official apps and sites.", "हम केवल आधिकारिक ऐप और वेबसाइटों के लिंक देते हैं।"), fontSize = 12.sp, color = subInk, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 25.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Outlined.SearchOff, null, tint = subInk, modifier = Modifier.size(38.dp))
        Text(message, color = subInk, textAlign = TextAlign.Center, fontSize = 13.sp)
    }
}

@Composable
private fun LoadingDirectory(hi: Boolean) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(tr(hi, "Loading offline directory…", "ऑफलाइन सूची लोड हो रही है…"), color = subInk)
    }
}
