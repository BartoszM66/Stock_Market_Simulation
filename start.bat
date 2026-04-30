@echo off

if "%~1"=="" (
    echo [BLAD] Musisz podac port jako parametr.
    echo Uzycie: start.bat ^<PORT^>
    exit /b 1
)

set PORT=%1
echo Uruchamianie Stock Market Simulation na porcie %PORT%...

docker-compose up --build -d

echo System gotowy! API nasluchuje pod adresem http://localhost:%PORT%