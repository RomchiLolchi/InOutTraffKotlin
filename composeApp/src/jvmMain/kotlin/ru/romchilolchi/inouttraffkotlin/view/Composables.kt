package ru.romchilolchi.inouttraffkotlin.view

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.Button
import androidx.compose.material.Checkbox
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.getSelectedDate
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zakgof.Table
import kotlinx.coroutines.flow.MutableStateFlow
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.jetbrains.kotlinx.dataframe.DataFrame
import org.jetbrains.kotlinx.dataframe.api.getColumn
import org.koin.compose.koinInject
import ru.romchilolchi.inouttraffkotlin.datamodels.InOutTime
import ru.romchilolchi.inouttraffkotlin.viewmodel.MainViewModel
import java.time.LocalDate

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val startDestination = MainDestinations.DBParams
    var selectedDestination by rememberSaveable { mutableIntStateOf(startDestination.ordinal) }
    
    val viewModel = koinInject<MainViewModel>()
    
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .padding(contentPadding)
        ) {
            PrimaryTabRow(
                modifier = Modifier
                    .fillMaxWidth(),
                selectedTabIndex = selectedDestination
            ) {
                MainDestinations.entries.forEachIndexed { index, destination ->
                    Tab(
                        selected = selectedDestination == index,
                        onClick = {
                            navController.navigate(route = destination.name)
                            selectedDestination = index
                        },
                        text = {
                            startDestination
                            Text(
                                text = destination.name,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
            NavHost(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                navController = navController,
                startDestination = startDestination.name,
            ) {
                composable(route = MainDestinations.DBParams.name) {
                    DBParamsScreen()
                }
                composable(route = MainDestinations.TimeSchema.name) {
                    TimeSchemaScreen()
                }
                composable(route = MainDestinations.InOutTraffGraf.name) {
                    viewModel.timeSchemaSQLResult.collectAsState().value?.let { InOutTraffGrafScreen(dataFrame = it as DataFrame<InOutTime>) }
                }
            }
        }
    }
}

@Composable
fun HorizontalTextAndTextField(
    modifier: Modifier = Modifier,
    label: String,
    textValue: String,
    onTextValueChange: (String) -> Unit,
    hide: Boolean = false,
    isReadOnly: Boolean = false,
    endIcon: Painter? = null,
    onEndIconClick: () -> Unit = { },
    textSizeWeight: Float? = 0.15f,
    trailingText: String? = null
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier
                .then(if (textSizeWeight != null) Modifier.weight(textSizeWeight) else Modifier),
            text = label,
            textAlign = TextAlign.End
        )
        Spacer(Modifier.size(8.dp))
        BasicTextField(
            modifier = Modifier.fillMaxWidth().weight(1f),
            value = textValue,
            onValueChange = onTextValueChange,
            singleLine = true,
            readOnly = isReadOnly,
            visualTransformation = if (hide) PasswordVisualTransformation() else VisualTransformation.None
        ) { innerTextField ->
            Box(
                modifier = Modifier
                    .border(Dp.Hairline, MaterialTheme.colors.onBackground, MaterialTheme.shapes.medium)
                    .padding(8.dp)
            ) {
                innerTextField()
                trailingText?.let {
                    Text(text = it, modifier = Modifier.align(Alignment.CenterEnd))
                }
                endIcon?.let {
                    Icon(
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 4.dp)
                            .clickable(onClick = onEndIconClick), painter = it, contentDescription = null
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun HorizontalTextAndTextFieldPreview() {
    HorizontalTextAndTextField(label = "host:", textValue = "192.168.7.64", onTextValueChange = {})
}

@Composable
fun SQLResultsTable(modifier: Modifier = Modifier, sqlResult: DataFrame<*>?) {
    if (sqlResult != null) {
        val stateVertical = rememberScrollState(0)
        val stateHorizontal = rememberScrollState(0)
        
        Box(modifier) {
            Table(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(state = stateVertical)
                    .horizontalScroll(state = stateHorizontal),
            ) {
                Row {
                    val columns = listOf("") + sqlResult.columnNames()
                    for (columnName in columns) {
                        Text(
                            modifier = Modifier
                                .border(Dp.Hairline, MaterialTheme.colors.onBackground)
                                .padding(8.dp),
                            text = columnName
                        )
                    }
                }
                for (rowIndex in 0 until sqlResult.rowsCount()) {
                    Row {
                        Text(
                            text = rowIndex.toString()
                        )
                        for (column in sqlResult.columnNames()) {
                            Text(sqlResult.getColumn(column)[rowIndex].toString())
                        }
                    }
                }
            }
            VerticalScrollbar(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(),
                adapter = rememberScrollbarAdapter(stateVertical)
            )
            HorizontalScrollbar(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(),
                adapter = rememberScrollbarAdapter(stateHorizontal)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateSelector(
    visible: Boolean,
    onVisibleChange: (Boolean) -> Unit,
    dateFlow: MutableStateFlow<String>,
    initial: String
) {
    val datePickerState = rememberDatePickerState(
        initialDisplayMode = DisplayMode.Input,
        initialSelectedDate = if (dateFlow.value.isBlank()) if (initial.isNotBlank()) LocalDate.parse(initial) else null else LocalDate.parse(
            dateFlow.value
        )
    )
    
    if (visible) {
        Dialog(
            onDismissRequest = { onVisibleChange(false) }
        ) {
            Column {
                DatePicker(
                    state = datePickerState,
                )
                Button(
                    modifier = Modifier.align(Alignment.End),
                    onClick = {
                        dateFlow.value = datePickerState.getSelectedDate().toString()
                        onVisibleChange(false)
                    }) {
                    Text("Select", color = MaterialTheme.colors.onPrimary)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeSelector(
    visible: Boolean,
    onVisibleChange: (Boolean) -> Unit,
    timeFlow: MutableStateFlow<String>
) {
    val timePickerState = rememberTimePickerState(
        is24Hour = true
    )
    
    if (visible) {
        Dialog(
            onDismissRequest = { onVisibleChange(false) }
        ) {
            Column {
                Surface(
                    modifier = Modifier.clip(MaterialTheme.shapes.medium)
                ) {
                    TimePicker(
                        modifier = Modifier.padding(15.dp),
                        state = timePickerState,
                        colors = TimePickerDefaults.colors()
                    )
                }
                Button(
                    modifier = Modifier.align(Alignment.End),
                    onClick = {
                        timeFlow.value = "${timePickerState.hour}:${timePickerState.minute}:00"
                        onVisibleChange(false)
                    }) {
                    Text("Select", color = MaterialTheme.colors.onPrimary)
                }
            }
        }
    }
}

@Composable
fun CheckboxWithText(
    modifier: Modifier = Modifier,
    isSelected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    text: String
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            modifier = Modifier.padding(end = 4.dp),
            checked = isSelected,
            onCheckedChange = onSelectedChange,
        )
        Text(text = text)
    }
}