# syntax=docker/dockerfile:1
# --- Stage 1: Build ---
# (EN: Build and publish the ASP.NET Core app.)
FROM mcr.microsoft.com/dotnet/sdk:8.0-alpine AS builder

WORKDIR /app

# Cache mount /root/.nuget/packages giữ lại NuGet dependency giữa các lần build
# (giống pnpm store) → restore lần sau gần như tức thì.
# (EN: the /root/.nuget/packages cache mount persists NuGet deps across builds
# (like a pnpm store) → subsequent restores are near-instant.)
COPY status-service.csproj ./
RUN --mount=type=cache,target=/root/.nuget/packages dotnet restore

# Copy source và publish (EN: copy source and publish)
COPY . .
RUN --mount=type=cache,target=/root/.nuget/packages dotnet publish -c Release -o /out --no-restore

# --- Stage 2: Production ---
# (EN: Minimal ASP.NET runtime image.)
FROM mcr.microsoft.com/dotnet/aspnet:8.0-alpine

WORKDIR /app
COPY --from=builder /out ./

# Cổng do app đọc từ biến môi trường PORT (default 3000) trong Program.cs.
# (EN: Port is read by the app from the PORT env var (default 3000) in Program.cs.)
ENV PORT=3000
EXPOSE 3000

ENTRYPOINT ["dotnet", "status-service.dll"]

# Build and push command:
# docker build -t starciacademy/system-design-core-concepts-and-metrics-status-service-csharp:latest .
# docker push starciacademy/system-design-core-concepts-and-metrics-status-service-csharp:latest
