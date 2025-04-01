import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.TopAppBar
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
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


@Composable
@Preview
fun App() {
    MaterialTheme {
        MainScreen()
    }
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Bookkeeping"
    ) {
        App()
    }
}

enum class Screen {
    Invoices,
    About
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var currentScreen by remember { mutableStateOf(Screen.Invoices) }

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
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun TopBarContent(
    currentScreen: Screen,
    onScreenChange: (Screen) -> Unit
) {
    // Top bar z dvema kvadratoma/gumboma
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        // Levi "kvadrat" za INVOICES
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color(0xFF009688))
                .clickable { onScreenChange(Screen.Invoices) },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = "Invoices",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Invoices",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Desni "kvadrat" za ABOUT
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color(0xFF009688))
                .clickable { onScreenChange(Screen.About) },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "About",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "About app",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun MainContentArea(
    currentScreen: Screen,
    modifier: Modifier = Modifier
) {
    when (currentScreen) {
        Screen.Invoices -> {
            // Invoices zaslon
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "INVOICES CONTENT",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Gray
                )
            }
        }
        Screen.About -> {
            // About zaslon – besedilo na vrhu in sredini
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.White),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 32.dp)
                ) {
                    Text(
                        text = "About application",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Subject: Principles of programming languages",
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Author: Matej Moravec",
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomBarContent(currentScreen: Screen) {
    BottomAppBar(
        containerColor = Color(0xFF009688),
        contentColor = Color.White,
        modifier = Modifier.height(40.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when (currentScreen) {
                    Screen.Invoices -> "You're viewing the \"Invoices\" tab."
                    Screen.About -> "You're viewing the \"About app\" tab."
                },
                fontSize = 14.sp
            )
        }
    }
}