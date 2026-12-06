package com.example.quizmaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class SavedAddress(
    val title: String,
    val address: String,
    val isDefault: Boolean = false
)

@Composable
fun AddressesScreen(
    onBack: () -> Unit
) {
    var addresses by remember {
        mutableStateOf(
            listOf(
                SavedAddress(
                    title = "Home",
                    address = "My home address",
                    isDefault = true
                )
            )
        )
    }

    var showDialog by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableIntStateOf(-1) }
    var addressTitle by remember { mutableStateOf("") }
    var addressDetails by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("Back")
            }

            Text(
                text = "Saved Addresses",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                editingIndex = -1
                addressTitle = ""
                addressDetails = ""
                showDialog = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Add New Address")
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (addresses.isEmpty()) {
            Text(
                text = "No saved addresses yet.",
                color = MaterialTheme.colorScheme.onBackground
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(addresses) { index, address ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = address.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = address.address,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (address.isDefault) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Default Address",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextButton(
                                    onClick = {
                                        editingIndex = index
                                        addressTitle = address.title
                                        addressDetails = address.address
                                        showDialog = true
                                    }
                                ) {
                                    Text("Edit")
                                }

                                TextButton(
                                    onClick = {
                                        addresses = addresses.filterIndexed {
                                                i, _ -> i != index
                                        }
                                    }
                                ) {
                                    Text("Delete")
                                }

                                TextButton(
                                    onClick = {
                                        addresses = addresses.mapIndexed {
                                                i, item ->
                                            item.copy(isDefault = i == index)
                                        }
                                    }
                                ) {
                                    Text("Set Default")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Text(
                    if (editingIndex == -1) {
                        "Add Address"
                    } else {
                        "Edit Address"
                    }
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = addressTitle,
                        onValueChange = { addressTitle = it },
                        label = { Text("Address Title") }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = addressDetails,
                        onValueChange = { addressDetails = it },
                        label = { Text("Full Address") }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (
                            addressTitle.isNotBlank() &&
                            addressDetails.isNotBlank()
                        ) {
                            val newAddress = SavedAddress(
                                title = addressTitle,
                                address = addressDetails,
                                isDefault = if (editingIndex == -1) {
                                    addresses.isEmpty()
                                } else {
                                    addresses[editingIndex].isDefault
                                }
                            )

                            addresses = if (editingIndex == -1) {
                                addresses + newAddress
                            } else {
                                addresses.mapIndexed { i, item ->
                                    if (i == editingIndex) newAddress else item
                                }
                            }

                            showDialog = false
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}