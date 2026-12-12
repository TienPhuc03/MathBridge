@echo off
rem Khoi dong SQL Server bang Docker va tao database MathBridge (chay mot lan, hoac khi can tao lai).
cd /d "%~dp0"

echo [1/2] Khoi dong SQL Server bang Docker...
docker compose up -d
if errorlevel 1 (
    echo Loi: hay mo Docker Desktop, doi no chay xong, roi chay lai file nay.
    pause
    exit /b 1
)

echo [2/2] Tao database va du lieu demo...
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0database\init-db.ps1"
if errorlevel 1 (
    echo Loi khi tao database. Xem thong bao ben tren.
    pause
    exit /b 1
)

echo.
echo Xong. Chay run-all.bat de khoi dong backend va frontend.
pause
