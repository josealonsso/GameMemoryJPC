package net.azarquiel.gamememoryjpc.screens

// ================================================
// Pantalla principal del juego (UI con Jetpack Compose)
// ================================================

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import net.azarquiel.gamememoryjpc.R
import net.azarquiel.gamememoryjpc.viewmodel.MainViewModel



// Función principal de la pantalla
@Composable
fun MainScreen(viewModel: MainViewModel) {
    // Scaffold crea la estructura general: barra superior + contenido
    Scaffold(
        topBar = { CustomTopBar() },
        content = { padding ->
            CustomContent(padding, viewModel)
        }
    )
}

// Barra superior con el título del juego
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTopBar() {
    TopAppBar(
        title = { Text(text = "GameMemory Pokemon") },
        colors = topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary, // color de fondo
            titleContentColor = MaterialTheme.colorScheme.background // color del texto
        )
    )
}

// Contenido principal -> tablero del juego
@Composable
fun CustomContent(padding: PaddingValues, viewModel: MainViewModel) {
    // Obtenemos los IDs de las imágenes actuales del tablero (estado del juego)
    val idsImagenTablero = viewModel.idsImagenTablero.observeAsState()
    val context = LocalContext.current // Necesario para obtener el contexto de la aplicación
    val intentos by viewModel.intentos.observeAsState(0)



    // Usamos un Column para apilar las filas
    Column(
        modifier = Modifier
            .background(colorResource(R.color.azulc)) // fondo azul
            .fillMaxSize()
            .padding(padding),
    ) {
        Text(
            text = "Intentos: $intentos",
            style = MaterialTheme.typography.bodyLarge,
            color = androidx.compose.ui.graphics.Color.Black,
            modifier = Modifier.padding(8.dp)
        )
        // Recorremos las filas del tablero (5 filas)
        for (i in 0..< 5) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f), // cada fila ocupa el mismo espacio vertical
            ) {
                // Recorremos las columnas de cada fila (4 columnas)
                for (j in 0..< 4) {
                    Image(
                        modifier = Modifier
                            .padding(1.dp)
                            .weight(1f) // todas las cartas tienen el mismo ancho
                            .fillMaxSize()
                            .clickable(
                                // Cuando se pulsa una carta, se llama a la lógica del ViewModel
                                onClick = {
                                    viewModel.play(i, j, context)
                                }
                            ),
                        // Se pinta la imagen que corresponda (tapa o pokemon)
                        painter = painterResource(idsImagenTablero.value!![i][j]),
                        contentDescription = "",
                        contentScale = ContentScale.FillBounds,
                    )
                }
            }
        }
    }
}

// Vista previa de la pantalla (para Compose Preview)
@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    MainScreen(MainViewModel())
}
