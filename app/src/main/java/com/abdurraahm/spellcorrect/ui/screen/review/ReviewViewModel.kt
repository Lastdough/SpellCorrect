package com.abdurraahm.spellcorrect.ui.screen.review

import androidx.collection.mutableIntSetOf
import androidx.compose.runtime.asIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abdurraahm.spellcorrect.data.local.model.Section
import com.abdurraahm.spellcorrect.data.local.model.SectionData
import com.abdurraahm.spellcorrect.data.local.model.WordEntry
import com.abdurraahm.spellcorrect.data.repository.MainRepository
import com.abdurraahm.spellcorrect.ui.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val mainRepository: MainRepository,
) : ViewModel() {
    val listOfSection: StateFlow<UiState<List<SectionData>>> =
        mainRepository.sectionInDB()
            .map { UiState.Success(it) }
            .flowOn(Dispatchers.IO)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = UiState.Loading
            )

    private val _listOf10RandomWords: MutableStateFlow<UiState<List<WordEntry>>> =
        MutableStateFlow(UiState.Loading)
    val listOf10RandomWords
        get() = _listOf10RandomWords.asStateFlow()

    private val _answered = mutableIntSetOf()

    private val _currentIndex = mutableIntStateOf(0)
    val currentIndex = _currentIndex.asIntState()

    fun nextQuestion() {
        _currentIndex.intValue++
    }

    private val _correctAnswers = mutableIntStateOf(0)
    val correctAnswers = _correctAnswers.asIntState()
    fun markQuestionAsCorrect() {
        if (_answered.add(_currentIndex.intValue)) {
            _correctAnswers.intValue++
        }
    }

    fun get10WordsOnSection(section: Section) {
        if (_listOf10RandomWords.value is UiState.Success) return
        viewModelScope.launch(Dispatchers.IO) {
            val list = mainRepository.reviewSpeak(section).first()
            _listOf10RandomWords.value = UiState.Success(list)
        }
    }

    // Speaking
    fun speech() = mainRepository.speechToTextManager()

    // TTS
    fun speak(text: String) = viewModelScope.launch(Dispatchers.IO) {
        mainRepository.speak(text)
    }
}