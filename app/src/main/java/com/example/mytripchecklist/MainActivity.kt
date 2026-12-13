
package com.example.mytripchecklist

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

data class TripItem(
    val name: String,
    val checked: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TripChecklistApp()
        }
    }
}

@Composable
fun TripChecklistApp() {
    val context = LocalContext.current

    val items = remember {
        mutableStateListOf<TripItem>().apply {
            addAll(loadItems(context))
        }
    }

    var newItem by remember { mutableStateOf("") }
    var showConfirmation by remember { mutableStateOf(false) }

    val checkedCount = items.count { it.checked }
    val uncheckedItems = items.filter { !it.checked }

    fun save() {
        val json = JSONArray()
        items.forEach {
            val obj = JSONObject()
            obj.put("name", it.name)
            obj.put("checked", it.checked)
            json.put(obj)
        }

        context.getSharedPreferences(
            "TripChecklist",
            android.content.Context.MODE_PRIVATE
        ).edit().putString("items", json.toString()).apply()
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "🧳 My Trip Checklist",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = "യാത്രയ്ക്ക് പോകുന്നതിന് മുമ്പ് എല്ലാം പരിശോധിക്കൂ!",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "My Things / എന്റെ സാധനങ്ങൾ",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "$checkedCount / ${items.size} Taken | എടുത്തു",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = {
                        if (items.isEmpty()) 0f
                        else checkedCount.toFloat() / items.size
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                items.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.checked,
                            onCheckedChange = { checked ->
                                items[index] = item.copy(checked = checked)
                                save()
                            }
                        )

                        Text(
                            text = item.name,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge
                        )

                        TextButton(
                            onClick = {
                                items.removeAt(index)
                                save()
                            }
                        ) {
                            Text("Delete / നീക്കം")
                        }
                    }

                    HorizontalDivider()
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Add New Item / പുതിയ സാധനം ചേർക്കുക",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = newItem,
                    onValueChange = { newItem = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Item name / സാധനത്തിന്റെ പേര്") },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val name = newItem.trim()
                        if (name.isNotEmpty()) {
                            items.add(TripItem(name))
                            newItem = ""
                            save()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Add Item / ചേർക്കുക")
                }

                Spacer(modifier = Modifier.height(25.dp))

                Button(
                    onClick = {
                        if (uncheckedItems.isNotEmpty()) {
                            showConfirmation = true
                        } else {
                            Toast.makeText(
                                context,
                                "All items checked! എല്ലാ സാധനങ്ങളും എടുത്തു!",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Finish Trip Checklist / പൂർത്തിയാക്കുക")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Your checklist is saved automatically.",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "നിങ്ങളുടെ Checklist സ്വയം Save ചെയ്യപ്പെടും.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    if (showConfirmation) {
        AlertDialog(
            onDismissRequest = { showConfirmation = false },
            title = {
                Text("Items Not Taken / എടുക്കാത്ത സാധനങ്ങൾ")
            },
            text = {
                Column {
                    Text(
                        "Are you sure you are not taking these items?"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("ഈ സാധനങ്ങൾ എടുക്കാതെയാണോ യാത്ര?")
                    Spacer(modifier = Modifier.height(12.dp))

                    uncheckedItems.forEach {
                        Text("• ${it.name}")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmation = false
                        Toast.makeText(
                            context,
                            "Trip checklist confirmed!",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                ) {
                    Text("Yes, Continue / അതെ")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showConfirmation = false }
                ) {
                    Text("Go Back / തിരികെ")
                }
            }
        )
    }
}

fun loadItems(context: android.content.Context): List<TripItem> {
    val saved = context.getSharedPreferences(
        "TripChecklist",
        android.content.Context.MODE_PRIVATE
    ).getString("items", null)

    if (saved == null) {
        return listOf(
            TripItem("Mobile Phone / മൊബൈൽ ഫോൺ"),
            TripItem("Charger / ചാർജർ"),
            TripItem("Wallet / പേഴ്സ്"),
            TripItem("Driving Licence / ഡ്രൈവിംഗ് ലൈസൻസ്"),
            TripItem("Power Bank / പവർ ബാങ്ക്"),
            TripItem("Clothes / വസ്ത്രങ്ങൾ"),
            TripItem("Toothbrush / ടൂത്ത് ബ്രഷ്"),
            TripItem("Headphones / ഹെഡ്ഫോൺ"),
            TripItem("Keys / താക്കോൽ"),
            TripItem("Medicines / മരുന്നുകൾ")
        )
    }

    return try {
        val array = JSONArray(saved)
        (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            TripItem(
                name = obj.getString("name"),
                checked = obj.getBoolean("checked")
            )
        }
    } catch (e: Exception) {
        emptyList()
    }
}
