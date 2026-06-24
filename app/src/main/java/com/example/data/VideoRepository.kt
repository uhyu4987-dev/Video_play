package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class VideoRepository(private val videoDao: VideoDao) {
    val allVideos: Flow<List<Video>> = videoDao.getAllVideos()

    suspend fun insertVideo(video: Video) {
        videoDao.insertVideo(video)
    }

    suspend fun updateVideo(video: Video) {
        videoDao.updateVideo(video)
    }

    suspend fun deleteVideoById(id: Int) {
        videoDao.deleteVideoById(id)
    }

    suspend fun prepopulateIfEmpty() {
        val currentList = allVideos.first()
        if (currentList.isEmpty()) {
            val now = System.currentTimeMillis()
            val defaults = listOf(
                Video(
                    title = "For Bigger Meltdowns",
                    imageUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerMeltdowns.jpg",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
                    description = "High intensity action clips illustrating maximum hardware performance.",
                    category = "Demo",
                    timestamp = now - 10000
                ),
                Video(
                    title = "For Bigger Joyrides",
                    imageUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerJoyrides.jpg",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
                    description = "Experience the thrills and turns of a virtual joyride with stunning visual fidelity.",
                    category = "Demo",
                    timestamp = now - 20000
                ),
                Video(
                    title = "For Bigger Fun",
                    imageUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerFun.jpg",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                    description = "Chromecast fun promo displaying family moments and lighthearted entertainment.",
                    category = "Demo",
                    timestamp = now - 30000
                ),
                Video(
                    title = "For Bigger Escapes",
                    imageUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerEscapes.jpg",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                    description = "Chromecast escape video illustrating peaceful landscapes and natural wonders.",
                    category = "Demo",
                    timestamp = now - 40000
                ),
                Video(
                    title = "For Bigger Blazes",
                    imageUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerBlazes.jpg",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                    description = "Chromecast demo video featuring beautiful, bright flames and high-octane performance.",
                    category = "Demo",
                    timestamp = now - 50000
                ),
                Video(
                    title = "Elephant's Dream",
                    imageUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ElephantsDream.jpg",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                    description = "The story of two characters, Proog and Emo, inside a giant surreal machine.",
                    category = "Surreal",
                    timestamp = now - 60000
                ),
                Video(
                    title = "Tears of Steel",
                    imageUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/TearsOfSteel.jpg",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                    description = "A sci-fi film exploring a futuristic Amsterdam where giant robots control the streets.",
                    category = "Sci-Fi",
                    timestamp = now - 70000
                ),
                Video(
                    title = "Sintel",
                    imageUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/Sintel.jpg",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                    description = "Sintel is an independently produced fantasy film by the Blender Foundation.",
                    category = "Fantasy",
                    timestamp = now - 80000
                ),
                Video(
                    title = "Big Buck Bunny",
                    imageUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/BigBuckBunny.jpg",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    description = "A large and lovable rabbit deals with three mischievous rodents in this classic open-source film.",
                    category = "Animation",
                    timestamp = now - 90000
                )
            )
            for (v in defaults) {
                videoDao.insertVideo(v)
            }
        }
    }
}
