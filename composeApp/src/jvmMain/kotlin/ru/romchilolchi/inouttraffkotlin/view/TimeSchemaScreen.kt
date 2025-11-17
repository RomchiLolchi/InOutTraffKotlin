package ru.romchilolchi.inouttraffkotlin.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import inouttraffkotlin.composeapp.generated.resources.Res
import inouttraffkotlin.composeapp.generated.resources.edit_alarm
import inouttraffkotlin.composeapp.generated.resources.edit_cal
import kotlinx.coroutines.flow.MutableStateFlow
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.kotlinx.dataframe.api.take
import org.koin.compose.koinInject
import ru.romchilolchi.inouttraffkotlin.viewmodel.MainViewModel

@Composable
fun TimeSchemaScreen(
    modifier: Modifier = Modifier
) {
    val datePickerVisibility = remember { mutableStateOf(false) }
    val timePickerVisibility = remember { mutableStateOf(false) }
    val dateFlow = remember { mutableStateOf<MutableStateFlow<String>?>(null) }
    val timeFlow = remember { mutableStateOf<MutableStateFlow<String>?>(null) }
    val viewModel = koinInject<MainViewModel>()
    
    dateFlow.value?.let {
        DateSelector(
            visible = datePickerVisibility.value,
            onVisibleChange = { it1 ->
                datePickerVisibility.value = it1
            },
            dateFlow = it,
            initial = viewModel.minDate.value
        )
    }
    timeFlow.value?.let {
        TimeSelector(
            visible = timePickerVisibility.value,
            onVisibleChange = { it1 ->
                timePickerVisibility.value = it1
            },
            timeFlow = it
        )
    }
    
    Column(modifier) {
        Row(
            modifier = Modifier.weight(1f)
                .fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("TimeDate DB Features")
                        }
                    }
                )
                Column {
                    HorizontalTextAndTextField(
                        label = "Min Date:",
                        textValue = viewModel.minDate.collectAsState().value,
                        onTextValueChange = {},
                        isReadOnly = true,
                        textSizeWeight = 0.3f
                    )
                    Spacer(Modifier.size(6.dp))
                    HorizontalTextAndTextField(
                        label = "Max Date:",
                        textValue = viewModel.maxDate.collectAsState().value,
                        onTextValueChange = {},
                        isReadOnly = true,
                        textSizeWeight = 0.3f
                    )
                }
                OutlinedButton(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    onClick = { viewModel.getAndSetMinMaxDates() }
                ) {
                    Text("GetMaxMin", color = MaterialTheme.colors.primary)
                }
            }
            Column(
                modifier = Modifier.weight(3f).fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("Define values:")
                        }
                    }
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        HorizontalTextAndTextField(
                            label = "DateFrom",
                            textValue = viewModel.dateFrom.collectAsState().value,
                            onTextValueChange = {},
                            isReadOnly = true,
                            textSizeWeight = 0.3f,
                            endIcon = painterResource(Res.drawable.edit_cal),
                            onEndIconClick = {
                                dateFlow.value = viewModel.dateFrom
                                datePickerVisibility.value = true
                            }
                        )
                        Spacer(Modifier.size(6.dp))
                        HorizontalTextAndTextField(
                            label = "DateTo",
                            textValue = viewModel.dateTo.collectAsState().value,
                            onTextValueChange = {},
                            isReadOnly = true,
                            textSizeWeight = 0.3f,
                            endIcon = painterResource(Res.drawable.edit_cal),
                            onEndIconClick = {
                                dateFlow.value = viewModel.dateTo
                                datePickerVisibility.value = true
                            }
                        )
                        Spacer(Modifier.size(6.dp))
                        HorizontalTextAndTextField(
                            label = "Limit for table",
                            textValue = viewModel.limitForTable.collectAsState().value.toString(),
                            onTextValueChange = {
                                viewModel.limitForTable.value = it.filter { it1 -> it1.isDigit() || it1 == '-' }
                            },
                            textSizeWeight = null,
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        HorizontalTextAndTextField(
                            label = "TimeFrom",
                            textValue = viewModel.timeFrom.collectAsState().value,
                            onTextValueChange = {},
                            isReadOnly = true,
                            textSizeWeight = 0.3f,
                            endIcon = painterResource(Res.drawable.edit_alarm),
                            onEndIconClick = {
                                timeFlow.value = viewModel.timeFrom
                                timePickerVisibility.value = true
                            }
                        )
                        Spacer(Modifier.size(6.dp))
                        HorizontalTextAndTextField(
                            label = "TimeTo",
                            textValue = viewModel.timeTo.collectAsState().value,
                            onTextValueChange = {},
                            isReadOnly = true,
                            textSizeWeight = 0.3f,
                            endIcon = painterResource(Res.drawable.edit_alarm),
                            onEndIconClick = {
                                timeFlow.value = viewModel.timeTo
                                timePickerVisibility.value = true
                            }
                        )
                        Spacer(Modifier.size(6.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            HorizontalTextAndTextField(
                                label = "DeltaTime",
                                textValue = viewModel.deltaTime.collectAsState().value,
                                onTextValueChange = { viewModel.deltaTime.value = it.filter { it1 -> it1.isDigit() } },
                                trailingText = "min.",
                                textSizeWeight = 0.3f
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(modifier = Modifier.padding(bottom = 2.dp), text = "Protocols")
                            CheckboxWithText(
                                isSelected = viewModel.httpChecked.collectAsState().value,
                                onSelectedChange = {
                                    viewModel.httpChecked.value = it
                                    viewModel.httpsChecked.value = false
                                    viewModel.dnsChecked.value = false
                                },
                                text = "HTTP"
                            )
                            CheckboxWithText(
                                isSelected = viewModel.httpsChecked.collectAsState().value,
                                onSelectedChange = {
                                    viewModel.httpChecked.value = false
                                    viewModel.httpsChecked.value = it
                                    viewModel.dnsChecked.value = false
                                },
                                text = "HTTPS"
                            )
                            CheckboxWithText(
                                isSelected = viewModel.dnsChecked.collectAsState().value,
                                onSelectedChange = {
                                    viewModel.httpChecked.value = false
                                    viewModel.httpsChecked.value = false
                                    viewModel.dnsChecked.value = it
                                },
                                text = "DNS"
                            )
                        }
                    }
                }
                Button(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    onClick = {
                        viewModel.execSQL(
                            "WITH params AS (\n" +
                                    "    SELECT\n" +
                                    "        DATE '${viewModel.dateFrom.value}' AS date_from,\n" +
                                    "        DATE '${viewModel.dateTo.value}' AS date_to,\n" +
                                    "        TIME '${viewModel.timeFrom.value.dropLast(3)}' AS time_from,\n" +
                                    "        TIME '${viewModel.timeTo.value.dropLast(3)}' AS time_to,\n" +
                                    "        ${viewModel.deltaTime.value} AS delta_minutes,\n" +
                                    "        '${
                                        if (viewModel.httpChecked.value) "80"
                                        else if (viewModel.httpsChecked.value) "443"
                                        else if (viewModel.dnsChecked.value) "53"
                                        else "6"
                                    }' AS proto_code\n" +
                                    "),\n" +
                                    "\n" +
                                    "days AS (\n" +
                                    "    SELECT generate_series(\n" +
                                    "        (SELECT date_from FROM params),\n" +
                                    "        (SELECT date_to FROM params),\n" +
                                    "        interval '1 day'\n" +
                                    "    )::date AS day\n" +
                                    "),\n" +
                                    "\n" +
                                    "intervals AS (\n" +
                                    "    SELECT\n" +
                                    "        day,\n" +
                                    "        generate_series(\n" +
                                    "            day + (SELECT time_from FROM params),\n" +
                                    "            day + (SELECT time_to FROM params)\n" +
                                    "                - (SELECT delta_minutes FROM params) * interval '1 minute',\n" +
                                    "            (SELECT delta_minutes FROM params) * interval '1 minute'\n" +
                                    "        ) AS ts_start\n" +
                                    "    FROM days\n" +
                                    "),\n" +
                                    "\n" +
                                    "intervals2 AS (\n" +
                                    "    SELECT\n" +
                                    "        ts_start,\n" +
                                    "        ts_start + (SELECT delta_minutes FROM params) * interval '1 minute' AS ts_end\n" +
                                    "    FROM intervals\n" +
                                    "),\n" +
                                    "\n" +
                                    "src AS (\n" +
                                    "    SELECT\n" +
                                    "        *,\n" +
                                    "        (ipcdate::timestamp + ipctime::time) AS ts\n" +
                                    "    FROM ipcaddump\n" +
                                    "),\n" +
                                    "\n" +
                                    "traffic AS (\n" +
                                    "    SELECT\n" +
                                    "        i.ts_start,\n" +
                                    "        i.ts_end,\n" +
                                    "        SUM(CASE WHEN s.sourceip LIKE '172.%' THEN s.bytes ELSE 0 END) AS outb,\n" +
                                    "        SUM(CASE WHEN s.destip LIKE '172.%' THEN s.bytes ELSE 0 END) AS inb\n" +
                                    "    FROM intervals2 i\n" +
                                    "    LEFT JOIN src s\n" +
                                    "        ON s.ts >= i.ts_start\n" +
                                    "       AND s.ts < i.ts_end\n" +
                                    "       AND s.sourceport = (SELECT proto_code FROM params)\n" +
                                    "    GROUP BY i.ts_start, i.ts_end\n" +
                                    ")\n" +
                                    "\n" +
                                    "SELECT\n" +
                                    "    ts_start AS timestamp,\n" +
                                    "    outb,\n" +
                                    "    inb\n" +
                                    "FROM traffic\n" +
                                    "ORDER BY ts_start;",
                            viewModel.timeSchemaSQLResult
                        )
                    }
                ) {
                    Text(
                        text = "Plot graph",
                        color = MaterialTheme.colors.onPrimary
                    )
                }
            }
        }
        Column(
            modifier = Modifier.weight(2f)
                .fillMaxSize()
        ) {
            Text(
                modifier = Modifier.align(Alignment.Start).padding(top = 10.dp), text =
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append("Created Time Map:")
                        }
                    }
            )
            SQLResultsTable(
                sqlResult =
                    viewModel.timeSchemaSQLResult.collectAsState().value?.let {
                        if (viewModel.limitForTable.collectAsState().value.toInt() != -1) return@let it.take(viewModel.limitForTable.collectAsState().value.toInt())
                        it
                    }
            )
        }
    }
}