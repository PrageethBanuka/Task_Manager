#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p results
echo "Running single-sample debug run..."
jmeter -n -t task-api-testplan.jmx -l results/one.jtl -JTHREADS=1 -JLOOPS=1 -JRAMP=1 \
  -JBASE_HOST="${BASE_HOST:-localhost}" -JBASE_PORT="${BASE_PORT:-9090}" -JPROTOCOL="${PROTOCOL:-http}" \
  -Jjmeter.save.saveservice.response_data.max_size=65536 \
  -Jjmeter.save.saveservice.output_format=xml \
  -Jjmeter.save.saveservice.response_data=true \
  -Jjmeter.save.saveservice.requestHeaders=true \
  -Jjmeter.save.saveservice.responseHeaders=true
echo "Done. If 403 persists, open results/one.jtl in a text editor and copy the <responseData> snippet." 