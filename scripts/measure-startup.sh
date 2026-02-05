#!/bin/bash

# Script to measure and compare startup times
# Usage: ./measure-startup.sh [jvm|native]

set -e

MODE=${1:-both}
ITERATIONS=10

echo "========================================"
echo "  Startup Time Measurement"
echo "========================================"

measure_startup() {
    local mode=$1
    local command=$2
    
    echo ""
    echo "Measuring $mode mode startup time..."
    echo "Running $ITERATIONS iterations..."
    
    total_time=0
    
    for i in $(seq 1 $ITERATIONS); do
        echo -n "  Iteration $i..."
        
        # Start the application and capture startup time
        if [ "$mode" == "JVM" ]; then
            start_output=$(timeout 30 $command 2>&1 | grep "Started OrderServiceApplication" | head -1)
        else
            start_output=$(timeout 30 $command 2>&1 | grep "Started OrderServiceApplication" | head -1)
        fi
        
        # Extract startup time
        startup_time=$(echo "$start_output" | grep -oP '\d+\.\d+(?= seconds)' || echo "0.0")
        
        echo " ${startup_time}s"
        
        # Convert to milliseconds and add to total
        startup_ms=$(echo "$startup_time * 1000" | bc)
        total_time=$(echo "$total_time + $startup_ms" | bc)
        
        # Kill the application
        pkill -f "order-service" || true
        sleep 2
    done
    
    # Calculate average
    avg_time=$(echo "scale=2; $total_time / $ITERATIONS" | bc)
    
    echo ""
    echo "Results for $mode mode:"
    echo "  Average startup time: ${avg_time}ms"
    echo ""
}

if [ "$MODE" == "jvm" ] || [ "$MODE" == "both" ]; then
    echo "Building JVM version..."
    mvn clean package -DskipTests > /dev/null 2>&1
    measure_startup "JVM" "java -jar target/order-service-1.0.0.jar"
fi

if [ "$MODE" == "native" ] || [ "$MODE" == "both" ]; then
    echo "Building Native Image version (this will take 5-10 minutes)..."
    mvn -Pnative native:compile -DskipTests > /dev/null 2>&1
    measure_startup "Native" "./target/order-service"
fi

echo "========================================"
echo "  Measurement Complete"
echo "========================================"
