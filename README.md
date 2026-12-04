# Автоматизированная система управления парковкой (модуль «Учёт клиентов»)

Проект на Spring Boot, Spring Data JPA, Thymeleaf и PostgreSQL (ЛР № 4–6).

## Запуск проекта
1. Убедитесь, что запущен сервер PostgreSQL и создана база данных (например, `parking_db`).
2. Проверьте параметры подключения в `src/main/resources/application.properties` (URL, имя пользователя и пароль к БД).
3. Запустите приложение из корня проекта:
   ```bash
   mvn spring-boot:run