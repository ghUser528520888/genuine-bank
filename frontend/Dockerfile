# Dockerfile for frontend (React + Vite)
# Naive single-stage build — no multi-stage optimization, no layer caching

FROM node:22

# Install dependencies globally (no cache)
RUN npm install -g npm@latest

WORKDIR /app

# Copy the entire frontend directory
COPY . .

# Install dependencies from scratch (no cache, no lockfile reuse)
RUN npm install

# Build the app
RUN npm run build

# Expose port
EXPOSE 5173

# Serve the built app using a simple static server
RUN npm install -g serve

CMD ["serve", "-s", "dist", "-l", "5173"]