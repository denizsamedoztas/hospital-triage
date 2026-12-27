@echo off
rem Compiles the application, the benchmark and the tests into the "out" folder.
cd /d "%~dp0"
if not exist out mkdir out
javac --release 11 -encoding UTF-8 -cp lib\algs4.jar -sourcepath src;test -d out src\hospital\ui\HospitalApp.java src\hospital\bench\Benchmark.java test\hospital\AllTests.java
if errorlevel 1 (echo Compilation failed. & exit /b 1)
echo Compiled successfully.
