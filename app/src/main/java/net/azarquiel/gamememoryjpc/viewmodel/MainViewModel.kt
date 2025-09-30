package net.azarquiel.gamememoryjpc.viewmodel

import android.content.Context
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.azarquiel.gamememoryjpc.R
import kotlin.random.Random



class MainViewModel: ViewModel() {
    companion object {
        const val FILAS = 5
        const val COLUMNAS = 4
    }


    private var durmiento = false

    private lateinit var newidsImagenTablero: Array<Array<Int>>
    private val _intentos = MutableLiveData(0)
    val intentos: LiveData<Int> = _intentos
    private var aciertos = 0
    private var primeraColumn = 0
    private var primeraFila = 0
    private var isPrimera = true
    val pokemon809 = Array(809) { i -> i + 1 }
    val pokemon20 = Array(20) { 0 }
    val tablero = Array(5) { i -> Array(4) { 0 } }

    private val _idsImagenTablero = MutableLiveData(Array(5) { i -> Array(4) { R.drawable.tapa } })
    val idsImagenTablero: LiveData<Array<Array<Int>>> = _idsImagenTablero

    val random = Random(System.currentTimeMillis())

    init {
        newGame()
    }

    private fun newGame() {
        pokemon809.shuffle(random)
        makeTablero()
    }

    private fun makeTablero() {
        for (i in 0..<10) {
            for (j in 0..<2) {
                pokemon20[i * 2 + j] = pokemon809[i]
            }
        }
        pokemon20.shuffle(random)
        for (i in 0..<5) {
            for (j in 0..<4) {
                tablero[i][j] = pokemon20[i * 4 + j]
            }
        }
    }

    fun play(fila: Int, column: Int, context: Context) {
        if (durmiento) return

        // Evitamos pulsar cartas ya descubiertas
        if (_idsImagenTablero.value!![fila][column] != R.drawable.tapa) return

        // Hacemos una copia correcta de la matriz de imágenes
        newidsImagenTablero = _idsImagenTablero.value!!.copyOf()

        val pokemonNumber = tablero[fila][column]
        val pokemonName = "pokemon$pokemonNumber"
        val id = context.resources.getIdentifier(pokemonName, "drawable", context.getPackageName())
        newidsImagenTablero[fila][column] = id
        _idsImagenTablero.value = newidsImagenTablero

        ckeck(fila, column, context)
    }


    private fun ckeck(fila: Int, column: Int, context: Context) {
        if (isPrimera) {
            // Guardamos la primera carta seleccionada
            primeraFila = fila
            primeraColumn = column
        } else {
            // Evitamos que se haga clic dos veces en la misma carta
            if (primeraFila == fila && primeraColumn == column) return
            _intentos.value = _intentos.value!! + 1 // cada vez que elegimos 2 cartas, sumamos intento

            // Si las cartas son diferentes
            if (tablero[primeraFila][primeraColumn] != tablero[fila][column]) {
                // tapar
                durmiento = true
                viewModelScope.launch {
                    delay(1000) // esperamos 1 segundo para que el jugador las vea
                    launch {
                        newidsImagenTablero = _idsImagenTablero.value!!.copyOf()

                        // volvemos a tapar las dos cartas
                        newidsImagenTablero[fila][column] = R.drawable.tapa
                        newidsImagenTablero[primeraFila][primeraColumn] = R.drawable.tapa
                        _idsImagenTablero.value = newidsImagenTablero
                        durmiento = false
                    }
                }

            }
            // // Si son iguales ✅
            else {
                aciertos++
                if (aciertos == 10) {
                    msg("Has ganado en ${_intentos.value} intentos!", context)

                }

            }

        }
        // Cambiamos el turno: si era primera → ahora será segunda, y viceversa

        isPrimera = !isPrimera
    }

    fun msg(message: String, context: Context) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()


    }


}
