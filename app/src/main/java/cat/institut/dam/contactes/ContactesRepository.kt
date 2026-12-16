package cat.institut.dam.contactes

import android.content.Context
import androidx.lifecycle.LiveData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ContactesRepository(context: Context) {

    private val dao = ContactesDatabase.get(context).contacteDao()

    fun tots(): LiveData<List<Contacte>> = dao.tots()

    fun cerca(text: String): LiveData<List<Contacte>> = dao.cerca(text)

    suspend fun contacte(id: Int): Contacte? = dao.perId(id)

    suspend fun desa(contacte: Contacte) = withContext(Dispatchers.IO) {
        dao.insereix(contacte)
    }

    suspend fun desaNou(contacte: Contacte) = withContext(Dispatchers.IO) {
        dao.insereixAmbIdNou(contacte)
    }

    suspend fun esborra(contacte: Contacte) = withContext(Dispatchers.IO) {
        dao.esborra(contacte)
    }

    suspend fun ompeSiEsBuida(context: Context): Int? = withContext(Dispatchers.IO) {
        if (dao.quantitat() == 0) {
            dao.insereixTots(obteContacteDeProva(context))
            dao.quantitat()
        } else {
            null
        }
    }

    suspend fun importaProva(context: Context): Int = withContext(Dispatchers.IO) {
        dao.insereixTots(obteContacteDeProva(context))
        dao.quantitat()
    }

    private fun obteContacteDeProva(context: Context): List<Contacte> {
        return try {
            ContactesService.desDeXarxa()
        } catch (e: Exception) {
            ContactesService.desDeRecurs(context)
        }
    }
}