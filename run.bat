@echo off
echo.
echo   +---------------------------------+
echo   ^|  GradeTracker Backend          ^|
echo   +---------------------------------+
echo.

where javac >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: javac not found.
    echo Install JDK from: https://adoptium.net
    pause
    exit /b 1
)

echo Compiling Java sources...
if not exist out mkdir out
javac -d out src\main\java\com\gradetracker\*.java
if %errorlevel% neq 0 ( echo Compilation failed. & pause & exit /b 1 )
echo Compiled successfully!
echo.
echo Starting server on http://localhost:8080
echo Open webapp\index.html in your browser
echo Press Ctrl+C to stop
echo.
java -cp out com.gradetracker.Main
pause
