# Pagina de prezentare Warren: site static, servit de nginx non-root pe 8080.
# Imaginea se construiește în CI pentru linux/arm64 (serverul e ARM). Nu e nimic de compilat.
FROM nginxinc/nginx-unprivileged:1.30.6-alpine3.24
COPY docker/nginx.conf /etc/nginx/conf.d/default.conf
COPY site/ /usr/share/nginx/html/
COPY media/ /usr/share/nginx/html/media/
USER 101
EXPOSE 8080
