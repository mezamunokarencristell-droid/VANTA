package com.vanta.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vanta.app.data.ApplicationEntity
import com.vanta.app.data.JobEntity
import com.vanta.app.data.NominatimClient
import com.vanta.app.data.PlaceDto
import com.vanta.app.data.Seed
import com.vanta.app.data.Status
import com.vanta.app.data.UserEntity
import com.vanta.app.data.ReviewEntity
import com.vanta.app.data.VantaDatabase
import com.vanta.app.data.imageFor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchState(
    val loading: Boolean = false,
    val results: List<PlaceDto> = emptyList(),
    val error: String? = null,
)

class VantaViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = VantaDatabase.get(app).dao()

    val users: StateFlow<List<UserEntity>> =
        dao.users().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val jobs: StateFlow<List<JobEntity>> =
        dao.jobs().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val applications: StateFlow<List<ApplicationEntity>> =
        dao.applications().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val currentUserId = MutableStateFlow<Long?>(null)
    val currentUser: StateFlow<UserEntity?> =
        combine(users, currentUserId) { list, id -> list.firstOrNull { it.id == id } }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _search = MutableStateFlow(SearchState())
    val search: StateFlow<SearchState> = _search.asStateFlow()

    init {
        viewModelScope.launch {
            if (dao.userCount() == 0) {
                dao.insertUsers(Seed.users)
            }
        }
    }

    fun login(userId: Long) { currentUserId.value = userId }
    fun logout() { currentUserId.value = null; clearSearch() }

    // ---------- Solicitante ----------
    fun publishJob(
        requesterId: Long, title: String, description: String, pay: Int,
        start: String, end: String, urgent: Boolean, jobDate: String,
        workersNeeded: Int, place: PlaceDto, photoUris: List<String>,
    ) = viewModelScope.launch {
        dao.insertJob(
            JobEntity(
                title = title.trim(),
                description = description.trim().ifBlank { "Sin descripción." },
                category = "Turnos", pay = pay, startTime = start, endTime = end,
                urgent = urgent, jobDate = jobDate, workersNeeded = workersNeeded,
                photoUris = photoUris.joinToString("\n"),
                placeName = place.displayName.split(",").take(3).joinToString(",").trim(),
                lat = place.lat.toDoubleOrNull(), lon = place.lon.toDoubleOrNull(),
                status = Status.PENDIENTE, requesterId = requesterId,
                imageUrl = imageFor("Turnos", (System.currentTimeMillis() % 1000).toInt()),
            )
        )
    }

    fun updateProfilePhoto(userId: Long, uri: String) = viewModelScope.launch {
        dao.updateUserPhoto(userId, uri)
    }

    fun reviewsFor(userId: Long) = dao.reviewsFor(userId)

    fun addReview(targetUserId: Long, authorUserId: Long, rating: Int, comment: String) = viewModelScope.launch {
        dao.insertReview(ReviewEntity(targetUserId = targetUserId, authorUserId = authorUserId, rating = rating, comment = comment.trim()))
        dao.refreshUserRating(targetUserId)
    }

    fun confirmCompleted(jobId: Long) = viewModelScope.launch {
        val job = jobs.value.firstOrNull { it.id == jobId } ?: return@launch
        dao.setJobStatus(jobId, Status.COMPLETADO)
        applications.value.filter { it.jobId == jobId && it.status == Status.TRABAJADOR_TERMINO }
            .forEach { dao.incrementCompleted(it.workerId) }
    }

    // ---------- Trabajador ----------
    fun apply(jobId: Long, workerId: Long) = viewModelScope.launch {
        val already = applications.value.any { it.jobId == jobId && it.workerId == workerId }
        if (!already) dao.insertApplication(ApplicationEntity(jobId = jobId, workerId = workerId, status = Status.PENDIENTE))
    }

    fun shareWorkerLocation(jobId: Long, lat: Double, lon: Double) = viewModelScope.launch {
        dao.updateWorkerLocation(jobId, lat, lon)
    }

    fun markFinished(jobId: Long, workerId: Long) = viewModelScope.launch { dao.finishWorker(jobId, workerId) }

    // ---------- Coordinador ----------
    fun approveJob(jobId: Long) = viewModelScope.launch { dao.setJobStatus(jobId, Status.APROBADO) }
    fun rejectJob(jobId: Long) = viewModelScope.launch { dao.setJobStatus(jobId, Status.RECHAZADO) }
    fun assign(app: ApplicationEntity) = viewModelScope.launch { dao.assign(app) }
    fun rejectApplication(app: ApplicationEntity) =
        viewModelScope.launch { dao.setApplicationStatus(app.id, Status.RECHAZADA) }

    // ---------- API Nominatim (bajo demanda, sin autocompletado) ----------
    fun searchPlace(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _search.value = SearchState(loading = true)
            _search.value = try {
                val results = NominatimClient.api.search(query.trim())
                if (results.isEmpty()) SearchState(error = "Sin resultados para \"$query\".")
                else SearchState(results = results)
            } catch (e: Exception) {
                SearchState(error = "No se pudo consultar la API: ${e.message ?: "error de red"}")
            }
        }
    }

    fun clearSearch() { _search.value = SearchState() }
}
