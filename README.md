\# Bus Pass Management System



A console-based Bus Pass Management System built using Java and MySQL.



\## Features

\- Issue new bus passes

\- View all passes

\- Search passes by ID

\- Update pass details

\- Cancel passes

\- Load sample records



\## Technologies

\- Java

\- MySQL

\- JDBC

\- MySQL Connector/J



\## Requirements

\- Java JDK

\- MySQL Server

\- MySQL JDBC Driver



\## Configuration

Set the following environment variables in PowerShell using your own MySQL credentials:



```powershell

$env:BUSPASS\_DB\_USER="root"

$env:BUSPASS\_DB\_PASSWORD="your\_mysql\_password"

```



\## Compile and Run



```powershell

javac -cp "lib/\*" -d out src/BusPassManagement.java

java -cp "out;lib/\*" BusPassManagement

```



\## Purpose

A student project demonstrating Java, JDBC connectivity, database operations, and CRUD functionality.



