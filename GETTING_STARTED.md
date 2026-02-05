# Getting Started Guide

This guide will help you set up and run the Cloud-Native Java Optimization project to validate the article's performance claims.

## Prerequisites

Before you begin, ensure you have the following installed:

### Required
- **Java 25 JDK** - Download from [Oracle](https://www.oracle.com/java/technologies/downloads/) or use [SDKMAN](https://sdkman.io/)
- **Maven 3.9+** - [Download](https://maven.apache.org/download.cgi)
- **Docker Desktop** - [Download](https://www.docker.com/products/docker-desktop/)
- **Docker Compose** - Included with Docker Desktop

### For Native Image Build
- **GraalVM 25** - [Download](https://www.graalvm.org/downloads/)
  ```bash
  # Using SDKMAN (recommended)
  sdk install java 25-graal
  sdk use java 25-graal
  ```

### For Load Testing
- **K6** - [Installation Guide](https://k6.io/docs/get-started/installation/)
  ```bash
  # macOS
  brew install k6
  
  # Linux (Ubuntu/Debian)
  sudo gpg -k
  sudo gpg --no-default-keyring --keyring /usr/share/keyrings/k6-archive-keyring.gpg --keyserver hkp://keyserver.ubuntu.com:80 --recv-keys C5AD17C747E3415A3642D57D77C6C491D6AC1D69
  echo "deb [signed-by=/usr/share/keyrings/k6-archive-keyring.gpg] https://dl.k6.io/deb stable main" | sudo tee /etc/apt/sources.list.d/k6.list
  sudo apt-get update
  sudo apt-get install k6
  ```

## Installation Steps

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/cloud-native-java-optimization.git
cd cloud-native-java-optimization
```

### 2. Verify Java Installation

```bash
java -version
# Should show: java version "25.0.1" or later

mvn -version
# Should show: Apache Maven 3.9.x or later
```

### 3. Start Infrastructure Services

```bash
# Start PostgreSQL and Kafka
docker-compose up -d

# Verify services are running
docker-compose ps

# Check service health
docker-compose logs postgres
docker-compose logs kafka
```

Wait about 30 seconds for services to be fully ready.

### 4. Verify Database Connection

```bash
# Connect to PostgreSQL
docker exec -it orders-postgres psql -U postgres -d orders

# You should see the PostgreSQL prompt
# Type \q to exit
```

## Running the Application

### Option 1: JVM Mode (Traditional)

This demonstrates the traditional Spring Boot deployment:

```bash
# Build the application
mvn clean package

# Run the application
java -jar target/order-service-1.0.0.jar
```

**Expected output:**
```
═══════════════════════════════════════════════════════
  Application Started Successfully
  Startup Time: 3847ms
  Memory Usage: 420 MB
  Virtual Threads: Enabled
═══════════════════════════════════════════════════════
```

The application will be available at `http://localhost:8080`

### Option 2: Native Image Mode (Optimized)

This demonstrates the optimized GraalVM native image deployment:

```bash
# Ensure GraalVM is active
java -version
# Should show: GraalVM CE or EE

# Build native image (takes 5-10 minutes)
mvn -Pnative native:compile

# Run the native executable
./target/order-service
```

**Expected output:**
```
═══════════════════════════════════════════════════════
  Application Started Successfully
  Startup Time: 58ms
  Memory Usage: 105 MB
  Virtual Threads: Enabled
═══════════════════════════════════════════════════════
```

## Testing the Application

### Manual Testing

Once the application is running, try these API calls:

```bash
# Health check
curl http://localhost:8080/api/orders/health

# Create an order
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user_123",
    "productId": "product_456",
    "quantity": 2,
    "amount": 99.99
  }'

# Get order by ID (use ID from previous response)
curl http://localhost:8080/api/orders/1

# Get orders by user
curl http://localhost:8080/api/orders/user/user_123

# View metrics
curl http://localhost:8080/actuator/metrics
curl http://localhost:8080/actuator/prometheus
```

### Load Testing

Run the provided K6 load tests to validate performance:

```bash
# Baseline test (1,000 concurrent users)
k6 run load-tests/baseline-test.js

# Stress test (up to 10,000 concurrent users)
k6 run load-tests/stress-test.js

# Spike test (Black Friday simulation)
k6 run load-tests/spike-test.js
```

## Running Benchmarks

### Quick Comparison

Run the automated comparison script:

```bash
./scripts/compare-jvm-vs-native.sh
```

This script will:
1. Build both JVM and Native versions
2. Measure startup time
3. Measure memory usage
4. Run load tests
5. Generate a comprehensive report

Results will be saved to `benchmark-results/summary.md`

### Measure Startup Time Only

```bash
# Measure both modes
./scripts/measure-startup.sh both

# Measure JVM only
./scripts/measure-startup.sh jvm

# Measure Native only
./scripts/measure-startup.sh native
```

## Understanding the Results

### Startup Time

**JVM Mode:**
- Typical: 3,000 - 4,000ms
- Why: JIT compilation, class loading, runtime initialization

**Native Mode:**
- Typical: 50 - 80ms
- Why: AOT compilation, pre-initialized classes, optimized binary

**Improvement:** ~98% faster startup

### Memory Usage

**JVM Mode:**
- Typical: 400 - 500MB RSS
- Why: JVM overhead, JIT compiler, class metadata

**Native Mode:**
- Typical: 100 - 150MB RSS
- Why: No JVM overhead, minimal runtime, optimized memory layout

**Improvement:** ~75% less memory

### Concurrency

**With Virtual Threads:**
- Can handle 10,000+ concurrent requests
- P99 latency stays under 200ms
- No thread pool saturation

**Why It Works:**
- Virtual threads are lightweight (managed by JVM)
- Blocking I/O doesn't block platform threads
- Scales to hardware limits, not thread limits

## Troubleshooting

### Build Issues

**Problem:** Native build fails with "GraalVM not found"
```bash
# Solution: Ensure GraalVM is active
sdk install java 25-graal
sdk use java 25-graal
java -version
```

**Problem:** "OutOfMemoryError" during native build
```bash
# Solution: Increase Maven memory
export MAVEN_OPTS="-Xmx8g"
mvn -Pnative native:compile
```

### Runtime Issues

**Problem:** Application fails to connect to PostgreSQL
```bash
# Solution: Verify PostgreSQL is running
docker-compose ps
docker-compose logs postgres

# Restart if needed
docker-compose restart postgres
```

**Problem:** Kafka connection errors
```bash
# Solution: Verify Kafka is running
docker-compose logs kafka

# Check if topics are created
docker exec -it orders-kafka kafka-topics.sh --list --bootstrap-server localhost:9092
```

**Problem:** Port 8080 already in use
```bash
# Solution: Find and kill the process
lsof -ti:8080 | xargs kill -9

# Or change the port in application.yml
server:
  port: 8081
```

### Performance Issues

**Problem:** Load tests fail with timeouts
```bash
# Solution: Ensure infrastructure has enough resources
docker stats

# Increase Docker Desktop resources if needed
# Settings > Resources > Advanced
# - CPUs: 4+
# - Memory: 8GB+
```

**Problem:** Native image not showing performance improvement
```bash
# Solution: Verify you're using GraalVM native image
ldd ./target/order-service
# Should NOT show libjvm.so

# Rebuild if needed
mvn clean
mvn -Pnative native:compile
```

## Next Steps

After successfully running the project:

1. **Explore the Code**
   - Review `VirtualThreadConfig.java` to understand virtual thread setup
   - Examine `KafkaConfig.java` for Kafka integration
   - Study `OrderService.java` for blocking I/O patterns

2. **Modify and Experiment**
   - Try different thread pool sizes
   - Add more simulated I/O operations
   - Test with real external APIs

3. **Read the Article**
   - [Link to Medium Article]
   - Understand the theory behind the implementation

4. **Share Your Results**
   - Fork the repository
   - Share your benchmark results
   - Contribute improvements

## Additional Resources

- [Spring Boot 4.0 Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [GraalVM Native Image Guide](https://www.graalvm.org/latest/reference-manual/native-image/)
- [Project Loom (Virtual Threads)](https://openjdk.org/projects/loom/)
- [K6 Load Testing Documentation](https://k6.io/docs/)

## Getting Help

If you encounter issues:

1. Check the troubleshooting section above
2. Review the Docker logs: `docker-compose logs`
3. Check application logs in the terminal
4. Open an issue on GitHub
5. Contact me on LinkedIn

## License

MIT License - See LICENSE file for details
