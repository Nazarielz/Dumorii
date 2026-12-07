package com.kelompoklima.dumorii.di

import com.kelompoklima.dumorii.data.remote.ApiClient
import com.kelompoklima.dumorii.repository.DumoriiRepository
import com.kelompoklima.dumorii.repository.NetworkDumoriiRepository

// Interface untuk menyediakan repository aplikasi
interface AppContainer {
    val dumoriiRepository: DumoriiRepository
}

// Implementasi dependency injection aplikasi
class DefaultAppContainer : AppContainer {
    // Inisialisasi repository hanya saat pertama kali digunakan
    override val dumoriiRepository: DumoriiRepository by lazy {
        NetworkDumoriiRepository(ApiClient.instance)
    }
}