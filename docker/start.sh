#!/usr/bin/env bash
set -e

PORT_TO_USE="${PORT:-8080}"

# Tomcat connector portunu 8080 -> $PORT yap
sed -i "s/port=\"8080\"/port=\"${PORT_TO_USE}\"/g" /usr/local/tomcat/conf/server.xml

echo "Starting Tomcat on port ${PORT_TO_USE}..."
exec catalina.sh run
