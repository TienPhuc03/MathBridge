@echo off
echo ========================================
echo    MathBridge Demo - Starting All
echo ========================================
echo.

echo Starting Backend and Frontend...
echo.

echo 1. Starting Backend (Spring Boot)...
start "MathBridge Backend" cmd /k "cd mathbridge-backend && mvn spring-boot:run"

echo Waiting for backend to start...
timeout /t 10 /nobreak > nul

echo 2. Starting Frontend...
start "MathBridge Frontend" cmd /k "cd mathbridge-frontend && python -m http.server 8000"

echo Waiting for frontend to start...
timeout /t 3 /nobreak > nul

echo 3. Opening browser...
start http://localhost:8000

echo.
echo ========================================
echo    MathBridge Demo Started!
echo ========================================
echo.
echo Backend:  http://localhost:8080
echo Frontend: http://localhost:8000
echo.
echo Demo Accounts (dang nhap bang email):
echo   Admin:   admin@mathbridge.local / admin123
echo   Giao vien: gv1@mathbridge.local / gv123
echo   Co van:  covan1@mathbridge.local / cv123
echo   Hoc sinh: hs1@mathbridge.local / hs123
echo.
echo Press any key to exit...
pause > nul
