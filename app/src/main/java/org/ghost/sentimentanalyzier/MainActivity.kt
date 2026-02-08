package org.ghost.sentimentanalyzier

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.ghost.sentimentanalyzier.ui.EmotionScreen
import org.ghost.sentimentanalyzier.ui.theme.SentimentAnalyzierTheme
import vokaturi.vokaturisdk.entities.Voice
//import vokaturi.vokaturisdk.entities.EmotionProbabilities
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SentimentAnalyzierTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    EmotionScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    val voice = Voice(10f, 10)
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    SentimentAnalyzierTheme {
        Greeting("Android")
    }
}