package pantallaJuego

import androidx.compose.ui.graphics.Color

//Definimos los jugadores
enum class Jugador { JUGADOR1, JUGADOR2 }

//Representa a una ficha en el tablero
data class FichaModel(
    val equipo: Jugador,
    val colorInterior: Color,
    val fila: Int,
    val columna: Int
)