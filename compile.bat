@echo off
REM ============================================================
REM compile.bat  —  Build and run Vehicle Rental Management System
REM
REM PREREQUISITES:
REM   1. JDK 11+ on PATH
REM   2. Place these JARs in the lib\ folder:
REM        flatlaf-x.x.x.jar          (from https://www.formdev.com/flatlaf/)
REM        mysql-connector-j-x.x.x.jar (from https://dev.mysql.com/downloads/connector/j/)
REM   3. Fill in db.properties with your MySQL credentials
REM   4. Run schema.sql in MySQL first
REM ============================================================

setlocal

REM --- Locate JARs dynamically so version numbers in filenames don't matter ---
set FLATLAF=
set MYSQL_JAR=
for %%f in (lib\flatlaf*.jar)      do set FLATLAF=%%f
for %%f in (lib\mysql-connector*.jar) do set MYSQL_JAR=%%f

if "%FLATLAF%"=="" (
    echo ERROR: FlatLaf JAR not found in lib\
    echo Download from https://www.formdev.com/flatlaf/ and place in lib\
    pause
    exit /b 1
)
if "%MYSQL_JAR%"=="" (
    echo ERROR: MySQL Connector JAR not found in lib\
    echo Download from https://dev.mysql.com/downloads/connector/j/ and place in lib\
    pause
    exit /b 1
)

echo Using FlatLaf : %FLATLAF%
echo Using MySQL   : %MYSQL_JAR%
echo.

REM --- Create output directory ---
if not exist out mkdir out

REM --- Collect all .java source files ---
set SOURCES=
for /r src %%f in (*.java) do set SOURCES=!SOURCES! "%%f"

REM Enable delayed expansion for the SOURCES variable
setlocal enabledelayedexpansion
set SOURCES=
for /r src %%f in (*.java) do (
    set SOURCES=!SOURCES! "%%f"
)

echo Compiling sources...
javac -cp ".;%FLATLAF%;%MYSQL_JAR%" -d out -sourcepath src !SOURCES!

if errorlevel 1 (
    echo.
    echo *** COMPILATION FAILED — see errors above ***
    pause
    exit /b 1
)

echo.
echo *** Compilation successful — zero errors ***
echo.

REM --- Copy db.properties to output so it is on the classpath ---
copy /y db.properties out\db.properties >nul

echo Launching application...
java -cp "out;%FLATLAF%;%MYSQL_JAR%" ui.MainFrame

endlocal
