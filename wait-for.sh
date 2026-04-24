#!/usr/bin/env bash
# wait-for.sh: wait for a host:port to be available with exponential backoff and timeout
# Usage: wait-for.sh host port [timeout_seconds] [-- command args...]
# Examples:
#   wait-for.sh db 5432 60 -- java -jar app.jar
#   wait-for.sh kafka 9092 -- echo ok

set -euo pipefail

if [ "$#" -lt 2 ]; then
  echo "Usage: $0 host port [timeout_seconds] [-- command args...]"
  exit 2
fi

HOST="$1"
PORT="$2"
shift 2

# default timeout in seconds
TIMEOUT=60
if [ "$#" -ge 1 ] && [[ "$1" =~ ^[0-9]+$ ]]; then
  TIMEOUT="$1"
  shift 1
fi

# If next arg is -- then shift it
if [ "$#" -ge 1 ] && [ "$1" = "--" ]; then
  shift 1
fi

START_TS=$(date +%s)
END_TS=$((START_TS + TIMEOUT))

# backoff params
SLEEP=1
MAX_SLEEP=5

echo "Waiting for $HOST:$PORT (timeout=${TIMEOUT}s)"

while true; do
  if nc -z "$HOST" "$PORT" >/dev/null 2>&1; then
    echo "$HOST:$PORT is available"
    break
  fi

  NOW=$(date +%s)
  if [ "$NOW" -ge "$END_TS" ]; then
    echo "Timed out after ${TIMEOUT}s waiting for $HOST:$PORT"
    exit 1
  fi

  echo "Waiting for $HOST:$PORT... retrying in ${SLEEP}s"
  sleep $SLEEP
  # exponential backoff with cap
  if [ "$SLEEP" -lt "$MAX_SLEEP" ]; then
    SLEEP=$((SLEEP * 2))
    if [ "$SLEEP" -gt "$MAX_SLEEP" ]; then
      SLEEP=$MAX_SLEEP
    fi
  fi
done

# If a command is provided, exec it
if [ "$#" -gt 0 ]; then
  echo "Executing: $@"
  exec "$@"
fi

exit 0
