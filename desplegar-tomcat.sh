#!/usr/bin/env bash
# Compila la Parte 2 con Maven y copia el WAR a Tomcat (Linux y macOS). Tomcat tiene que estar arrancado o arrancarse después.
#   TOMCAT_HOME=/ruta/a/tomcat ./desplegar-tomcat.sh
set -e
cd "$(dirname "$0")"

TOMCAT_DIR="${TOMCAT_HOME:-/home/roberto/dev/tomcat}"
if [ ! -d "$TOMCAT_DIR/webapps" ]; then
  echo "Error: no se encontró Tomcat en $TOMCAT_DIR"
  exit 1
fi

mvn -f proyecto/pom.xml clean package
cp proyecto/target/oleum.war "$TOMCAT_DIR/webapps/oleum.war"

echo "Desplegado. En unos segundos: http://localhost:8080/oleum/"
