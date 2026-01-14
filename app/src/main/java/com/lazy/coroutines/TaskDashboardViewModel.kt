package com.lazy.coroutines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lazy.coroutines.TaskState.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

class TaskDashboardViewModel : ViewModel() {
    private val _userState = MutableStateFlow<TaskState>(Idle)
    private val _notificationsState = MutableStateFlow<TaskState>(Idle)
    private val _recommendationsState = MutableStateFlow<TaskState>(Idle)

    val state: StateFlow<TaskDashboardState> =
        combine(
            _userState,
            _notificationsState,
            _recommendationsState
        ) { user, notifications, recommendations ->
            TaskDashboardState(
                canStartProcesses = user.canPressButton() && notifications.canPressButton() && recommendations.canPressButton(),
                user = user,
                notifications = notifications,
                recommendations = recommendations
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TaskDashboardState()
        )

    //request everything with no problem
    fun allRequestWorks() {
        viewModelScope.launch {
            handleRequests()
        }
    }

    //user fails -> impact each state and react
    fun userFails() {
        viewModelScope.launch {
            handleRequests(shouldUserFail = true)
        }
    }

    //user works -> one of the others fails and cancel everything
    fun notificationFailsRecommendationCanceled() {
        viewModelScope.launch {
            handleRequests(shouldNotificationFail = true, keepWorking = false)
        }
    }

    //user works -> one of the others fails and the other works
    fun notificationFailsRecommendationWorks() {
        viewModelScope.launch {
            handleRequests(shouldNotificationFail = true)
        }
    }

    private suspend fun handleRequests(
        shouldUserFail: Boolean = false,
        shouldNotificationFail: Boolean = false,
        shouldRecommendationFail: Boolean = false,
        keepWorking: Boolean = true
    ) {
        _userState.value = Loading
        _notificationsState.value = Idle
        _recommendationsState.value = Idle

        try {
            val user = getUser(shouldUserFail)
            _userState.value = Success(user)
        } catch (e: Exception) {
            if (e is CancellationException){
                _userState.value = Cancelled
                throw e
            } else {
                _userState.value = Error(e.message ?: "Unknown error")
            }
            return
        }

        _notificationsState.value = Loading
        _recommendationsState.value = Loading

        if (keepWorking) {
            supervisorScope {
                val notification = async { getNotification(shouldNotificationFail) }
                val recommendation = async { getRecommendation(shouldRecommendationFail) }
                try {

                    _notificationsState.value = Success(notification.await())
                } catch (e: Exception) {
                    if (e is CancellationException){
                        _notificationsState.value = Cancelled
                        throw e
                    } else {
                        _notificationsState.value = Error(e.message ?: "Unknown error")
                    }
                }

                try {

                    _recommendationsState.value = Success(recommendation.await())
                } catch (e: Exception) {
                    if (e is CancellationException){
                        _recommendationsState.value = Cancelled
                        throw e
                    } else {
                        _recommendationsState.value = Error(e.message ?: "Unknown error")
                    }
                }
            }
        } else {
            try {
                coroutineScope {
                    val notification = async { getNotification(shouldNotificationFail) }
                    val recommendation = async { getRecommendation(shouldRecommendationFail) }

                    _notificationsState.value = Success(notification.await())
                    _recommendationsState.value = Success(recommendation.await())
                }
            } catch (e: CancellationException) {
                _notificationsState.value = Cancelled
                _recommendationsState.value = Cancelled
                throw e
            } catch (e: Exception) {
                _notificationsState.value = Error(e.message ?: "Unknown error")
                _recommendationsState.value = Cancelled
            }
        }
    }


    suspend fun getUser(shouldFail: Boolean = false): String {
        delay((1000L..2000L).random())
        //delay(2000L)
        if (shouldFail) {
            throw Exception("User failed")
        }
        return "User ${(1..5).random()}"
    }

    suspend fun getNotification(shouldFail: Boolean = false): String {
        delay((1000L..2000L).random())
        if (shouldFail) {
            throw Exception("Notification failed")
        }
        return "Notification ${(1..5).random()}"
    }

    suspend fun getRecommendation(shouldFail: Boolean = false): String {
        delay((1000L..2000L).random())
        if (shouldFail) {
            throw Exception("Recommendation failed")
        }
        return "Recommendation ${(1..5).random()}"
    }
}