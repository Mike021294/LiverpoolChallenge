package com.challenge.challengeliverpool.feature

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.challenge.challengeliverpool.core.theme.ChallengeLiverpoolTheme
import com.challenge.challengeliverpool.feature.search.ui.SearchScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChallengeLiverpoolTheme {
                SearchScreen()
            }
        }
    }
}
