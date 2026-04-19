package pantallaJuego

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel

//Definimos variables que representan los colores de las casillas y las fichas
val Naranja = Color(0xFFFF9800)
val Azul = Color(0xFF2196F3)
val Morado = Color(0xFF9C27B0)
val Rosa = Color(0xFFF27EE6)
val Amarillo = Color(0xFFFFEB3B)
val Rojo = Color(0xFFF44336)
val Verde = Color(0xFF4CAF50)
val Cafe = Color(0xFF795548)

//Se define una lista que contiene los colores, esto para facilitar el uso de los colores
val coloresKamisado = listOf(Naranja, Azul, Morado, Rosa, Amarillo, Rojo, Verde, Cafe)

//Se llena manualmente una matriz con los colores en el orden en que se usan predeterminadamente
//La fila 0 y 7 de la matriz se usa para darle color a las fichas blancas y negras.
val tablero = listOf(
    listOf(0, 1, 2, 3, 4, 5, 6, 7),
    listOf(5, 0, 3, 6, 1, 4, 7, 2),
    listOf(6, 3, 0, 5, 2, 7, 4, 1),
    listOf(3, 2, 1, 0, 7, 6, 5, 4),
    listOf(4, 5, 6, 7, 0, 1, 2, 3),
    listOf(1, 4, 7, 2, 5, 0, 3, 6),
    listOf(2, 7, 4, 1, 6, 3, 0, 5),
    listOf(7, 6, 5, 4, 3, 2, 1, 0)
)

//Se define una variable de azul clarito para representar cuando una ficha debe moverse
val ColorSeleccion = Color(0xFF00CEFF)

//Esta clase hace la gestión de todo el juego en si.
class JuegoActivity : ComponentActivity() {

    //La función onCreate se ejecuta cuando se crea la actividad, con el savedInstanceState
    //se previene el borrado de información cuando se rota la pantalla del celular.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //Obtenemos los valores envíados desde el main utilizando intent. En caso de que no
        //se envíe un valor válido se le asigna el nombre de Jugador1 o Jugador2. Depende el caso.
        val p1Name = intent.getStringExtra("PLAYER1_NAME") ?: "Jugador 1"
        val p2Name = intent.getStringExtra("PLAYER2_NAME") ?: "Jugador 2"
        val isVsPc = intent.getBooleanExtra("IS_VS_PC", false)

        //Se crea el viewModel de la actividad. En este caso se debe utilizar un Factory porque
        //hace uso de parámetros para inicializar el viewModel. Se utiliza el Provider para que
        //No se altere cuando se hace la rotación de la pantalla del celular.
        val viewModel = ViewModelProvider(
            this,
                                                    //Parámetros
            JuegoViewModelFactory(p1Name, p2Name, isVsPc)
        )[JuegoViewModel::class.java]

        //Se dibuja la pantalla con el setContent y se pasa como parámetro
        //juegoViewModel para que tenga la información del estado de la partida.
        setContent {
            JuegoScreen(juegoViewModel = viewModel)
        }
    }
}

