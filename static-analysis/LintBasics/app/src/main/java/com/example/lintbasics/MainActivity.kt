package com.example.lintbasics

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.lifecycleScope
import com.example.lintbasics.ui.theme.LintBasicsTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private var state by mutableStateOf<DemoUiState>(DemoUiState.Loading)
    private val startedAt = SystemClock.elapsedRealtime()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LintBasicsTheme {
                Scaffold { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        ServerResponseContent(state)
                        StateChangeObserver(
                            state = state,
                            startedAt = startedAt,
                        )
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.loadMessage()
            // delay()는 UI 상태가 갱신될 때까지 기다리기 위해 필요하다.
            delay(5000)
            updateScreen(viewModel.uiState.value)
        }
    }

    private fun updateScreen(uiState: DemoUiState) {
        state = uiState
    }
}

@Composable
fun ServerResponseContent(state: DemoUiState, modifier: Modifier = Modifier) {
    Text(
        text = when (state) {
            is DemoUiState.Loading -> "서버 통신 대기 중"
            is DemoUiState.Ready -> state.message
        },
        modifier = modifier.wrapContentSize(Alignment.Center),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun StateChangeObserver(
    state: DemoUiState,
    startedAt: Long,
    modifier: Modifier = Modifier,
) {
    var changeHistory by remember { mutableStateOf("") }

    LaunchedEffect(state) {
        val endedAt = SystemClock.elapsedRealtime()
        val duration = (endedAt - startedAt) / 1000.0

        changeHistory += "\n%.2f초 만에 %s(으)로 변경됨".format(Locale.US, duration, state)
    }

    Text(
        text = changeHistory,
        modifier = modifier,
        textAlign = TextAlign.Center,
    )
}
