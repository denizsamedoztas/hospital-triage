@echo off
rem Usage: run.bat          starts the application
rem        run.bat test     runs all tests
rem        run.bat bench    runs the performance experiments
rem        run.bat data     creates data\patients.csv again
cd /d "%~dp0"

rem algs4 needs Java 11 or newer. An old Java 8 may come first on the PATH,
rem so we use the java.exe that is in the same folder as javac.exe.
set "JAVA=java"
for %%J in (javac.exe) do if not "%%~dp$PATH:J"=="" set "JAVA=%%~dp$PATH:Jjava.exe"

if exist out\hospital\ui\HospitalApp.class goto start
call "%~dp0compile.bat"
if errorlevel 1 exit /b 1

:start
set "CP=out;lib\algs4.jar"
set "MAIN=hospital.ui.HospitalApp"
if "%1"=="test"  set "MAIN=hospital.AllTests"
if "%1"=="bench" set "MAIN=hospital.bench.Benchmark"
if "%1"=="data"  set "MAIN=hospital.data.PatientGenerator 120 2026 data\patients.csv"
"%JAVA%" -cp "%CP%" %MAIN%
exit /b %errorlevel%
