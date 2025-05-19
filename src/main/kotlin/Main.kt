import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Receipt // Icon for invoice
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

import dao.mysql.MySqlCompany
import dao.mysql.MySqlInternalItem
import dao.mysql.MySqlInvoice
import dao.mysql.MySqlItem

import java.time.format.DateTimeFormatter
import java.util.UUID

// --- MAIN APPLICATION ---
@Composable
@Preview
fun App() {
    // Define a custom color scheme with a teal/cyan primary color
    val customColors = lightColorScheme(
        primary = Color(0xFF00BCD4),
        onPrimary = Color.White
    )
    MaterialTheme(colorScheme = customColors) {
        MainScreen()
    }
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Vodenje računov"
    ) {
        App()
    }
}

// --- NAVIGATION BETWEEN SCREENS ---
enum class Screen {
    Invoices,
    About
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var currentScreen by remember { mutableStateOf(Screen.Invoices) }

    // Initialize DAO objects
    val companyDao = remember { MySqlCompany() }
    val itemDao = remember { MySqlItem() }
    val internalItemDao = remember { MySqlInternalItem() }
    val invoiceDao = remember { MySqlInvoice(companyDao, itemDao, internalItemDao) }

    var invoicesList by remember { mutableStateOf<List<Invoice>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Loading data when the screen is first shown or when invoiceDao changes
    LaunchedEffect(key1 = currentScreen, key2 = invoiceDao) {
        if (currentScreen == Screen.Invoices) {
            isLoading = true
            errorMessage = null
            try {
                invoicesList = invoiceDao.getAll()
                println("Naloženih računov: ${invoicesList.size}")
                invoicesList.forEachIndexed { index, invoice ->
                    println("Račun ${index + 1}: ID=${invoice.id}, Izdajatelj=${invoice.issuer.name}, Št. postavk=${invoice.items.getItems().size}")
                    invoice.items.getItems().forEach { item ->
                        println("  - Postavka: ${item.name}, Tip: ${item::class.simpleName}")
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage = "Napaka pri nalaganju računov: ${e.message}"
            }
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopBarContent(
                currentScreen = currentScreen,
                onScreenChange = { screen -> currentScreen = screen }
            )
        },
        bottomBar = {
            BottomBarContent(currentScreen)
        }
    ) { paddingValues ->
        MainContentArea(
            currentScreen = currentScreen,
            invoices = invoicesList,
            isLoading = isLoading,
            errorMessage = errorMessage,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

// --- TOP BAR ---
@Composable
fun TopBarContent(
    currentScreen: Screen,
    onScreenChange: (Screen) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(MaterialTheme.colorScheme.primary)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color(0xFF009688))
                .clickable { onScreenChange(Screen.Invoices) }
                .padding(horizontal = 16.dp),

            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Menu, contentDescription = "Računi", tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Računi", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleMedium)
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color(0xFF009688))
                .clickable { onScreenChange(Screen.About) }
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Info, contentDescription = "O aplikaciji", tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.width(8.dp))
                Text("O aplikaciji", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

// --- MAIN CONTENT AREA ---
@Composable
fun MainContentArea(
    currentScreen: Screen,
    invoices: List<Invoice>,
    isLoading: Boolean,
    errorMessage: String?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF0F0F0)), // Light gray background
        contentAlignment = Alignment.TopCenter
    ) {
        when (currentScreen) {
            Screen.Invoices -> {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = Color.Red,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                    )
                } else if (invoices.isEmpty()) {
                    Text("Ni računov za prikaz.", modifier = Modifier.align(Alignment.Center))
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(invoices, key = { it.id }) { invoice ->
                            InvoiceRowComposable(invoice = invoice)
                        }
                    }
                }
            }
            Screen.About -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 32.dp, start = 16.dp, end = 16.dp)
                ) {
                    Text("O aplikaciji", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    Text("Predmet: Principi programskih jezikov", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(8.dp))
                    Text("Avtor: Tomi Cigula", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

// --- COMPOSABLE FOR DISPLAYING A SINGLE INVOICE ROW ---
@Composable
fun InvoiceRowComposable(invoice: Invoice, modifier: Modifier = Modifier) {
    // Date formatter, used only once at initialization
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm") }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Filled.Receipt,
                        contentDescription = "Račun",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Izdajatelj: ${invoice.issuer.name}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        invoice.customer?.let {
                            Text(
                                text = "Kupec: ${it.name}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Text(
                            text = "Blagajnik: ${invoice.cashier}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Text(
                    // Use calculateTotal() method from your Invoice class
                    text = "%.2f €".format(invoice.calculateTotal()),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF009688)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Datum izdaje: ${invoice.issuedDate.format(dateFormatter)}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            Text(
                text = "ID: ${invoice.id}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                fontSize = 10.sp // Smaller font for ID
            )
            Spacer(Modifier.height(8.dp))
            // Printing items
            if (invoice.items.getItems().isNotEmpty()) {
                Text("Postavke:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                invoice.items.getItems().forEach { item ->
                    // Determine whether it's an InternalItem or a regular Item for different display
                    val itemDetails = when (item) {
                        is InternalItem -> "${item.name} (Interni - ${item.internalId}) - Količina: ${item.amount ?: "N/A"}, Cena/kos: ${item.price} €"
                        is Item -> "${item.name} - Količina: ${item.amount ?: "N/A"}, Cena/kos: ${item.price} €"
                        else -> item.name
                    }
                    Text(
                        text = "  - $itemDetails",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            } else {
                // No items.
                Text(
                    "Brez postavk.",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }
    }
}

// --- BOTTOM BAR ---
@Composable
fun BottomBarContent(currentScreen: Screen) {
    BottomAppBar(
        containerColor = Color(0xFF009688),
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.height(40.dp)

    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF009688))
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when (currentScreen) {
                    Screen.Invoices -> "Ste na zavihku \"Računi\"."
                    Screen.About -> "Ste na zavihku \"O aplikaciji\"."
                },
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
