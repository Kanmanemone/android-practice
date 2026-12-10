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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.example.lintbasics.ui.theme.LintBasicsTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private val startedAt = SystemClock.elapsedRealtime()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.loadMessage()

        setContent {
            val state by viewModel.uiState.collectAsState()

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
