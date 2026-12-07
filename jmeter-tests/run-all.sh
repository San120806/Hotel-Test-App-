#!/usr/bin/env bash
set -euo pipefail

BASE_DIR="$(cd "$(dirname "$0")" && pwd)"
RESULTS_DIR="$BASE_DIR/results"
REPORTS_DIR="$BASE_DIR/reports"

rm -rf "$RESULTS_DIR" "$REPORTS_DIR"
mkdir -p "$RESULTS_DIR" "$REPORTS_DIR"

echo "=== Running JMeter Scenario 1: Baseline Load ==="
jmeter -n -t "$BASE_DIR/scenario1_baseline_load.jmx" \
  -l "$RESULTS_DIR/scenario1.jtl" \
  -e -o "$REPORTS_DIR/scenario1-dashboard"

echo "=== Running JMeter Scenario 2: Multi-Route & Assets ==="
jmeter -n -t "$BASE_DIR/scenario2_multi_route_assets.jmx" \
  -l "$RESULTS_DIR/scenario2.jtl" \
  -e -o "$REPORTS_DIR/scenario2-dashboard"

echo "=== Running JMeter Scenario 3: Spike Traffic ==="
jmeter -n -t "$BASE_DIR/scenario3_spike_traffic.jmx" \
  -l "$RESULTS_DIR/scenario3.jtl" \
  -e -o "$REPORTS_DIR/scenario3-dashboard"

echo "=== All 3 JMeter scenarios completed! ==="
