# Northline Stays

Сервис бронирования отелей. Java 25, Spring Boot, H2.

## Запуск

Нужна JDK 25. Открыть проект в IntelliJ и запустить `NorthlineApplication`.

Из терминала:

```
./mvnw spring-boot:run
```

Сайт: http://localhost:8080

## База

По умолчанию файловая H2, файл `northline-stays-db.mv.db`.

Консоль: http://localhost:8080/h2-console  
JDBC: `jdbc:h2:file:./northline-stays-db;DB_CLOSE_ON_EXIT=FALSE`  
Логин `sa`, пароль пустой.

PostgreSQL включается профилем `postgres`. Параметры в `application-postgres.yaml`.

Демо-данные добавляются только в пустую базу. Отключить: `app.demo-data.enabled=false`.
