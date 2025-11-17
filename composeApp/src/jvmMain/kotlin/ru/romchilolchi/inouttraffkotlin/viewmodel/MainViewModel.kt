@file:OptIn(DelicateCoroutinesApi::class)

package ru.romchilolchi.inouttraffkotlin.viewmodel

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.kotlinx.dataframe.DataFrame
import org.jetbrains.kotlinx.dataframe.io.readDataFrame
import java.sql.Connection
import java.sql.DriverManager
import java.util.*
import javax.swing.JOptionPane

class MainViewModel {
    var job: Job? = null
    
    val dbHost = MutableStateFlow("")
    val dbUser = MutableStateFlow("")
    val dbPassword = MutableStateFlow("")
    val dbName = MutableStateFlow("")
    val sqlRequest = MutableStateFlow("")
    
    var connection: MutableStateFlow<Connection?> = MutableStateFlow(null)
    val dbParamsSQLResult: MutableStateFlow<DataFrame<*>?> = MutableStateFlow(null)
    
    val timeSchemaSQLResult: MutableStateFlow<DataFrame<*>?> = MutableStateFlow(null)
    val minDate = MutableStateFlow("")
    val maxDate = MutableStateFlow("")
    val dateFrom = MutableStateFlow("")
    val dateTo = MutableStateFlow("")
    val timeFrom = MutableStateFlow("")
    val timeTo = MutableStateFlow("")
    
    val httpChecked = MutableStateFlow(false)
    val dnsChecked = MutableStateFlow(false)
    val httpsChecked = MutableStateFlow(false)
    
    val deltaTime = MutableStateFlow("60")
    val limitForTable = MutableStateFlow("-1")
    
    fun connectToDb() {
        job?.cancel()
        
        job = GlobalScope.launch {
            try {
                connection.value = DriverManager.getConnection(
                    "jdbc:postgresql://${dbHost.value}:5432/${dbName.value}",
                    Properties().apply {
                        setProperty("user", dbUser.value)
                        setProperty("password", dbPassword.value)
                    })
            } catch (e: Exception) {
                connection.value = null
                JOptionPane.showMessageDialog(null, "Error! Check the logs!", "Error", JOptionPane.ERROR_MESSAGE)
                e.printStackTrace()
            }
        }
    }
    
    fun execSQL(sqlRequest: String, flowToWrite: MutableStateFlow<DataFrame<*>?>) {
        job?.cancel()
        
        job = GlobalScope.launch {
            try {
                if (connection.value != null) {
                    connection.value?.createStatement().use { st ->
                        st?.executeQuery(sqlRequest).use { rs ->
                            connection.value?.let { flowToWrite.value = rs?.readDataFrame(it) }
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "There is no database connection!", "Warning", JOptionPane.WARNING_MESSAGE)
                }
            } catch (e: Exception) {
                flowToWrite.value = null
                JOptionPane.showMessageDialog(null, "Error! Check the logs!", "Error", JOptionPane.ERROR_MESSAGE)
                e.printStackTrace()
            }
        }
    }
    
    fun getAndSetMinMaxDates() {
        job?.cancel()
        
        job = GlobalScope.launch {
            try {
                if (connection.value != null) {
                    connection.value?.createStatement().use { st ->
                        st?.executeQuery("SELECT MIN(ipcdate) FROM ipcaddump;").use { rs ->
                            connection.value?.let { minDate.value = rs?.readDataFrame(it)[0][0].toString() }
                        }
                    }
                    connection.value?.createStatement().use { st ->
                        st?.executeQuery("SELECT MAX(ipcdate) FROM ipcaddump;").use { rs ->
                            connection.value?.let { maxDate.value = rs?.readDataFrame(it)[0][0].toString() }
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "There is no database connection!", "Warning", JOptionPane.WARNING_MESSAGE)
                }
            } catch (e: Exception) {
                minDate.value = ""
                maxDate.value = ""
                JOptionPane.showMessageDialog(null, "Error! Check the logs!", "Error", JOptionPane.ERROR_MESSAGE)
                e.printStackTrace()
            }
        }
    }
}