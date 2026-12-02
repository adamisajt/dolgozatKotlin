package com.example.dolgozat

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatTime(t: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(t))

fun calcFee(arrival: Long, departure: Long, rate: Int): Int {
    val minutes = (departure - arrival) / 60000
    var hours = ((minutes + 59) / 60).toInt()
    if (hours < 1) hours = 1
    return hours * rate
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    App()
                }
            }
        }
    }
}

@Composable
fun App() {
    val context = LocalContext.current
    val db = remember { DbHelper(context) }
    val prefs = remember { context.getSharedPreferences("settings", Context.MODE_PRIVATE) }

    var screen by remember { mutableStateOf("main") }
    var active by remember { mutableStateOf(db.getActive()) }
    var history by remember { mutableStateOf(db.getHistory()) }
    var plate by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var rateText by remember { mutableStateOf(prefs.getInt("rate", 600).toString()) }
    var rateMsg by remember { mutableStateOf("") }

    fun refresh() {
        active = db.getActive()
        history = db.getHistory()
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
        Text("dolgozat", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { screen = "main" }) { Text("Parkolo") }
            Button(onClick = { screen = "history" }) { Text("Elozmenyek") }
            Button(onClick = { screen = "settings" }) { Text("Beallitasok") }
        }
        Spacer(Modifier.height(16.dp))



        //-------------------------------------------------------MAIN
        if (screen == "main") {
            Text("Parkolo autok szama: " + active.size, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = plate,
                onValueChange = { plate = it },
                label = { Text("Rendszám") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (error != "") {
                Text(error, color = MaterialTheme.colorScheme.error)
            }
            Button(onClick = {
                val p = plate.trim().uppercase()
                if (p.isEmpty()) {
                    error = "A rendszam mezot kotelezo kitolteni!"
                } else if (db.isParked(p)) {
                    error = "Ez az auto mar parkolva van!"
                } else {
                    db.insertCar(p, System.currentTimeMillis())
                    plate = ""
                    error = ""
                    refresh()
                }
            }) { Text("Behajtas") }
            Spacer(Modifier.height(8.dp))
            LazyColumn {
                items(active) { car ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(car.plate, style = MaterialTheme.typography.titleMedium)
                            Text("Erkezes: " + formatTime(car.arrivalTime))
                        }
                        Button(onClick = {
                            val now = System.currentTimeMillis()
                            val rate = prefs.getInt("rate", 600)
                            val fee = calcFee(car.arrivalTime, now, rate)
                            db.leave(car.id, now, fee)
                            refresh()
                            val i = Intent(context, ReceiptActivity::class.java)
                            i.putExtra("plate", car.plate)
                            i.putExtra("arrival", car.arrivalTime)
                            i.putExtra("departure", now)
                            i.putExtra("fee", fee)
                            context.startActivity(i)
                        }) { Text("Tavozas") }
                    }
                    HorizontalDivider()
                }
            }


        //-------------------------------------------------------ELOZMENYEK
        } else if (screen == "history") {
            Text("Elozmenyek", style = MaterialTheme.typography.titleLarge)
            LazyColumn {
                items(history) { car ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(car.plate, style = MaterialTheme.typography.titleMedium)
                            Text("Erkezes: " + formatTime(car.arrivalTime))
                            Text("Tavozas: " + formatTime(car.departureTime ?: 0L))
                            Text("Fizetve: " + (car.fee ?: 0) + " Ft")
                        }
                        Button(onClick = {
                            db.deleteHistory(car.id)
                            refresh()
                        }) { Text("Torles") }
                    }
                    HorizontalDivider()
                }
            }
        //-------------------------------------------------------BEALLITASOK
        } else {
            Text("Oradij beallitasa", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = rateText,
                onValueChange = { rateText = it },
                label = { Text("Oradij (ft)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (rateMsg != "") {
                Text(rateMsg)
            }
            Button(onClick = {
                val n = rateText.trim().toIntOrNull()
                if (n == null || n <= 0) {
                    rateMsg = "Csak pozitiv egesz szam addhato meg!"
                } else {
                    prefs.edit().putInt("rate", n).apply()
                    rateMsg = "Mentve: " + n + " Ft/ora"
                }
            }) { Text("Mentes") }
        }
    }
}