package ru.romchilolchi.inouttraffkotlin.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.kotlinx.dataframe.DataFrame
import org.jetbrains.kotlinx.dataframe.api.convert
import org.jetbrains.kotlinx.dataframe.api.rename
import org.jetbrains.kotlinx.dataframe.api.toMap
import org.jetbrains.letsPlot.compose.PlotPanel
import org.jetbrains.letsPlot.geom.geomLine
import org.jetbrains.letsPlot.label.labs
import org.jetbrains.letsPlot.letsPlot
import org.jetbrains.letsPlot.scale.scaleColorManual
import ru.romchilolchi.inouttraffkotlin.datamodels.InOutTime

@Composable
fun InOutTraffGrafScreen(
    modifier: Modifier = Modifier,
    dataFrame: DataFrame<InOutTime>
) {
    val dfMb = dataFrame
        .convert("inb", "outb") { (it as Long).toDouble() / (1024 * 1024) }
        .rename("inb" to "inmb", "outb" to "outmb")
    val plot = letsPlot(dfMb.toMap()) { x = "timestamp" } +
            geomLine(
                color = "red"
            ) {
                y = "outmb"
            } +
            geomLine(
                color = "blue"
            ) {
                y = "inmb"
            } +
            scaleColorManual(
                name = "Traffic types",
                values = mapOf(
                    "Outgoing" to "red",
                    "Incoming" to "blue"
                ),
                breaks = listOf("Outgoing", "Incoming"),
                labels = listOf("Outgoing", "Incoming")
            ) +
            labs(
                title = "Traffic over time",
                x = "Timestamps",
                y = "Mb"
            )
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        PlotPanel(
            modifier = modifier.fillMaxSize(),
            figure = plot
        ) {}
        Column(
            modifier = Modifier
                .padding(top = 50.dp, start = 20.dp)
                .align(Alignment.TopStart)
                .background(MaterialTheme.colors.surface, RoundedCornerShape(20.dp))
                .border(Dp.Hairline, Color.Gray, RoundedCornerShape(20.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row {
                Box(
                    Modifier
                        .height(3.dp)
                        .width(5.dp)
                        .background(Color.Red, RoundedCornerShape(20))
                )
                Spacer(Modifier.size(3.dp))
                Text("Outgoing traffic")
            }
            Spacer(Modifier.size(5.dp))
            Row {
                Box(
                    Modifier
                        .height(3.dp)
                        .width(5.dp)
                        .background(Color.Blue, RoundedCornerShape(20))
                )
                Spacer(Modifier.size(3.dp))
                Text("Incoming traffic")
            }
        }
    }
}
