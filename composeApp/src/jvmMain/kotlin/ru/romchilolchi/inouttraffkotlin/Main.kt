package ru.romchilolchi.inouttraffkotlin

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.koin.core.context.startKoin
import ru.romchilolchi.inouttraffkotlin.utils.mainModule
import ru.romchilolchi.inouttraffkotlin.view.MainScreen

fun main() = application {
    startKoin {
        modules(mainModule)
    }
    
    Window(
        onCloseRequest = ::exitApplication,
        title = "InOutTraff Kotlin",
    ) {
        MainScreen()
    }
}