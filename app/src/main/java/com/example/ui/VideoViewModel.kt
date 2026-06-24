package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Video
import com.example.data.VideoDatabase
import com.example.data.VideoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VideoViewModel(private val repository: VideoRepository) : ViewModel() {

    // All videos sorted recent first from Room
    val allVideos: StateFlow<List<Video>> = repository.allVideos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    val videosPerPage = 7

    // Paginated list based on the current page and total list of videos
    val paginatedVideos: StateFlow<List<Video>> = combine(allVideos, _currentPage) { list, page ->
        val startIndex = (page - 1) * videosPerPage
        if (startIndex >= list.size) {
            emptyList()
        } else {
            val endIndex = (startIndex + videosPerPage).coerceAtMost(list.size)
            list.subList(startIndex, endIndex)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Total page count
    val totalPages: StateFlow<Int> = allVideos.combine(_currentPage) { list, _ ->
        if (list.isEmpty()) 1 else kotlin.math.ceil(list.size.toDouble() / videosPerPage).toInt()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 1
    )

    init {
        // Prepopulate database with working video links on first run
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    fun setPage(page: Int) {
        viewModelScope.launch {
            _currentPage.value = page.coerceIn(1, 1000)
        }
    }

    fun addVideo(title: String, imageUrl: String, videoUrl: String, description: String, category: String) {
        viewModelScope.launch {
            val newVideo = Video(
                title = title,
                imageUrl = imageUrl,
                videoUrl = videoUrl,
                description = description,
                category = category,
                timestamp = System.currentTimeMillis() // Latest timestamp puts it on Page 1
            )
            repository.insertVideo(newVideo)
            // Go to page 1 to see the newly uploaded video
            _currentPage.value = 1
        }
    }

    fun editVideo(id: Int, title: String, imageUrl: String, videoUrl: String, description: String, category: String) {
        viewModelScope.launch {
            val updatedVideo = Video(
                id = id,
                title = title,
                imageUrl = imageUrl,
                videoUrl = videoUrl,
                description = description,
                category = category,
                timestamp = System.currentTimeMillis() // Update timestamp to bring it to top, or keep?
                // Brining it to the top is highly intuitive for content management!
            )
            repository.updateVideo(updatedVideo)
        }
    }

    fun deleteVideo(id: Int) {
        viewModelScope.launch {
            repository.deleteVideoById(id)
            // Ensure page bounds are not exceeded after deletion
            val totalCount = allVideos.value.size - 1
            val maxPage = kotlin.math.max(1, kotlin.math.ceil(totalCount.toDouble() / videosPerPage).toInt())
            if (_currentPage.value > maxPage) {
                _currentPage.value = maxPage
            }
        }
    }

    class Factory(private val repository: VideoRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(VideoViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return VideoViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
