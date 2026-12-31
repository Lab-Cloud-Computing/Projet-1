FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/classes/ /app/classes/

COPY target/dependency/ /app/dependency/

COPY entrypoint.sh /app/entrypoint.sh

RUN sed -i 's/\r$//' /app/entrypoint.sh

ENTRYPOINT ["sh", "/app/entrypoint.sh"]

CMD ["main"]