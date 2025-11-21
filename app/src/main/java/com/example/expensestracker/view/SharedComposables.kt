package com.example.expensestracker.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults

@Composable
fun AppScaffold(
    title: String,
    showBack: Boolean = false,
    onBack: (() -> Unit)? = null,
    floatingAction: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = { AppTopBar(title = title, showBack = showBack, onBack = onBack) },
        floatingActionButton = {
            if (floatingAction != null) {
                floatingAction()
            }
        }
    ) { padding ->
        Surface(modifier = Modifier
            .padding(padding)
            .fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                content(padding)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    showBack: Boolean = false,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null
) {
    CenterAlignedTopAppBar(
        title = {
            if (subtitle == null) {
                Text(text = title)
            } else {
                androidx.compose.foundation.layout.Column {
                    Text(text = title)
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        navigationIcon = {
            if (showBack && onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors()
    )
}



