package com.example.lintbasics.data

import kotlinx.coroutines.delay

class FakeMessageRepository {
    private val fakeServerDelayMillis = 3_000L

    suspend fun loadMessage(): String {
        delay(fakeServerDelayMillis)
        return "서버 응답 완료"
    }
}
