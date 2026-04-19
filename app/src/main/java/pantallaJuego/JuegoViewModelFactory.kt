package pantallaJuego

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class JuegoViewModelFactory(
    private val player1Name: String,
    private val player2Name: String,
    private val isVsPc: Boolean
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(JuegoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return JuegoViewModel(player1Name, player2Name, isVsPc) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}