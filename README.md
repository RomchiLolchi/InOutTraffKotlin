# InOutTraff Kotlin - Traffic database inspector (DB Lab №7)

<p align="center">
    <img alt="Project logo" height="200" src="/icons/linuxicon.png" width="200"/>
</p>

## ⚠ DISCLAIMER

This is a study project that was done in a very short time. The code quality and architecture of the project may be VERY
poor, so please be understanding.

## About project

- This project is a re-imagining of the original "ItOutTraff" program, which was originally written in Pascal.
- Project is [licensed](LICENSE.txt) under GNU GPL ver. 3 licence

### Screenshots

As can be seen from the screenshots, the project closely follows the program interface from the lab manual (and its
functionality), while using Material Guidelines.
![DBParams screen](/screenshots/Screenshot%201.png)
![Date selector in TimeSchema screen](/screenshots/Screenshot%202.png)
![TimeSchema screen](/screenshots/Screenshot%203.png)
![InOutTraffGraf - Plot example](/screenshots/Screenshot%204.png)

### Functionality

This program can:

1. Connect to PostgreSQL database (**ONLY TO PORT 5432**) and execute SQL queries
1. Work with table `ipcaddump` in order to analyze traffic
1. Draw a plot of incoming and outgoing traffic with compliance to selected parameters (date, time and protocol)

### Structure and tech stack

Program is fully written on **Kotlin** with usage of **Kotlin Multiplatform** (only uses `jvm` module - for desktop)
and it utilizes following **libraries**:

- **Compose Multiplatform** (& other standard Compose libs): for GUI
- **Kotlin Coroutines**: for concurrency
- **Koin**: for dependency injection
- **JDBC**: for database connectivity
- **[Zakgof's Compose Tables](https://github.com/zakgof/compose-table)**: for rendering tables in compose in an easy way
- **JetBrains Lets-Plot** (incl. Compose support lib): for plotting graphs
- **Kotlin Data Frames**: for easy data retrieving and manipulation 