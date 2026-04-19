package com.example.examenparcial

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.examenparcial.ui.theme.ExamenParcialTheme
import pantallaInicio.ui.InicioScreen
import pantallaJuego.JuegoActivity
import pantallaInicio.ui.GameMode
import android.content.Intent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExamenParcialTheme {
                InicioScreen(
                    onComenzar = { p1Name, p2Name, gameMode ->
                        //Aquí sí se crea el Intent y se lanza JuegoActivity
                        val intent = Intent(this, JuegoActivity::class.java).apply {
                            putExtra("PLAYER1_NAME", p1Name)
                            putExtra("PLAYER2_NAME", p2Name)
                            putExtra("IS_VS_PC", gameMode == GameMode.PVPC)
                        }
                        startActivity(intent)
                    }
                )
            }
        }
    }
}