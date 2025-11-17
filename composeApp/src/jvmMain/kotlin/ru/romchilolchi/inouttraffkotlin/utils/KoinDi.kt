package ru.romchilolchi.inouttraffkotlin.utils

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ru.romchilolchi.inouttraffkotlin.viewmodel.MainViewModel

val mainModule = module {
    singleOf(::MainViewModel)
}