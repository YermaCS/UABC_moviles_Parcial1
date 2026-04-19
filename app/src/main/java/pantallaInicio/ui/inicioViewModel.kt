package pantallaInicio.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

//Clase enum para representar los tipos de modos de juego que peude seleccionar el jugador
//dependiendo del modo de juego que seleccioné se mostrará.
enum class GameMode { NONE, PVP, PVPC }

//Clase viewModel que gestiona la interacción del usuario con la app desde la vista, se usan las
//funciones OnModeSelected, onP1NameChange y onP2NameChange para decirle al viewModel que debe
//hacer algún cambio en la app.
class InicioViewModel : ViewModel() {
    //Las variables gameMode representan el modo de juego seleccioando, la variable con el
    //guión bajo es la variable privada de la clase InicioViewModel, esto para proteger el dato
    //La variable sin el guión bajo es pública y es la que se modifica al llamar las funciones.
    //MutableStateFlow indica cuándo el valor de la variable cambia.
    private val _gameMode = MutableStateFlow(GameMode.NONE)
    val gameMode: StateFlow<GameMode> = _gameMode.asStateFlow()

    //Las variables siguientes hacen prácticamente lo mismo que la variable gamemode, sin embargo,
    //estas en lugar de representar el modo de juego son los nombres de los jugadores, si se modifica
    //el textField se llama la función para representar el cambio en el textField
    private val _player1Name = MutableStateFlow("")
    val player1Name: StateFlow<String> = _player1Name.asStateFlow()

    private val _player2Name = MutableStateFlow("")
    val player2Name: StateFlow<String> = _player2Name.asStateFlow()

    //La función onModeSelected se llama cuando se selecciona algún modo de juego, se
    fun onModeSelected(mode: GameMode) { _gameMode.value = mode }
    fun onP1NameChange(name: String) { _player1Name.value = name }
    fun onP2NameChange(name: String) { _player2Name.value = name }

    fun isStartEnabled(): Boolean {
        return _gameMode.value != GameMode.NONE && _player1Name.value.isNotBlank() &&
                (_gameMode.value == GameMode.PVPC || _player2Name.value.isNotBlank())
    }
}