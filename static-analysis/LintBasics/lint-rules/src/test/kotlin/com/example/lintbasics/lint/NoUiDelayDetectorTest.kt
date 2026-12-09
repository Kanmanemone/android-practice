package com.example.lintbasics.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Issue

class NoUiDelayDetectorTest : LintDetectorTest() {
    override fun getDetector(): Detector = NoUiDelayDetector()
    override fun getIssues(): MutableList<Issue> = mutableListOf(NoUiDelayDetector.ISSUE)

    fun testReportsUiDelayWithGuidance() {
        lint().allowMissingSdk().files(
            kotlin(
                """
                package com.example.ui
                import kotlinx.coroutines.delay
                suspend fun showResult() { delay(5000) }
                """,
            ).indented(),
            coroutineDelayStub,
        ).run().expectContains(
            "Error: UI에서 응답 시간을 추측하지 말고 Repository가 완료된 상태를 관찰하세요. [NoUiDelay]",
        )
    }

    fun testAllowsDataLayerDelay() {
        lint().allowMissingSdk().files(
            kotlin(
                """
                package com.example.data
                import kotlinx.coroutines.delay
                suspend fun fakeServerCall() { delay(3000) }
                """,
            ).indented(),
            coroutineDelayStub,
        ).run().expectClean()
    }

    fun testAllowsSuppressedDelay() {
        lint().allowMissingSdk().files(
            kotlin(
                """
                package com.example.fake
                import android.annotation.SuppressLint
                import kotlinx.coroutines.delay
                @SuppressLint("NoUiDelay")
                suspend fun fakeServerCall() { delay(3000) }
                """,
            ).indented(),
            coroutineDelayStub,
            suppressLintStub,
        ).run().expectClean()
    }

    private val coroutineDelayStub = kotlin(
        """
        package kotlinx.coroutines
        suspend fun delay(timeMillis: Long) = Unit
        """,
    ).indented()

    private val suppressLintStub = java(
        """
        package android.annotation;
        public @interface SuppressLint {
            String[] value();
        }
        """,
    ).indented()
}
