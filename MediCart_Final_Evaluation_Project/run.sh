#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mvn clean test
mvn package
java -jar target/medicart-final-1.0.0.jar
