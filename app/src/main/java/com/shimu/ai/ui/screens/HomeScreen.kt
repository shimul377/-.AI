package com.shimu.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shimu.ai.ui.components.AiOrb
import com.shimu.ai.ui.nav.Screen

@Composable
fun HomeScreen(items: List<Screen>, onOpen: (Screen) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        AiOrb()
        Text(
            "শিমু",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(vertical = 12.dp)
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items) { s ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpen(s) },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Text(s.title, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}
