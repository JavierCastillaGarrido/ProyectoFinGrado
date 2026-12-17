# ---- Compilación ----
# Node 22: la versión más alta que declaran soportar las dependencias de Vue CLI 5
FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY . .
# Sin VUE_APP_API_URL el cliente usa la ruta relativa /tiendaTattoos,
# que nginx reenvía al backend (mismo origen, sin CORS).
ARG VUE_APP_API_URL=
ENV VUE_APP_API_URL=$VUE_APP_API_URL
RUN npm run build

# ---- Servidor estático + proxy a la API ----
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
