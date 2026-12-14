package raiyan.student.sparklin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import raiyan.student.sparklin.ui.SparklineGameScreen
import raiyan.student.sparklin.ui.theme.SparklinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SparklinTheme {
                SparklineGameScreen()
            }
        }
    }
}