//Composable principal del juego
@Composable
fun JuegoScreen(juegoViewModel: JuegoViewModel = viewModel()) {
    //Se obtienen los valores de las variables que representan el estado general del
    //juego y que permiten que corra como debe correr el kamisado.
    val turno by juegoViewModel.turnoActual.collectAsState()//representa el turno actual del juego
    val ganador by juegoViewModel.ganador.collectAsState()//representa el nombre del ganador para mostrarlo en el diálogo de ganador
    val esEmpate by juegoViewModel.esEmpate.collectAsState()//Representa si es empate el resultado de la partida
    val jugadorBloqueado by juegoViewModel.jugadorBloqueado.collectAsState()//representa cuando se bloquea a un jugador

    //valores que representan el nombre de los jugadores. Cuando es Player vs PC se le asigna el
    //nombre de PC a la PC.
    val nombreJ1 = juegoViewModel.nombreJugador1
    val nombreJ2 = juegoViewModel.nombreJugador2

    //Se obtiene el contexto y la actividad actual para la navegación
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as android.app.Activity

    //Se defome el reinicio de la actividad sin perder los valores cuando es la revancha
    val onRevancha = {
        //Se usa el intent que se utilizó cuando se cargó la actividad por primera vez
        //Ene ste caso la actividad se finaliza y consiguiente se inicia la actividad
        //pasándole como parámetro el intent que se usó orginalmente, esto permite mantener
        //la información que se colocó en un inicio, osea los nombres  y el modo de juego.
        activity.intent.let { intent ->
            activity.finish()
            activity.startActivity(intent)
        }
    }

    val onVolverMenu = {
        //Simplemente finaliza la actividad y vuelve a la actividad que estaba anteriormente
        activity.finish()
    }

    //Box principal en el que se encuentran todos los componentes del juego.
    Box(modifier = Modifier.fillMaxSize()) {
        //Todo se muestra de manera vertical por lo que se usa columna
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            //Se mandan a llamar los Composables que representan la info del juego y el tablero
            //Se agregan spacers para que se vea mejor.
            //InfoJuego recibe como parámetros el turno del jugador que sigue y los nombres.
            InfoJuego(turno, nombreJ1, nombreJ2)
            Spacer(modifier = Modifier.height(24.dp))
            //El tablero recibe como parámetro el juegoViewModel, esto ya que al interactuar
            //con el tablero se va a modificar información y la misma vista del tablero.
            //En InfoJuego no se manda el viewModel porque no afecta ni se interactúa con el encabezado.
            Tablero(juegoViewModel)
            Spacer(modifier = Modifier.height(12.dp))

            //Componente que mustra cuando un jugador fue bloqueado.
            //Se usa checando el estado de jugadorBloqueado, cuando sí existe se muestra el nombre.
            if (jugadorBloqueado != null) {
                val nombreBloqueado = if (jugadorBloqueado == Jugador.JUGADOR1) nombreJ1 else nombreJ2
                Text(
                    text = "Bloqueo a $nombreBloqueado",
                    color = Color.Red,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        //Funciona parecido al jugadorBloqueado, sin embargo, esta información se muestra en un
        //dialog. Igualmente cuando es empate se valida que exista ese resultado. Si existe
        //Se muestra el dialog con la información del ganador, o en este caso del empate.
        if (ganador != null) {
            val nombreGanador = if (ganador == Jugador.JUGADOR1) nombreJ1 else nombreJ2
            DialogoVictoria(
                nombreGanador = nombreGanador,
                onRevancha = onRevancha,
                onVolverMenu = onVolverMenu
            )
        } else if (esEmpate) {
            DialogoEmpate(
                onRevancha = onRevancha,
                onVolverMenu = onVolverMenu
            )
        }
    }
}

@Composable
fun Tablero(viewModel: JuegoViewModel) {
    //Valores que contiene el viewModel de los movimientos posibles que se pueden hacer
    val movimientos by viewModel.movimientosPosibles.collectAsState()
    //Valores que contiene el viewmodel de la ficha que debe moverse.
    val fichaSeleccionada by viewModel.fichaSeleccionada.collectAsState()

    Box(modifier = Modifier.aspectRatio(1f).border(2.dp, Color.Black)) {
        Column {
            //Se crea una matriz de f x c.
            for (f in 0..7) {
                Row(modifier = Modifier.weight(1f)) {
                    for (c in 0..7) {
                        //Se define el color de la casilla en base a los colores de la lista definida
                        //al principio y las coordenadas de la matriz
                        val colorCasilla = coloresKamisado[tablero[f][c]]
                        //Se define si hay casillas a las que la ficha puede ser movida. Se usa una Lista para esto
                        val esMovimientoPosible = movimientos.any { it.first == f && it.second == c }
                        //Se usa para definir si la ficha es la que debe moverse y asi dibujar algo para diferenciarla.
                        val esCasillaSeleccionada = fichaSeleccionada?.fila == f && fichaSeleccionada?.columna == c

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(colorCasilla)
                                .border(
                                    //Depende del estado de esCasillaSeleccionada se dibuja un borde azul clarito y grueso o normal
                                    width = if (esCasillaSeleccionada) 2.dp else 0.5.dp,
                                    color = if (esCasillaSeleccionada) ColorSeleccion
                                    else Color.Black.copy(alpha = 0.2f)
                                )
                                .then(
                                    //Si se identifica una casilla como que se puede mover la ficha ahí se
                                    //asigna un clickeable que permite dar click, en caso de seleccionar es casilla
                                    //Se realiza el onCasillaClicked.
                                    if (esMovimientoPosible)
                                        Modifier.clickable { viewModel.onCasillaClicked(f, c) }
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            //Si la casilla es una donde se pueda mover la ficha se dibuja un punto negro
                            if (esMovimientoPosible) {
                                PuntoSugerencia()
                            }

                            //Se identifica si existe alguna ficha parada en alguna casilla
                            //Si existe se hace el dibujo de la ficha, sino, no hace nada.
                            val fichaEnCasilla = viewModel.fichas.find { it.fila == f && it.columna == c }
                            fichaEnCasilla?.let { ficha ->
                                val colorContorno = if (ficha.equipo == Jugador.JUGADOR2) Color.White else Color.Black
                                Ficha(
                                    colorEquipo = colorContorno,
                                    colorFicha = ficha.colorInterior,
                                    onClick = { viewModel.onFichaClicked(ficha) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PuntoSugerencia() {
    //Se dibuja el box que representa el punto para sugerir movimiento
    Box(
        modifier = Modifier
            .size(20.dp)
            .background(Color.Black.copy(alpha = 0.6f), shape = CircleShape)
    )
}

@Composable
fun Ficha(colorEquipo: Color, colorFicha: Color, onClick: () -> Unit) {
    //Se dibuja el box que representa la ficha
    //Se envían los parámetros para dibujar el color de equipo y de ficha correspondientes
    Box(
        modifier = Modifier
            .fillMaxSize(0.6f)
            .background(colorFicha, shape = CircleShape)
            .border(10.dp, colorEquipo, CircleShape)
            .clickable { onClick() }
    )
}

@Composable
fun InfoJuego(turno: Jugador, nombreJ1: String, nombreJ2: String) {
    //Se envían los parámetros del estado del juego, en este caso el turno del jugador
    //El nombre del jugador1 y el jugador2.
    //Se checa de quién es el turno y se asigna el real
    val textoTurno = if (turno == Jugador.JUGADOR1) nombreJ1 else nombreJ2
    //Se dibuja el encabezado.
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "KAMISADO", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(text = "Turno de: $textoTurno", fontSize = 18.sp, color = Color.Gray)
    }
}

//Ambos diálogos funcionan similar. Reciben la información relevante del resultado del juego.
//En este caso el dialogoVictoria necesita el nombre del ganador para mostrarlo
//Tanto en empate como victoria se manda inRevancha y onVolverMenu para saber qué acción realizar
//cuando se presionan los botones correspondientes.
@Composable
fun DialogoVictoria(nombreGanador: String, onRevancha: () -> Unit, onVolverMenu: () -> Unit) {
    Dialog(onDismissRequest = {}) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, shape = RoundedCornerShape(16.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("¡Fin de la partida!", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("¡$nombreGanador gana!", fontSize = 18.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onVolverMenu,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
                ) { Text("Volver al menú", color = Color.White) }
                Button(
                    onClick = onRevancha,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) { Text("Revancha", color = Color.White) }
            }
        }
    }
}

@Composable
fun DialogoEmpate(onRevancha: () -> Unit, onVolverMenu: () -> Unit) {
    Dialog(onDismissRequest = {}) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, shape = RoundedCornerShape(16.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("¡Empate!", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Doble Bloqueo, nadie gana :c",
                    fontSize = 16.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onVolverMenu,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
                ) { Text("Volver al menú", color = Color.White) }
                Button(
                    onClick = onRevancha,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) { Text("Revancha", color = Color.White) }
            }
        }
    }
}