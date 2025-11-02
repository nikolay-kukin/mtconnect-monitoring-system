FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .

ARG API_BASE
ARG WS_BASE
ENV VITE_API_BASE=${API_BASE}
ENV VITE_WS_BASE=${WS_BASE}

RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]