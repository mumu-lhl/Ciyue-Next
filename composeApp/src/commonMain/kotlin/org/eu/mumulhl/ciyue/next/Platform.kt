package org.eu.mumulhl.ciyue.next

interface Platform {
    val name: String
    suspend fun selectFiles(): List<String>

    companion object {
        lateinit var current: Platform
    }
}

expect fun getPlatform(): Platform