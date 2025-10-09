# JMeter Load Test: /tasks Endpoint

## Test Plan
File: `task-api-testplan.jmx`

You can override threads, loops, ramp time, and port via JMeter properties:
`-JTHREADS=100 -JLOOPS=5 -JRAMP=20 -JBASE_PORT=9090`

### Scenario
- Endpoints:
  - `GET /tasks`
  - `POST /tasks` with JSON body `{ "title": "JMeter Task <random>" }`
- Users (threads): 50
- Ramp-up: 30 seconds
- Loop count: 10 (each virtual user performs 10 GETs + 10 POSTs)
- Total requests: ~1000 (500 GET + 500 POST)

### Files Generated
- `results/tasks-get-summary.csv`: Raw CSV for GET
- `results/tasks-post-summary.csv`: Raw CSV for POST
- Per-run HTML report: `results/run-<timestamp>/report/index.html`

## Prerequisites
- Application running locally on port 8080 (`./mvnw spring-boot:run`)
- JMeter installed (>= 5.6). Verify with:
  ```bash
  jmeter -v
  ```

## Run Non-GUI Test
```bash
cd performance/jmeter
mkdir -p results
jmeter -n -t task-api-testplan.jmx -l results/tasks-get.jtl -e -o results/report \
  -JTHREADS=50 -JLOOPS=10 -JRAMP=30 -JBASE_PORT=9090
```

Quick smoke (lower load):
```bash
jmeter -n -t task-api-testplan.jmx -l results/smoke.jtl -JTHREADS=5 -JLOOPS=2 -JRAMP=5 -JBASE_PORT=9090
```

Flags:
- `-n` non-GUI
- `-t` test plan file
- `-l` results JTL file
- `-e -o` generate HTML report into directory

## Quick Summary After Run
Tail the CSV summary:
```bash
column -s, -t < results/tasks-get-summary.csv | head
```

## Key Metrics to Capture for Presentation
From the HTML report or summary CSV:
- Throughput (requests/second)
- Avg / p95 / p99 Response Time (ms)
- Error % (should be 0%)
- Standard Deviation (latency variability)

## Automated Report Script
Instead of typing commands each time, use the helper script:
```bash
cd performance/jmeter
chmod +x run-load.sh
THREADS=75 LOOPS=8 RAMP=40 BASE_PORT=9090 ./run-load.sh
```
Outputs:
- Raw JTL: `results/run-<timestamp>/raw.jtl`
- HTML report: `results/run-<timestamp>/report/index.html`
- Latency summary: `results/run-<timestamp>/latency-summary.txt`
- Status codes: `results/run-<timestamp>/status-codes.txt`

Open the HTML report in a browser (or via VS Code Live Preview) for rich charts.

## Adding a POST Step (Optional)
To also stress task creation:
1. Duplicate the existing sampler in JMeter GUI or extend XML.
2. Add an HTTP Sampler `POST /tasks` with body:
   ```json
   {"title":"Perf ${__Random(1,999999,,)}"}
   ```
3. Add a Constant Throughput Timer or similar if you need rate control.

## Troubleshooting
| Issue | Cause | Fix |
|-------|-------|-----|
| Connection refused | App not running | Start Spring Boot app first |
| Many 5xx errors | App overloaded or DB locked | Lower threads or ramp slower |
| High error % | Validation / incorrect path | Verify URL and response codes |
| JMX file not found | Wrong relative path (ran from repo root) | `cd performance/jmeter` then run command |
| 403 with Jetty/Jenkins headers | Another service (Jenkins) on port 8080 | Use `-JBASE_PORT=9090` (app runs on 9090) or stop Jenkins |

## Automating in CI (Example Snippet)
```yaml
- name: Run JMeter load test (light) 
  run: |
    sudo apt-get update && sudo apt-get install -y jmeter
    cd performance/jmeter
    mkdir -p results
  jmeter -n -t task-api-testplan.jmx -l results/tasks-get.jtl -JTHREADS=10 -JLOOPS=3 -JRAMP=10 -JBASE_PORT=9090
    grep -q ',false,' results/tasks-get.jtl && echo 'Failures detected' && exit 1 || echo 'All OK'
  if: github.event_name == 'workflow_dispatch'
```

## Interpreting Results
- If p95 latency > target (e.g., 500ms), profile application (DB indexes, connection pool size).
- If throughput plateaus early, inspect CPU and DB locks.
- For SQLite write contention consider migrating to PostgreSQL for heavier loads.

---
Maintain this file with any future changes to test parameters for reproducibility.
