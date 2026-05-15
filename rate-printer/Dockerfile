# === СТАДИЯ 1: Сборка (Build) ===
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /build

# Копируем файлы конфигурации Maven (учитывая, что у нас многомодульный проект)
COPY pom.xml .
COPY rate-provider/pom.xml rate-provider/
COPY rate-printer/pom.xml rate-printer/

# Копируем исходный код только нужного модуля
COPY rate-provider/src rate-provider/src

# Собираем артефакт
RUN mvn clean package -pl rate-provider -am -DskipTests


# === СТАДИЯ 2: Выполнение (Run) ===
FROM eclipse-temurin:17-jre-alpine AS runner
WORKDIR /app

# Копируем ТОЛЬКО собранный jar-файл из стадии builder (строгое разделение)
COPY --from=builder /build/rate-provider/target/*.jar app.jar

# Задаем профиль prod по умолчанию
ENV SPRING_PROFILES_ACTIVE=prod

# Запускаем stateless процесс
ENTRYPOINT ["java", "-jar", "app.jar"]