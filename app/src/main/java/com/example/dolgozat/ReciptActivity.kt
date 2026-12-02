package com.example.dolgozat


import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class ReceiptActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val plate = intent.getStringExtra("plate") ?: ""
        val arrival = intent.getLongExtra("arrival", 0L)
        val departure = intent.getLongExtra("departure", 0L)
        val fee = intent.getIntExtra("fee", 0)
        val minutes = (departure - arrival) / 60000

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("dolgozat", style = MaterialTheme.typography.headlineMedium)
                        Text("Fizetesi bizonylat", style = MaterialTheme.typography.titleLarge)
                        Text("Rendszam: " + plate)
                        Text("Erkezs: " + formatTime(arrival))
                        Text("Tavozas: " + formatTime(departure))
                        Text("Parkolasi ido: " + minutes + " perc")
                        Text("Fizetendo: " + fee + " ft")
                        Button(onClick = {
                            val i = Intent(this@ReceiptActivity, MainActivity::class.java)
                            i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            startActivity(i)
                            finish()
                        }) { Text("Vissza a parkolohelyekhez") }
                    }
                }
            }
        }
    }
}