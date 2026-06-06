@echo off
cd /d "%~dp0"

echo === JTY-BS Backend (port 8080) ===
start "JTY-BS-Backend" cmd /c "cd /d %~dp0jty_bs && call mvnw.cmd spring-boot:run"

echo Backend starting, please wait ~30s for first compile...
timeout /t 20 /nobreak

echo.
echo === JTY-BS Frontend (port 5173) ===
start "JTY-BS-Frontend" cmd /c "cd /d %~dp0jty_bs_frontend && npm run dev"

echo.
echo Opening browser...
timeout /t 5 /nobreak
start http://localhost:5173

pause
