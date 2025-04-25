package etf.ri.rma.newsfeedapp.screen

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CalendarLocale
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerFormatter
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import etf.ri.rma.newsfeedapp.data.FilterData
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@SuppressLint("RememberReturnType")
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(navController: NavController) {
    val previousEntry = navController.previousBackStackEntry!!
    val savedState = previousEntry.savedStateHandle

    var selectedCategory by rememberSaveable {
        mutableStateOf(savedState.get<String>("categoryFilter") ?: "Sve")
    }
    var selectedDate by rememberSaveable {
        mutableStateOf(savedState.get<String>("dateFilter") ?: "Nista")
    }

    val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
    val customFormatter = remember {
        object : DatePickerFormatter {
            private fun format(date: LocalDate?): String =
                date?.format(formatter).orEmpty()

            override fun formatDate(
                dateMillis: Long?,
                locale: CalendarLocale,
                forContentDescription: Boolean
            ): String {
                val date = dateMillis
                    ?.let { Instant.ofEpochMilli(it)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate() }
                return format(date)
            }

            override fun formatMonthYear(
                monthMillis: Long?,
                locale: CalendarLocale
            ): String? {
                val monthDate = monthMillis
                    ?.let { Instant.ofEpochMilli(it)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate() }
                return monthDate
                    ?.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
            }
        }
    }

    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var startMillis by rememberSaveable { mutableStateOf(savedState.get<Long?>("startDateMillis")) }
    var endMillis by rememberSaveable { mutableStateOf(savedState.get<Long?>("endDateMillis")) }
    val dateRangeState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = startMillis,
        initialSelectedEndDateMillis   = endMillis
    )
    val displayRange by remember {
        derivedStateOf {
            if (startMillis != null && endMillis != null) {
                val s = Instant.ofEpochMilli(startMillis!!).atZone(ZoneId.systemDefault()).toLocalDate().format(formatter)
                val e = Instant.ofEpochMilli(endMillis!!).atZone(ZoneId.systemDefault()).toLocalDate().format(formatter)
                "$s;$e"
            } else null
        }
    }

    var unwantedInput by rememberSaveable { mutableStateOf("") }
    val initialUnwanted: List<String> =
        savedState.get<ArrayList<String>>("unwantedList")
            ?: arrayListOf()
    val unwantedWords = rememberSaveable(
        saver = listSaver(
            save = { list -> list.toList() },
            restore = { restored -> mutableStateListOf<String>().apply { addAll(restored) } }
        )
    ) {
        mutableStateListOf<String>().apply { addAll(initialUnwanted) }
    }

    Scaffold (
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            Button(
                onClick = {
                    savedState["categoryFilter"] = selectedCategory
                    savedState["dateFilter"] = selectedDate
                    savedState["startDateMillis"] = startMillis
                    savedState["endDateMillis"] = endMillis
                    savedState["unwantedList"] = ArrayList(unwantedWords)
                    navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(25.dp)
                    .height(50.dp)
                    .testTag("filter_apply_button")
            ) {
                Text("Primijeni filtere", fontSize = 20.sp)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                FlowRow(
                    Modifier
                        .padding(16.dp, bottom = 4.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy((-5).dp)
                ) {
                    FilterData.categories.forEach { category ->
                        FilterChip(
                            selected = (selectedCategory == category),
                            onClick = {
                                selectedCategory =
                                    if (selectedCategory != category) category else "Sve"
                            },
                            label = { Text(category) },
                            modifier = Modifier.testTag(
                                FilterData.categoryTags[category] ?: "unknown_tag"
                            )
                        )
                    }
                }
            }
            item {
                Row(
                    Modifier
                        .padding(16.dp, top = 4.dp)
                        .fillMaxWidth()
                ) {
                    FilterChip(
                        selected = (selectedDate == "Mjesec"),
                        onClick = { selectedDate = if (selectedDate != "Mjesec") "Mjesec" else "Nista" },
                        label = { Text("U ovom mjesecu") },
                        modifier = Modifier.testTag("filter_chip_date_month")
                    )
                    Spacer(Modifier.width(8.dp))
                    FilterChip(
                        selected = (selectedDate == "Godina"),
                        onClick = { selectedDate = if (selectedDate != "Godina") "Godina" else "Nista" },
                        label = { Text("U ovoj godini") },
                        modifier = Modifier.testTag("filter_chip_date_year")
                    )
                }
            }
            item {
                Row(
                    Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayRange ?: "Odaberite opseg datuma",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("filter_daterange_display")
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IconButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier
                                .size(30.dp)
                                .testTag("filter_daterange_button")
                        ) {
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = null,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        TextButton(
                            onClick = {
                                startMillis = null
                                endMillis = null
                            }
                        ) {
                            Text("Očisti raspon")
                        }
                    }
                }
            }

            if (showDatePicker) {
                item {
                    DatePickerDialog(
                        onDismissRequest = { showDatePicker = false },
                        confirmButton = {
                            TextButton(onClick = {
                                showDatePicker = false
                                startMillis = dateRangeState.selectedStartDateMillis
                                endMillis = dateRangeState.selectedEndDateMillis
                            }) {
                                Text("OK")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDatePicker = false }) {
                                Text("Odustani")
                            }
                        }
                    ) {
                        DateRangePicker(
                            state = dateRangeState,
                            dateFormatter = customFormatter,
                            title = {
                                Text(
                                    text = "Odaberite period",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(16.dp)
                                )
                            },
                            headline = {
                                if (dateRangeState.displayMode == DisplayMode.Input) {
                                    Row(Modifier.padding(16.dp)) {
                                        OutlinedTextField(
                                            value = dateRangeState.selectedStartDateMillis
                                                ?.let {
                                                    Instant.ofEpochMilli(it)
                                                        .atZone(ZoneId.systemDefault())
                                                        .toLocalDate()
                                                        .format(formatter)
                                                }.orEmpty(),
                                            onValueChange = {},
                                            placeholder = { Text("Početni datum") },
                                            modifier = Modifier.weight(1f),
                                            readOnly = true
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        OutlinedTextField(
                                            value = dateRangeState.selectedEndDateMillis
                                                ?.let {
                                                    Instant.ofEpochMilli(it)
                                                        .atZone(ZoneId.systemDefault())
                                                        .toLocalDate()
                                                        .format(formatter)
                                                }.orEmpty(),
                                            onValueChange = {},
                                            placeholder = { Text("Krajnji datum") },
                                            modifier = Modifier.weight(1f),
                                            readOnly = true
                                        )
                                    }
                                } else {
                                    val startText = dateRangeState.selectedStartDateMillis
                                        ?.let {
                                            Instant.ofEpochMilli(it)
                                                .atZone(ZoneId.systemDefault())
                                                .toLocalDate()
                                                .format(formatter)
                                        } ?: "--"
                                    val endText = dateRangeState.selectedEndDateMillis
                                        ?.let {
                                            Instant.ofEpochMilli(it)
                                                .atZone(ZoneId.systemDefault())
                                                .toLocalDate()
                                                .format(formatter)
                                        } ?: "--"

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(startText, style = MaterialTheme.typography.titleLarge)
                                        Spacer(Modifier.width(8.dp))
                                        Text(";", style = MaterialTheme.typography.titleLarge)
                                        Spacer(Modifier.width(8.dp))
                                        Text(endText, style = MaterialTheme.typography.titleLarge)
                                    }
                                }
                            },
                            showModeToggle = true,
                            colors = DatePickerDefaults.colors()
                        )
                    }
                }
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(25.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = unwantedInput,
                            onValueChange = { unwantedInput = it },
                            label = { Text("Nepoželjna riječ") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("filter_unwanted_input"),
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                val word = unwantedInput.trim()
                                if (word.isNotEmpty() &&
                                    unwantedWords.none { it.equals(word, ignoreCase = true) }
                                ) {
                                    unwantedWords.add(0, word)
                                }
                                unwantedInput = ""
                            },
                            modifier = Modifier
                                .testTag("filter_unwanted_add_button")
                                .padding(0.dp, 7.dp, 10.dp),
                        ) {
                            Text("Dodaj")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier
                            .height(250.dp)
                            .padding(horizontal = 16.dp)
                            .testTag("filter_unwanted_list"),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (unwantedWords.isEmpty()) {
                            item { Text("Nema nepoželjnih riječi", style = MaterialTheme.typography.bodySmall) }
                        } else {
                            items(unwantedWords) { word ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment     = Alignment.CenterVertically
                                ) {
                                    Text(word, style = MaterialTheme.typography.bodyMedium)
                                    IconButton(onClick = { unwantedWords.remove(word) }) {
                                        Icon(Icons.Default.Close, contentDescription = "Ukloni \"$word\"")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

