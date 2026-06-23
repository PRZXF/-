@echo off
echo ========================================
echo AI Image Recognition Service
echo ========================================
echo.

cd /d "%~dp0"

echo Checking Python installation...
python --version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Python is not installed or not in PATH
    echo Please install Python 3.8 or higher from https://www.python.org/downloads/
    pause
    exit /b 1
)

echo.
echo Installing dependencies...
pip install -r requirements.txt

echo.
echo Starting AI Service...
echo Service will run on http://localhost:5000
echo Press Ctrl+C to stop the service
echo.

python app.py

pause
