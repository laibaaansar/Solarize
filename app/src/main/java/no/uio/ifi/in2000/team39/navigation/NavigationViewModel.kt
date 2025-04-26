package no.uio.ifi.in2000.team39.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NavigationViewModel @Inject constructor() : ViewModel() {
    private var _navBarSelectedIndex: MutableStateFlow<Int> = MutableStateFlow(0)
    val navBarSelectedIndex: StateFlow<Int> = _navBarSelectedIndex.asStateFlow()

    private val _startDestination: MutableStateFlow<String> = MutableStateFlow("mapScreen")
    val startDestination: StateFlow<String> = _startDestination.asStateFlow()

    fun updateNavBarSelectedIndex(newIndex: Int) {
        _navBarSelectedIndex.value = newIndex
    }
}
