# 1. Используем официальный образ OpenJDK
FROM eclipse-temurin:17-jdk

# 2. Устанавливаем рабочую директорию
WORKDIR /app

# 3. Копируем JAR, собранный Maven
COPY target/HotelBooker-0.0.1-SNAPSHOT.jar app.jar

# 4. Экспонируем порт (Spring Boot по умолчанию 8080)
EXPOSE 8080

# 5. Команда запуска приложения
ENTRYPOINT ["java","-jar","app.jar"]
