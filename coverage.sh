#!/usr/bin/env bash
set -e

mvn clean test

REPORT="target/site/jacoco/index.html"

if [ ! -f "$REPORT" ]; then
  echo "Coverage report not found at $REPORT"
  exit 1
fi

if [[ "$OSTYPE" == "darwin"* ]]; then
  open "$REPORT"
elif command -v xdg-open &> /dev/null; then
  xdg-open "$REPORT"
elif command -v start &> /dev/null; then
  start "$REPORT"
else
  echo "Could not detect browser opener. Open $REPORT manually."
fi