#!/usr/bin/env bash
# Cliente de terminal para el servicio de consenso de SyncChat (Practica 11)
# Las peticiones pasan por el gateway de SyncChat
API="${API:-http://localhost:18080/api/consenso}"

estado() {
  curl -s "$API/estado" | jq -r '
    "N = \(.totalNodos)   f = \(.bizantinos)   N >= 3f+1: \(if .cumpleRegla then "se cumple" else "no se cumple" end)   Coordinador: \(.coordinador // "ninguno")",
    (.nodos[] | "  \(.nombre)  \(if .activo then "activo  " else "inactivo" end)  \(if .bizantino then "bizantino" else "honesto  " end)  \(if .coordinador then "<- coordinador" else "" end)")'
}

case "$1" in
  configurar)   # ./consola-bft.sh configurar 4 2,3
    curl -s -X POST "$API/configurar" -H "Content-Type: application/json" \
      -d "{\"nodos\": $2, \"bizantinos\": [${3:-}]}" > /dev/null
    estado ;;
  estado)
    estado ;;
  eleccion)     # ./consola-bft.sh eleccion 1
    curl -s -X POST "$API/eleccion?iniciador=${2:-1}" | jq -r '
      if .mensaje then "Error: \(.mensaje)" else
      ("Inicia: \(.iniciador)   Coordinador elegido: \(.coordinador)   Mensajes: \(.totalMensajes)", "", .mensajes[]) end' ;;
  desactivar)   # ./consola-bft.sh desactivar 4
    curl -s -X POST "$API/nodos/$2/estado?activo=false" > /dev/null
    estado ;;
  activar)      # ./consola-bft.sh activar 4
    curl -s -X POST "$API/nodos/$2/estado?activo=true" > /dev/null
    estado ;;
  rondas)       # ./consola-bft.sh rondas 3
    curl -s -X POST "$API/rondas?cantidad=${2:-3}" | jq -r '
      if type == "object" then "Error: \(.mensaje)" else .[] |
      "",
      "===== Ronda \(.ronda): \(.decision) =====",
      (. as $r | .votosRecibidos | to_entries[] | "  \(.key) recibio: \(.value | join("  "))   -> decide \($r.decisionesNodos[.key])"),
      "  Decision final del coordinador: \(.decisionFinal)",
      "  Consenso entre nodos honestos: \(if .consensoHonesto then "SI" else "NO" end)",
      (if (.inconsistencias | length) > 0 then (.inconsistencias[] | "  Inconsistencia: \(.)") else "  Sin inconsistencias" end) end' ;;
  comparar)     # ./consola-bft.sh comparar 20
    curl -s "$API/comparacion?rondas=${2:-20}" | jq -r '
      (["N", "f", "N>=3f+1", "Rondas_con_consenso", "Porcentaje", "Rondas_con_inconsistencias"] | @tsv),
      (.[] | [.nodos, .bizantinos, (if .cumpleRegla then "si" else "no" end),
              "\(.rondasConConsenso)/\(.rondas)", "\(.porcentajeConsenso) %", .rondasConInconsistencias] | @tsv)' \
      | column -t -s $'\t' ;;
  grafico)      # ./consola-bft.sh grafico 20
    curl -s "$API/grafico?rondas=${2:-20}" -o grafico-consenso.png
    echo "Grafico guardado en $(pwd)/grafico-consenso.png" ;;
  *)
    echo "Uso: $0 {configurar N [bizantinos] | estado | eleccion N | desactivar N | activar N | rondas N | comparar [rondas] | grafico [rondas]}" ;;
esac
