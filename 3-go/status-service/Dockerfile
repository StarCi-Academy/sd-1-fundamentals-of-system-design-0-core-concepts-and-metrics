# --- Stage 1: Build ---
# (EN: Build the static Go binary.)
FROM golang:1.22-alpine AS builder

WORKDIR /app

# Copy go.mod trước để cache layer dependency (EN: copy go.mod first to cache the dependency layer)
COPY go.mod ./
RUN go mod download

# Copy source và build binary tĩnh (EN: copy source and build a static binary)
COPY . .
RUN CGO_ENABLED=0 GOOS=linux go build -o /status-service .

# --- Stage 2: Production ---
# (EN: Minimal runtime image — scratch holds only the static binary.)
FROM scratch

COPY --from=builder /status-service /status-service

# Expose cổng nội bộ NestJS-equivalent (EN: expose the internal port)
EXPOSE 3000

ENTRYPOINT ["/status-service"]

# Build and push command:
# docker build -t starciacademy/system-design-core-concepts-and-metrics-status-service-go:latest .
# docker push starciacademy/system-design-core-concepts-and-metrics-status-service-go:latest
