package com.kklorenzotesta.rapidwheel.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kklorenzotesta.rapidwheel.view.components.WheelActivityLayout
import com.kklorenzotesta.rapidwheel.view.ui.theme.RapidWheelTheme

class WheelActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RapidWheelTheme {
                WheelActivityLayout(
                    onCloseActivity = { finish() },
                )
            }
        }
    }
}
