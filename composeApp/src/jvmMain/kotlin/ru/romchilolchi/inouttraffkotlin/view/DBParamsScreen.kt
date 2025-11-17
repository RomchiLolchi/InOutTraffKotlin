package ru.romchilolchi.inouttraffkotlin.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject
import ru.romchilolchi.inouttraffkotlin.viewmodel.MainViewModel

@Composable
fun DBParamsScreen(
    modifier: Modifier = Modifier
) {
    val viewModel = koinInject<MainViewModel>()
    
    Column {
        Row(
            modifier = modifier.weight(weight = 1f)
        ) {
            Column(
                modifier = Modifier.weight(weight = 1f)
            ) {
                Row {
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                append("Connection properties:")
                            }
                        }
                    )
                    Spacer(Modifier.weight(1f))
                    Row {
                        val connection = viewModel.connection.collectAsState()
                        Text(buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                append("Status: ")
                            }
                            append(if (connection.value == null) "Disconnected" else "Connected")
                        })
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .padding(start = 4.dp)
                                .size(6.dp)
                                .background(
                                    color = if (connection.value == null) Color.Red else Color.Green,
                                    shape = CircleShape
                                )
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(weight = 1f),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    HorizontalTextAndTextField(
                        label = "host:",
                        textValue = viewModel.dbHost.collectAsState().value,
                        onTextValueChange = { viewModel.dbHost.value = it })
                    HorizontalTextAndTextField(
                        label = "user:",
                        textValue = viewModel.dbUser.collectAsState().value,
                        onTextValueChange = { viewModel.dbUser.value = it })
                    HorizontalTextAndTextField(
                        label = "pass:",
                        textValue = viewModel.dbPassword.collectAsState().value,
                        onTextValueChange = { viewModel.dbPassword.value = it },
                        hide = true
                    )
                    HorizontalTextAndTextField(
                        label = "DB:",
                        textValue = viewModel.dbName.collectAsState().value,
                        onTextValueChange = { viewModel.dbName.value = it })
                }
                Button(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 4.dp),
                    onClick = { viewModel.connectToDb() }
                ) {
                    Text("Connect", color = MaterialTheme.colors.onPrimary)
                }
            }
            Spacer(Modifier.size(16.dp))
            Column(
                modifier = Modifier.weight(weight = 1f)
            ) {
                Text(buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("SQL Query:")
                    }
                })
                BasicTextField(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    value = viewModel.sqlRequest.collectAsState().value,
                    onValueChange = { viewModel.sqlRequest.value = it }
                ) { innerTextField ->
                    Box(
                        modifier = Modifier
                            .border(
                                Dp.Hairline,
                                MaterialTheme.colors.onBackground,
                                MaterialTheme.shapes.medium
                            )
                            .padding(8.dp)
                    ) {
                        innerTextField()
                    }
                }
                OutlinedButton(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 4.dp),
                    onClick = {
                        viewModel.execSQL(viewModel.sqlRequest.value, viewModel.dbParamsSQLResult)
                    }
                ) {
                    Text("ExecSQL", color = MaterialTheme.colors.primary)
                }
            }
        }
        Column(modifier = Modifier.weight(weight = 1f).fillMaxSize()) {
            Text(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 5.dp),
                text =
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append("SQL Query Results:")
                        }
                    },
                textAlign = TextAlign.Center
            )
            SQLResultsTable(sqlResult = viewModel.dbParamsSQLResult.collectAsState().value)
        }
    }
}