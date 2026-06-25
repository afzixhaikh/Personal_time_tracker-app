package com.studytimer.app

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.studytimer.app.data.AppDatabase
import com.studytimer.app.data.StudySession
import com.studytimer.app.util.epochDayOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudyViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).studyDao()
    private val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Start time (epoch millis) of the in-progress session, or -1 if not running. */
    private val _runningStart = MutableStateFlow(prefs.getLong(KEY_START, -1L))
    val runningStart: StateFlow<Long> = _runningStart.asStateFlow()

    /** A clock that ticks once a second so the live timer display updates. */
    private val _now = MutableStateFlow(System.currentTimeMillis())
    val now: StateFlow<Long> = _now.asStateFlow()

    /** Map of LocalDate.toEpochDay() -> total study millis for that day. */
    val dailyTotals: StateFlow<Map<Long, Long>> =
        dao.getDailyTotals()
            .map { list -> list.associate { it.dayEpoch to it.total } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    init {
        viewModelScope.launch {
            while (true) {
                _now.value = System.currentTimeMillis()
                delay(1_000)
            }
        }
    }

    val isRunning: Boolean
        get() = _runningStart.value > 0

    /** Start the timer if stopped; stop and save the session if running. */
    fun toggle() {
        val start = _runningStart.value
        if (start > 0) {
            val end = System.currentTimeMillis()
            val duration = end - start
            if (duration > 0) {
                val session = StudySession(
                    startTime = start,
                    endTime = end,
                    durationMillis = duration,
                    dayEpoch = epochDayOf(start)
                )
                viewModelScope.launch(Dispatchers.IO) { dao.insert(session) }
            }
            prefs.edit().remove(KEY_START).apply()
            _runningStart.value = -1L
        } else {
            val s = System.currentTimeMillis()
            prefs.edit().putLong(KEY_START, s).apply()
            _runningStart.value = s
        }
    }

    /** Discard the in-progress session without saving it. */
    fun cancelRunning() {
        prefs.edit().remove(KEY_START).apply()
        _runningStart.value = -1L
    }

    fun sessionsForDay(day: Long): Flow<List<StudySession>> = dao.getSessionsForDay(day)

    fun totalBetween(startDay: Long, endDay: Long): Flow<Long> =
        dao.getTotalBetween(startDay, endDay)

    fun deleteSession(session: StudySession) {
        viewModelScope.launch(Dispatchers.IO) { dao.delete(session) }
    }

    companion object {
        private const val PREFS = "study_timer_prefs"
        private const val KEY_START = "running_start"
    }
}
