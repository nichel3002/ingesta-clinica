#!/usr/bin/env bash
while true; do
  curl -s -X POST http://localhost:8080/api/v1/mediciones \
    -H "Content-Type: application/json" \
    -H "X-API-Key: clinica-2026-7A-Xk93f" \
    -d "{\"idPaciente\":\"PAC-0001\",\"idDispositivo\":\"MON-VITAL-07\",\"tipoMedicion\":\"frecuencia_cardiaca\",\"valor\":$((60+RANDOM%40)),\"unidad\":\"lpm\",\"fechaHora\":\"$(date -u +%Y-%m-%dT%H:%M:%SZ)\"}"
  echo
  sleep 5
done
