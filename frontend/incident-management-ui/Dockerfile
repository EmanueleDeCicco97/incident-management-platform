FROM node:24.15-alpine AS build
WORKDIR /app
COPY frontend/incident-management-ui/package*.json ./
RUN npm install
COPY frontend/incident-management-ui/ ./
RUN npm run build
FROM nginx:1.29-alpine
COPY frontend/incident-management-ui/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/incident-management-ui/browser /usr/share/nginx/html
EXPOSE 80
