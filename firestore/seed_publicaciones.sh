#!/usr/bin/env bash
# Carga (o actualiza) las publicaciones de la pantalla Explorar en la colección
# "publicaciones" de Firestore.
#
# Se ejecuta desde Google Cloud Shell, con el proyecto riolup-tcg seleccionado:
#     bash seed_publicaciones.sh
#
# Usa la cuenta de Google de Cloud Shell (permisos de administrador), por eso puede
# escribir aunque las reglas de Firestore solo permitan LEER publicaciones desde la app.
# Se puede correr varias veces: cada publicación tiene un id fijo y se sobrescribe.

set -euo pipefail

PROYECTO="riolup-tcg"
TOKEN="$(gcloud auth print-access-token)"
URL_BASE="https://firestore.googleapis.com/v1/projects/${PROYECTO}/databases/(default)/documents/publicaciones"
URL_IMAGENES="https://images.pokemontcg.io/base1"

# id | nombreCarta | set | numero | intencion | precio (vacío = sin precio) | vendedor | ratingVendedor | provincia | orden
# orden: mayor = publicación más reciente
PUBLICACIONES=(
  "charizard-base-4|Charizard|Base|4|VENDO|85000|Ash|4.8|Buenos Aires|8"
  "blastoise-base-2|Blastoise|Base|2|CAMBIO||Misty|4.2|CABA|7"
  "pikachu-base-58|Pikachu|Base|58|VENDO|3500|Brock|3.9|Córdoba|6"
  "mewtwo-base-10|Mewtwo|Base|10|BUSCO||Gary|4.5|Santa Fe|5"
  "venusaur-base-15|Venusaur|Base|15|VENDO|42000|Erika|5.0|Mendoza|4"
  "alakazam-base-1|Alakazam|Base|1|CAMBIO||Sabrina|4.0|Buenos Aires|3"
  "gyarados-base-6|Gyarados|Base|6|VENDO|18000|Misty|4.2|CABA|2"
  "machamp-base-8|Machamp|Base|8|BUSCO||Bruno|3.5|Tucumán|1"
)

for fila in "${PUBLICACIONES[@]}"; do
  IFS='|' read -r id nombre set numero intencion precio vendedor rating provincia orden <<< "$fila"

  if [ -n "$precio" ]; then
    precio_json="{\"integerValue\": \"${precio}\"}"
  else
    precio_json='{"nullValue": null}'
  fi

  cuerpo=$(cat <<JSON
{
  "fields": {
    "nombreCarta":    {"stringValue": "${nombre}"},
    "set":            {"stringValue": "${set}"},
    "numero":         {"stringValue": "${numero}"},
    "imageUrl":       {"stringValue": "${URL_IMAGENES}/${numero}.png"},
    "intencion":      {"stringValue": "${intencion}"},
    "precio":         ${precio_json},
    "vendedor":       {"stringValue": "${vendedor}"},
    "ratingVendedor": {"doubleValue": ${rating}},
    "provincia":      {"stringValue": "${provincia}"},
    "orden":          {"integerValue": "${orden}"}
  }
}
JSON
)

  curl -sS --fail-with-body -X PATCH \
    -H "Authorization: Bearer ${TOKEN}" \
    -H "x-goog-user-project: ${PROYECTO}" \
    -H "Content-Type: application/json; charset=utf-8" \
    -d "${cuerpo}" \
    "${URL_BASE}/${id}" > /dev/null

  echo "OK  ${nombre} (${intencion})"
done

echo "Listo: ${#PUBLICACIONES[@]} publicaciones cargadas en Firestore."
