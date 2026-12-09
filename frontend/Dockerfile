# Dockerfile for frontend (React + Vite) — Multi-stage optimized build
# Stage 1: Build (uses full Node)
# Stage 2: Serve (uses nginx — much smaller image)

# Stage 1: Build
FROM node:22 AS build

WORKDIR /app

# Copy package files first (layer caching for dependencies)
COPY package.json package-lock.json ./

# Install dependencies
RUN npm ci

# Copy source code
COPY . .

# Build the app
RUN npm run build

# Stage 2: Serve (nginx — much smaller than Node)
FROM nginx:alpine

# Copy built assets from build stage
COPY --from=build /app/dist /usr/share/nginx/html

# Copy nginx config (optional custom config)
# COPY nginx.conf /etc/nginx/conf.d/default.conf

# Expose port
EXPOSE 80

# nginx starts automatically