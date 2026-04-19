package pantallaJuego

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class JuegoViewModel(
    private val player1Name: String,
    private val player2Name: String,
    private val isVsPc: Boolean
) : ViewModel() {

    //Variables que se utilizan para gestionar la partida del juego. Se usan públicas y privadas
    //para proteger los datos. De cada variable hay dos.
    //Turno actual define de quién es el turno. Es importante para mostrar el encabezado
    //y definir quién puede mover ficha.
    private val _turnoActual = MutableStateFlow(Jugador.JUGADOR1)
    val turnoActual: StateFlow<Jugador> = _turnoActual.asStateFlow()

    //Representa los nombres y se puede acceder con el get para mostrarlos en la vista
    val nombreJugador1: String get() = player1Name
    val nombreJugador2: String get() = player2Name
    //Representa las fichas
    private val _fichas = mutableStateListOf<FichaModel>()
    val fichas: List<FichaModel> get() = _fichas

    //Lista que representa los de movimientos posibles de una ficha
    private val _movimientosPosibles = MutableStateFlow<List<Pair<Int, Int>>>(emptyList())
    val movimientosPosibles: StateFlow<List<Pair<Int, Int>>> = _movimientosPosibles.asStateFlow()

    //Representa el estado de la ficha seleccionada
    private val _fichaSeleccionada = MutableStateFlow<FichaModel?>(null)
    val fichaSeleccionada: StateFlow<FichaModel?> = _fichaSeleccionada.asStateFlow()

    //Define el estado de ganador, en caso de que algún jugador haya conseguido ganar.
    private val _ganador = MutableStateFlow<Jugador?>(null)
    val ganador: StateFlow<Jugador?> = _ganador.asStateFlow()

    //Lo mismo que ganador pero ahora con empate
    private val _esEmpate = MutableStateFlow(false)
    val esEmpate: StateFlow<Boolean> = _esEmpate.asStateFlow()

    //Representa el estado de si un jugador no puede mover su ficha por bloqueo, entonces
    //Se identifica con este estado para tomar acción en saltar turno
    private val _jugadorBloqueado = MutableStateFlow<Jugador?>(null)
    val jugadorBloqueado: StateFlow<Jugador?> = _jugadorBloqueado.asStateFlow()


    //Permite contar si se hcieron dos bloqueos seguidos para definir si es un doble bloqueo
    private var bloqueosConsecutivos = 0
    //Representa el color de la casilla en que se colocó la ficha anterior.
    private var colorForzado: androidx.compose.ui.graphics.Color? = null

    init {
        prepararPartida()
    }

    private fun prepararPartida() {
        //Coloca las fichas en su respectiva lista, ya que cada jugador tiene diferentes fichas
        //con las que interactuará
        for (i in 0..7) {
            _fichas.add(FichaModel(Jugador.JUGADOR2, coloresKamisado[tablero[0][i]], 0, i))
            _fichas.add(FichaModel(Jugador.JUGADOR1, coloresKamisado[tablero[7][i]], 7, i))
        }
    }

    //Función para seleccionar ficha
    fun onFichaClicked(ficha: FichaModel) {
        //Bloquear interacción si es turno del PC
        if (isVsPc && _turnoActual.value == Jugador.JUGADOR2) return
        if (ficha.equipo != _turnoActual.value) return
        if (colorForzado != null && ficha.colorInterior != colorForzado) return

        //Se asigna el valor de la ficha seleccionada para saber cuál debe moverse
        _fichaSeleccionada.value = ficha
        //En base a la ficha seleccionada se calculan los posibles movimiento que puede tener
        calcularMovimientos(ficha)
    }

    //Función para seleccionar casilla a cuál moverse
    fun onCasillaClicked(fila: Int, columna: Int) {
        //Bloquear interacción si es turno del PC
        if (isVsPc && _turnoActual.value == Jugador.JUGADOR2) return
        val ficha = _fichaSeleccionada.value ?: return
        //Se verifica que la ficha sí pueda ser movida, en caso de que sí realiza el movimiento de la
        //ficha a su nueva posición con la función moverFicha.
        val esMovimientoValido = _movimientosPosibles.value.any { it.first == fila && it.second == columna }
        if (esMovimientoValido) {
            moverFicha(ficha, fila, columna)
        }
    }

    private fun moverFicha(ficha: FichaModel, nuevaFila: Int, nuevaColumna: Int) {
        val index = _fichas.indexOf(ficha)
        if (index != -1) {
            //Se mueve la ficha
            _fichas[index] = ficha.copy(fila = nuevaFila, columna = nuevaColumna)
        }

        //Verifica si ya llegó al otro extremo, depende de si es jugador1 o 2 es 0 o 7
        //el número de fila que se establece como meta
        val filaMeta = if (ficha.equipo == Jugador.JUGADOR1) 0 else 7
        if (nuevaFila == filaMeta) {
            _ganador.value = ficha.equipo
            _fichaSeleccionada.value = null
            _movimientosPosibles.value = emptyList()
            return
        }

        //Si se mueve una ficha se reinicia el contador de bloqueos.
        bloqueosConsecutivos = 0
        _jugadorBloqueado.value = null

        //Se obtiene el color en donde cayó la ficha de este turno
        colorForzado = coloresKamisado[tablero[nuevaFila][nuevaColumna]]
        _fichaSeleccionada.value = null
        _movimientosPosibles.value = emptyList()

        _turnoActual.value = if (_turnoActual.value == Jugador.JUGADOR1) Jugador.JUGADOR2 else Jugador.JUGADOR1

        autoSeleccionarFichaForzada()
    }

    //Función para determinar qué ficha se debe mover en base a donde cayó la ficha anterior
    private fun autoSeleccionarFichaForzada() {
        //Si aún no hay color anterior en el que cayó la ficha se ignora todo esto
        val color = colorForzado ?: return
        val jugadorActual = _turnoActual.value

        //Se encuentra el color que debe usarse
        val fichaObligatoria = _fichas.find {
            it.equipo == jugadorActual && it.colorInterior == color
        } ?: return

        //Se llama la función calcularMovimientosParaFicha para saber qué movimientos posibles hay
        val movimientos = calcularMovimientosParaFicha(fichaObligatoria)

        //Si se definió que no hay movimientos disponibles aumenta el contador de bloqueos
        if (movimientos.isEmpty()) {
            bloqueosConsecutivos++
            _jugadorBloqueado.value = jugadorActual

            //Si hay 2 bloqueos se termina en empate y sale
            if (bloqueosConsecutivos >= 2) {
                _esEmpate.value = true
                _fichaSeleccionada.value = null
                _movimientosPosibles.value = emptyList()
                return
            }

            colorForzado = coloresKamisado[tablero[fichaObligatoria.fila][fichaObligatoria.columna]]
            _turnoActual.value = if (jugadorActual == Jugador.JUGADOR1) Jugador.JUGADOR2 else Jugador.JUGADOR1
            autoSeleccionarFichaForzada()
        } else {
            _fichaSeleccionada.value = fichaObligatoria
            _movimientosPosibles.value = movimientos

            //Si es turno del PC, ejecutar movimiento automático con delay visual
            if (isVsPc && jugadorActual == Jugador.JUGADOR2) {
                ejecutarMovimientoPC(fichaObligatoria, movimientos)
            }
        }
    }

    //Elige una casilla aleatoria de los movimientos posibles y la ejecuta con un pequeño delay
    private fun ejecutarMovimientoPC(ficha: FichaModel, movimientos: List<Pair<Int, Int>>) {
        viewModelScope.launch {
            delay(1200) //Pausa para que el jugador vea qué ficha está por mover el PC
            val movimientoElegido = movimientos.random()
            moverFicha(ficha, movimientoElegido.first, movimientoElegido.second)
        }
    }

    private fun calcularMovimientosParaFicha(ficha: FichaModel): List<Pair<Int, Int>> {
        //Se crea una lista para identificar las casillas a las que podría moverse la ficha seleccionada
        val posibles = mutableListOf<Pair<Int, Int>>()
        //Si es jugador 1 o 2 irá hacia arriba o hacia abajo
        val direccionFila = if (ficha.equipo == Jugador.JUGADOR1) -1 else 1
        //Movimiento enfrente, diagonal izquierdo o diagonal derecho
        val direccionesColumna = listOf(-1, 0, 1)

        //Con los ciclos puede verificar tanto en las diagonales como en la dirección de enfrente
        //Para verificar si existen movimientos posibles.
        for (dc in direccionesColumna) {
            var f = ficha.fila + direccionFila
            var c = ficha.columna + dc

            while (f in 0..7 && c in 0..7) {
                val hayFicha = _fichas.any { it.fila == f && it.columna == c }
                if (hayFicha) break
                posibles.add(Pair(f, c))
                f += direccionFila
                c += dc
            }
        }
        return posibles
    }

    private fun calcularMovimientos(ficha: FichaModel) {
        //Se llama a la función calcularMovimientosParaFicha
        _movimientosPosibles.value = calcularMovimientosParaFicha(ficha)
    }

    //Se reinicia el estado de todos los valores que definen el estado del juego.
    //Se prepara la partida para comenzar de nuevo.
    fun reiniciarPartida() {
        _fichas.clear()
        _turnoActual.value = Jugador.JUGADOR1
        _movimientosPosibles.value = emptyList()
        _fichaSeleccionada.value = null
        _ganador.value = null
        _esEmpate.value = false
        _jugadorBloqueado.value = null
        bloqueosConsecutivos = 0
        colorForzado = null
        prepararPartida()
    }
}