# =========================================================================
# Multi-Stage Dockerfile for School Management System (React/Vite Frontend)
# =========================================================================

# Stage 1: Build production bundle using Node 20
FROM node:20-alpine AS builder
WORKDIR /app

# Copy dependency specifications first to leverage Docker layer caching
COPY package.json package-lock.json ./
RUN npm ci

# Copy application sources
COPY . ./

# Optional VITE_* build-time configuration (e.g. VITE_API_BASE_URL) — pass via --build-arg
ARG VITE_API_BASE_URL=""
ENV VITE_API_BASE_URL=$VITE_API_BASE_URL

# Build static assets
RUN npm run build

# Stage 2: Serve static files with production Nginx Alpine
FROM nginx:1.27-alpine AS runner

# Remove default nginx configuration and static files
RUN rm -rf /etc/nginx/conf.d/default.conf /usr/share/nginx/html/*

# Copy custom Nginx configuration
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copy compiled static assets from builder stage
COPY --from=builder /app/dist /usr/share/nginx/html

# Expose HTTP port 80
EXPOSE 80

# Health check to ensure Nginx is responding
HEALTHCHECK --interval=20s --timeout=5s --start-period=10s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost/ || exit 1

CMD ["nginx", "-g", "daemon off;"]
