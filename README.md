# Config Server

Сервер внешней конфигурации на базе Spring Cloud Config. Хранит общие и сервисные настройки микросервисов в отдельном каталоге `config-repo` и отдаёт их клиентам через HTTP.

## Возможности

- Централизованное хранение настроек микросервисов.
- Общие настройки для всех сервисов в `config-repo/application.yml`.
- Индивидуальные настройки для `user-service`, `notification-service` и `api-gateway`.
- Native-профиль: конфигурация читается из локального каталога `config-repo`.
- Регистрация Config Server в Eureka.
- Секреты не хранятся в репозитории: используются переменные окружения.

## Используемые технологии

- **Java 21** - язык программирования.
- **Maven** - сборка проекта и управление зависимостями.
- **Spring Boot 4.2.0** - основной фреймворк.
- **Spring Cloud 2026.0.0** - интеграция с микросервисной инфраструктурой.
- **Spring Cloud Config Server** - выдача внешней конфигурации.
- **Spring Cloud Netflix Eureka Client** - регистрация в Service Discovery.
- **JUnit 5** - тестирование.

## Порты и адреса

| Компонент | Адрес |
|---|---|
| Config Server | `http://localhost:8888` |
| Eureka Dashboard | `http://localhost:8761/` |
| API Gateway | `http://localhost:8082` |
| user-service | `http://localhost:8080` |
| notification-service | `http://localhost:8081` |

## Внешняя конфигурация

Файлы конфигурации находятся в каталоге `config-repo`:

| Файл | Назначение |
|---|---|
| `application.yml` | Общие настройки Eureka для всех сервисов |
| `user-service.yml` | PostgreSQL, JPA, Kafka и логирование `user-service` |
| `notification-service.yml` | PostgreSQL, JPA, Kafka, Mail.ru SMTP и порт `notification-service` |
| `api-gateway.yml` | Порт, маршруты и Circuit Breaker для `api-gateway` |

Локальные файлы `application.properties` микросервисов содержат только имя приложения и `spring.config.import=configserver:http://localhost:8888`, поэтому настройки не дублируются.

### Переменные окружения

В конфигурации используются только плейсхолдеры, реальные значения задаются в окружении:

| Переменная | Где используется |
|---|---|
| `DB_URL` | URL PostgreSQL в `user-service` |
| `DB_USERNAME` | Пользователь PostgreSQL в `user-service` |
| `DB_PASSWORD` | Пароль PostgreSQL в `user-service` и `notification-service` |
| `MAIL_USERNAME` | Email-адрес Mail.ru в `notification-service` |
| `MAIL_PASSWORD` | Пароль приложения Mail.ru в `notification-service` |

Секреты не должны добавляться в файлы `config-repo`.

## Запуск

### Порядок запуска

1. Запустить `discovery-server` (порт `8761`).
2. Запустить `config-server` (порт `8888`).
3. Запустить `user-service`, `notification-service` и `api-gateway`.

Config Server должен запускаться из корневой папки проекта, потому что `search-locations` указывает на `file:./config-repo/`.

```powershell
.\mvnw.cmd spring-boot:run
```

Или запустить класс `ConfigServerApplication` через IntelliJ IDEA.

Переменные окружения для самого Config Server не требуются.

### Проверка выдачи конфигурации

```powershell
curl.exe http://localhost:8888/user-service/default
curl.exe http://localhost:8888/notification-service/default
curl.exe http://localhost:8888/api-gateway/default
```

В ответе должны присутствовать property sources из `config-repo/<service>.yml` и общий `config-repo/application.yml`.

## Запуск тестов

```powershell
.\mvnw.cmd test
```

Тесты проверяют выдачу конфигурации для `user-service`, `notification-service` и `api-gateway`, включая общие настройки Eureka.

## Структура проекта

```text
config-server/
├── config-repo/
│   ├── application.yml
│   ├── api-gateway.yml
│   ├── notification-service.yml
│   └── user-service.yml
├── src/
│   ├── main/
│   │   ├── java/com/example/configserver/
│   │   │   └── ConfigServerApplication.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/com/example/configserver/
│           └── ConfigServerApplicationTests.java
├── pom.xml
├── README.md
└── .gitignore
```

## Связанные проекты

- **discovery-server** - Eureka Server для регистрации сервисов.
- **api-gateway** - маршрутизация запросов к микросервисам.
- **user-service** - REST API для управления пользователями.
- **notification-service** - обработка событий из Kafka и отправка email.
