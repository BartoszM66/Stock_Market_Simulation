#!/bin/bash

if [ -z "$1" ]; then
  echo "Blad: Musisz podac port jako parametr."
  echo "Uzycie: ./start.sh <PORT>"
  exit 1
fi

export PORT=$1
echo "Uruchamianie Stock Market Simulation na porcie $PORT..."

docker compose up --build -d

echo "System gotowy! API nasluchuje pod adresem http://localhost:$PORT"