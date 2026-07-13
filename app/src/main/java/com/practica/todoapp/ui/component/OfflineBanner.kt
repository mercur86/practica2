package com.practica.todoapp.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.practica.todoapp.ui.theme.OfflineOrangeText
import com.practica.todoapp.ui.theme.OfflineYellow
import com.practica.todoapp.ui.theme.OfflineYellowBorder

@Composable
fun OfflineBanner(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(OfflineYellow)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.WifiOff,
            contentDescription = "Sin conexión",
            tint = OfflineOrangeText,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = "Sin conexión — mostrando datos cacheados",
            color = OfflineOrangeText
        )
    }
}
