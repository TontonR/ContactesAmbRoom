package cat.institut.dam.contactes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ContactesViewModel(application: Application): AndroidViewModel(application) {
    private val repositori = ContactesRepository(application)
    private val textCerca = MutableLiveData("")

    val contactes: LiveData<List<Contacte>> = textCerca.switchMap { text ->
        if (text.isBlank()) repositori.tots() else repositori.cerca(text)
    }

    private val _carregant = MutableLiveData(false)
    val carregant: LiveData<Boolean> get() = _carregant

    private val _error = MutableLiveData(false)
    val error: LiveData<Boolean> get() = _error

    private val _contactesCarregats = MutableLiveData<Int?>()
    val contacteCarregats: LiveData<Int?> get() = _contactesCarregats

    private var carregaInicialFeta = false

    fun carregaInicial() {
        if (carregaInicialFeta) return
        carregaInicialFeta = true
        viewModelScope.launch {
            _carregant.value = true
            try {
                val total = repositori.ompeSiEsBuida(getApplication())
                if (total != null) _contactesCarregats.value = total
            } catch (e: Exception) {
                _error.value = true
            } finally {
                _carregant.value = true
            }
        }
    }

    fun recarrega() {
        viewModelScope.launch {
            _carregant.value = true
            try {
                _contactesCarregats.value = repositori.importaProva(getApplication())
            } catch (e: Exception) {
                _error.value = true
            } finally {
                _carregant.value = false
            }
        }
    }

    fun cerca(text: String) {
        textCerca.value = text
    }

    suspend fun contacte(id: Int): Contacte? = repositori.contacte(id)

    fun desa(contacte: Contacte) {
        viewModelScope.launch {
            repositori.desa(contacte)
        }
    }

    suspend fun desaNouEspera(contacte: Contacte): Int = repositori.desaNou(contacte)

    fun errorMostrat() {
        _error.value = false
    }

    fun contactesCarregatsMostrats(){
        _contactesCarregats.value = null
    }
}