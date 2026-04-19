package pantallaInicio.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pantallaJuego.JuegoActivity

@Composable
fun InicioScreen(
    viewModel: InicioViewModel = viewModel(),
    onComenzar: (p1Name: String, p2Name: String, gameMode: GameMode) -> Unit
) {
    //Valores que representan el modo de juego y los nombres.
    val gameMode by viewModel.gameMode.collectAsState()
    val p1Name by viewModel.player1Name.collectAsState()
    val p2Name by viewModel.player2Name.collectAsState()

    //Box principal que contiene todos los componentes de la vista de la pantalla de inicio
    Box(
        Modifier.fillMaxSize().padding(24.dp)
    ) {
        //Se muestra como columna principalmente todo
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            //Primero invoca el composable header
            Header()

            //Luego el selección modo
            SeleccionModo(
                selectedMode = gameMode,
                onModeSelected = { viewModel.onModeSelected(it) }
            )

            //Los textfields se muestran solo cuanod se ha seleccionado un modo de juego
            EscribirNombres(
                gameMode = gameMode,
                p1Name = p1Name,
                p2Name = p2Name,
                //Actualiza los nombres si se interactúa con el textField
                onP1Change = { viewModel.onP1NameChange(it) },
                onP2Change = { viewModel.onP2NameChange(it) }
            )

            //Botón para dar inicio al juego. Se toma en cuenta el modo de juego
            BotonInicio(
                enabled = viewModel.isStartEnabled(),
                //Si se le da clic y es player vs pc se le asigna PC de nombre a player2
                onClick = {
                    val nombreP2 = if (gameMode == GameMode.PVPC) "PC" else p2Name
                    //Con los parámetros de los nombres y el modo de juego corre onComenzar
                    //que desde el MainActivity ejecuta el intent para correr la actividad del juego.
                    onComenzar(p1Name, nombreP2, gameMode)
                }
            )
        }
    }
}

@Composable
fun Header() {
    //Texto que representa el encabezado
    Text(
        text = "KAMISADO",
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun SeleccionModo(selectedMode: GameMode, onModeSelected: (GameMode) -> Unit) {
    //Fila para mostrar los botones de selección de modo de juego
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = { onModeSelected(GameMode.PVP) },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedMode == GameMode.PVP)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.secondary
            )
        ) { Text("Player vs Player") }
        Button(
            onClick = { onModeSelected(GameMode.PVPC) },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedMode == GameMode.PVPC)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.secondary
            )
        ) { Text("Player vs PC") }
    }
}

@Composable
fun EscribirNombres(
    gameMode: GameMode,
    p1Name: String,
    p2Name: String,
    onP1Change: (String) -> Unit,
    onP2Change: (String) -> Unit
) {
    //Si el estado de gameMode se ha seleccionado se muestran textFields dependiendo del valor
    //Que tenga gameMode.
    if (gameMode != GameMode.NONE) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TextField(
                value = p1Name,
                onValueChange = onP1Change,
                label = { Text("Nombre Jugador 1") },
                singleLine = true
            )
            if (gameMode == GameMode.PVP) {
                TextField(
                    value = p2Name,
                    onValueChange = onP2Change,
                    label = { Text("Nombre Jugador 2") },
                    singleLine = true
                )
            }
        }
    }
}

@Composable
fun BotonInicio(enabled: Boolean, onClick: () -> Unit) {
    //Botón de comenzar. Cuando se le da click se ejecuta el onClick que se encuentra en InicioScreen
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(0.8f)
    ) {
        Text("COMENZAR")
    }
}