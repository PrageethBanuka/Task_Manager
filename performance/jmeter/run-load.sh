#!/usr/bin/env bash
set -euo pipefail

# Simple orchestrator to run the JMeter test plan and generate an HTML report
# Usage (environment variables):
#   THREADS=100 LOOPS=5 RAMP=20 BASE_PORT=9090 ./run-load.sh
# Defaults: THREADS=50 LOOPS=10 RAMP=30 BASE_HOST=localhost BASE_PORT=9090 PROTOCOL=http

THREADS=${THREADS:-50}
LOOPS=${LOOPS:-10}
RAMP=${RAMP:-30}
BASE_HOST=${BASE_HOST:-localhost}
BASE_PORT=${BASE_PORT:-9090}
PROTOCOL=${PROTOCOL:-http}

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

if ! command -v jmeter >/dev/null 2>&1; then
  echo "ERROR: jmeter command not found in PATH." >&2
  echo "Install JMeter (brew install jmeter or download from https://jmeter.apache.org)" >&2
  exit 1
fi

TS=$(date +%Y%m%d-%H%M%S)
OUTDIR="results/run-$TS"
RAW_JTL="$OUTDIR/raw.jtl"
REPORT_DIR="$OUTDIR/report"

mkdir -p "$OUTDIR"

echo "Running load test: THREADS=$THREADS LOOPS=$LOOPS RAMP=$RAMP HOST=$BASE_HOST PORT=$BASE_PORT PROTOCOL=$PROTOCOL"

jmeter -n -t task-api-testplan.jmx \
  -l "$RAW_JTL" \
  -e -o "$REPORT_DIR" \
  -JTHREADS="$THREADS" -JLOOPS="$LOOPS" -JRAMP="$RAMP" \
  -JBASE_HOST="$BASE_HOST" -JBASE_PORT="$BASE_PORT" -JPROTOCOL="$PROTOCOL"

echo "JMeter execution complete. Raw results: $RAW_JTL"

# Quick latency stats (avg, p95, p99) from elapsed column (2nd field in CSV JTL)
LAT_FILE="$OUTDIR/latencies.txt"
cut -d',' -f2 "$RAW_JTL" | grep -E '^[0-9]+$' | sort -n > "$LAT_FILE" || true
count=$(wc -l < "$LAT_FILE" || echo 0)
if [ "$count" -gt 0 ]; then
  p(){ # percentile function: p <percent>
    local pct=$1; local idx=$(( (pct * count + 99) / 100 ));
    awk -v i=$idx 'NR==i {print; exit}' "$LAT_FILE"
  }
  AVG=$(awk '{s+=$1} END{ if(NR>0) printf "%.2f", s/NR}' "$LAT_FILE")
  P95=$(p 95)
  P99=$(p 99)
  {
    echo "AVG_MS=$AVG"
    echo "P95_MS=$P95"
    echo "P99_MS=$P99"
    echo "SAMPLES=$count"
  } > "$OUTDIR/latency-summary.txt"
  echo "Latency summary: $(cat "$OUTDIR/latency-summary.txt" | tr '\n' ' ')"
else
  echo "No latency data parsed (unexpected)."
fi

# Status code distribution
awk -F',' 'NR>1 {c[$4]++} END{for(k in c) print k,c[k]}' "$RAW_JTL" | sort > "$OUTDIR/status-codes.txt" || true
echo "Status code counts:"; cat "$OUTDIR/status-codes.txt"

echo "HTML report directory: $REPORT_DIR"
echo "Open: $REPORT_DIR/index.html"
echo "Done." 
