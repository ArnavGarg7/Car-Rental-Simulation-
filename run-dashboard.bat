@echo off
set JFX_PATH=lib\javafx-sdk-22.0.2\lib
set JAVA_EXE="C:\Program Files\Java\jdk-22\bin\java.exe"

REM If the specific jdk-22 doesn't exist, fallback to system java
if not exist %JAVA_EXE% (
    set JAVA_EXE=java
)

echo Starting Car Rental Dashboard...
%JAVA_EXE% --module-path "%JFX_PATH%" --add-modules javafx.controls,javafx.graphics,javafx.fxml -cp "out" CarRentalSim.GUI.GUIApplication
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ----------------------------------------------------
    echo Program exited with an error. 
    echo Check that Java is installed and the module path is correct.
    echo ----------------------------------------------------
    pause
)
