package com.yi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.systemBars
import androidx.compose.ui.platform.LocalDensity
import com.yi.app.ui.archive.ArchiveScreen
import com.yi.app.ui.nav.BottomNav
import com.yi.app.ui.nav.Tab
import com.yi.app.ui.theme.YiTheme
import com.yi.app.ui.today.TodayScreen
import com.yi.app.ui.verify.VerifyScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        com.yi.app.ui.theme.YiFonts.init(this)
        setContent {
            YiTheme {
                YiApp()
            }
        }
    }
}

@Composable
fun YiApp() {
    var currentTab by remember { mutableStateOf(Tab.Today) }
    val insets = WindowInsets.systemBars.asPaddingValues()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = insets.calculateTopPadding()),
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.weight(1f).fillMaxSize()
        ) {
            when (currentTab) {
                Tab.Today -> TodayScreen()
                Tab.Verify -> VerifyScreen()
                Tab.Archive -> ArchiveScreen()
            }
        }
        BottomNav(
            current = currentTab,
            onChange = { currentTab = it },
            modifier = Modifier.padding(bottom = insets.calculateBottomPadding()),
        )
    }
}
