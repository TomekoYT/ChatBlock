package tomeko.chatblock.config

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Visualizer
import org.polyfrost.oneconfig.api.config.v1.annotations.Option

@Option(display = StringListVisualizer::class)
@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
@MustBeDocumented
annotation class StringList(
    val title: String = "",
    val description: String = "",
    val category: String = "General",
    val subcategory: String = "General"
)

class StringListVisualizer : Visualizer {
    val wordsToBlockSendingID = "wordsToBlockSendingStringList"

    @Composable
    override fun visualize(prop: Property<*>) {
        val delimiter = if (prop.id == wordsToBlockSendingID) " " else "\n"
        val rawValue = prop.get()

        val initialList = remember(rawValue) {
            when (rawValue) {
                is String -> rawValue.split(delimiter).filter { it.isNotBlank() }
                is Array<*> -> rawValue.mapNotNull { it?.toString() }
                is List<*> -> rawValue.mapNotNull { it?.toString() }
                else -> emptyList()
            }
        }

        var items by remember { mutableStateOf(initialList) }
        var newItemText by remember { mutableStateOf("") }

        var editingIndex by remember { mutableStateOf<Int?>(null) }
        var editingText by remember { mutableStateOf("") }

        LaunchedEffect(initialList) {
            items = initialList
        }

        fun updateProperty(newItems: List<String>) {
            items = newItems
            val joinedString = newItems.joinToString(delimiter)

            @Suppress("UNCHECKED_CAST")
            (prop as Property<Any>).set(joinedString)

            ChatBlockConfig.save()
        }

        fun moveItem(index: Int, offset: Int) {
            val targetIndex = index + offset
            if (index !in items.indices || targetIndex !in items.indices) return

            val newList = items.toMutableList()
            val moved = newList.removeAt(index)
            newList.add(targetIndex, moved)
            updateProperty(newList)

            editingIndex = when (editingIndex) {
                index -> targetIndex
                targetIndex -> index
                else -> editingIndex
            }
        }

        fun sortAlphabetically() {
            val newList = items.sortedBy { it.lowercase() }
            updateProperty(newList)
            editingIndex = null
        }

        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Button(
                    onClick = { sortAlphabetically() },
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF607D8B))
                ) {
                    Text("Sort A-Z", color = Color.White)
                }
            }

            items.withIndex().forEach { [index, item] ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    if (editingIndex == index) {
                        Button(
                            onClick = {
                                if (editingText.isNotBlank()) {
                                    val newList = items.toMutableList()
                                    newList[index] = editingText
                                    updateProperty(newList)
                                }
                                editingIndex = null
                            },
                            colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF2E7D32)),
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Text("✓", color = Color.White)
                        }

                        Button(
                            onClick = { editingIndex = null },
                            colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF757575)),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text("X", color = Color.White)
                        }

                        OutlinedTextField(
                            value = editingText,
                            onValueChange = { editingText = it },
                            singleLine = true,
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                textColor = Color.White,
                                cursorColor = Color.White,
                                focusedBorderColor = Color.LightGray,
                                unfocusedBorderColor = Color.DarkGray
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Button(
                            onClick = { moveItem(index, -1) },
                            enabled = index > 0,
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = Color(0xFF607D8B),
                                disabledBackgroundColor = Color(0xFF37474F),
                                contentColor = Color.White,
                                disabledContentColor = Color.White.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Text("↑")
                        }

                        Button(
                            onClick = { moveItem(index, 1) },
                            enabled = index < items.size - 1,
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = Color(0xFF607D8B),
                                disabledBackgroundColor = Color(0xFF37474F),
                                contentColor = Color.White,
                                disabledContentColor = Color.White.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text("↓")
                        }

                        Button(
                            onClick = {
                                updateProperty(items - item)
                                if (editingIndex == index) editingIndex = null
                            },
                            colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFD32F2F)),
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Text("-", color = Color.White)
                        }

                        Button(
                            onClick = {
                                editingIndex = index
                                editingText = item
                            },
                            colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF1976D2)),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text("✏", color = Color.White)
                        }

                        Text(
                            text = item,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Button(
                    onClick = {
                        if (newItemText.isNotBlank() && !items.contains(newItemText)) {
                            updateProperty(items + newItemText)
                            newItemText = ""
                        }
                    },
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Text("+", color = Color.White)
                }

                val placeHolderText =
                    "Type to add new " + (if (prop.id == wordsToBlockSendingID) "word" else "message") + "..."
                OutlinedTextField(
                    value = newItemText,
                    onValueChange = { newItemText = it },
                    placeholder = { Text(placeHolderText, color = Color.Gray) },
                    singleLine = true,
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        textColor = Color.White,
                        cursorColor = Color.White,
                        focusedBorderColor = Color.LightGray,
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}