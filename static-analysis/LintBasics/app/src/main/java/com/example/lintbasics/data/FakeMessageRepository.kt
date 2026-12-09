package com.example.lintbasics.data

import android.annotation.SuppressLint
import kotlinx.coroutines.delay

class FakeMessageRepository {
    private val fakeServerDelayMillis = 3_000L

    @SuppressLint("NoUiDelay")
    suspend fun loadMessage(): String {
        delay(fakeServerDelayMillis)
        return "서버 응답 완료"
    }
}
