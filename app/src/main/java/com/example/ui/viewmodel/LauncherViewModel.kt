package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CodeVerseRepository
import com.example.data.GameEdition
import com.example.data.LibraryItem
import com.example.data.MandateFrequency
import com.example.data.PreorderMandate
import com.example.data.UiState
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LauncherViewModel(
    private val repository: CodeVerseRepository,
    val currentUserId: String,
    initialDisplayName: String,
    initialEmail: String?
) : ViewModel() {

    private val _selectedEdition = MutableStateFlow(GameEdition.STANDARD)
    val selectedEdition: StateFlow<GameEdition> = _selectedEdition.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _activePreorder = MutableStateFlow<PreorderMandate?>(null)
    val activePreorder: StateFlow<PreorderMandate?> = _activePreorder.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing profile", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load profile"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val libraryState: StateFlow<UiState<List<LibraryItem>>> =
        repository.observeLibrary(currentUserId)
            .map<List<LibraryItem>, UiState<List<LibraryItem>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing library", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load library"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val preordersState: StateFlow<UiState<List<PreorderMandate>>> =
        repository.observePreorders(currentUserId)
            .map<List<PreorderMandate>, UiState<List<PreorderMandate>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing preorders", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load pre-order mandates"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    init {
        viewModelScope.launch {
            repository.ensureProfileInitialized(
                userId = currentUserId,
                displayName = initialDisplayName,
                email = initialEmail
            )
        }
    }

    fun selectEdition(edition: GameEdition) {
        _selectedEdition.value = edition
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showMessage(msg: String) {
        _feedbackMessage.value = msg
    }

    fun toggleWishlist(active: Boolean, edition: GameEdition = _selectedEdition.value) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.toggleWishlist(currentUserId, active, edition)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = if (active) {
                    "Added Lost Half Moon of Shiv to your wishlist & library."
                } else {
                    "Removed from wishlist."
                }
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Could not update wishlist."
            }
        }
    }

    fun updateProfile(displayName: String, gamerTag: String, preferredEdition: GameEdition) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateProfile(
                userId = currentUserId,
                displayName = displayName,
                gamerTag = gamerTag,
                preferredEdition = preferredEdition
            )
            _isBusy.value = false
            result.onSuccess {
                _selectedEdition.value = preferredEdition
                _feedbackMessage.value = "Player profile saved."
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Could not update profile."
            }
        }
    }

    fun updateLibraryMeta(gameId: String, favoriteFlag: Boolean, notes: String) {
        viewModelScope.launch {
            val result = repository.updateLibraryItemMeta(
                userId = currentUserId,
                gameId = gameId,
                favoriteFlag = favoriteFlag,
                notes = notes
            )
            result.onSuccess {
                _feedbackMessage.value = "Library entry updated."
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Could not update library entry."
            }
        }
    }

    fun createPreorderMandate(
        edition: GameEdition,
        frequency: MandateFrequency,
        onCreated: (PreorderMandate) -> Unit = {}
    ) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createPreorderMandate(
                userId = currentUserId,
                edition = edition,
                frequency = frequency
            )
            _isBusy.value = false
            result.onSuccess { mandate ->
                _activePreorder.value = mandate
                _feedbackMessage.value =
                    "Mandate ${mandate.mandateRef} locked for ${edition.formattedPrice}."
                onCreated(mandate)
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Could not lock pre-order mandate."
            }
        }
    }

    fun submitUtr(orderId: String, utr: String, onSuccess: () -> Unit = {}) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitUtrReference(
                userId = currentUserId,
                orderId = orderId,
                utrReference = utr
            )
            _isBusy.value = false
            result.onSuccess {
                _activePreorder.value = null
                _feedbackMessage.value =
                    "Payment reference submitted! Code Verse Studios will verify it shortly."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Invalid or rejected UTR reference."
            }
        }
    }

    fun cancelOrder(orderId: String) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.cancelPreorder(currentUserId, orderId)
            _isBusy.value = false
            result.onSuccess {
                _feedbackMessage.value = "Pre-order mandate cancelled."
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Could not cancel order."
            }
        }
    }

    fun setActivePreorder(mandate: PreorderMandate?) {
        _activePreorder.value = mandate
    }

    private companion object {
        const val TAG = "LauncherVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
