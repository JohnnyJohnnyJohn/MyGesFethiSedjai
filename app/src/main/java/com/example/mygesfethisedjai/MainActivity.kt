package com.example.mygesfethisedjai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.mygesfethisedjai.core.MyGesApp
import com.example.mygesfethisedjai.navigation.AppNavHost
import com.example.mygesfethisedjai.ui.theme.MyGesFethiSedjaiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MyGesApp
        setContent {
            MyGesFethiSedjaiTheme {
                Surface(
                    modifier = Modifier,
                    color = MaterialTheme.colorScheme.background
                ) {
                    RootNavHost(app = app)
                }
            }
        }
    }
}

@Composable
private fun RootNavHost(app: MyGesApp) {
    val navController = rememberNavController()
    AppNavHost(
        navController = navController,
        app = app
    )
}

@Preview(showBackground = true)
@Composable
private fun RootPreview() {
    val dummyApp = MyGesApp()
    MyGesFethiSedjaiTheme {
        Surface(
            color = MaterialTheme.colorScheme.background
        ) {
            RootNavHost(app = dummyApp)
        }
    }
}