# MTConnect Monitoring System

Spring Boot приложение для мониторинга MTConnect-источников. Система опрашивает источник данных, сохраняет потоковые значения в ClickHouse, передаёт актуальное состояние на frontend через WebSocket и позволяет выгружать Excel/PDF-отчёты.

## Возможности

- периодический опрос MTConnect endpoint `/current`;
- сохранение данных в ClickHouse;
- отображение текущего состояния устройств в React-интерфейсе;
- настройка отображаемых параметров по устройствам;
- экспорт raw data в Excel;
- PDF-отчёт по смене.

## Стек

- Java 17, Spring Boot, Gradle
- ClickHouse
- WebSocket, REST API, Swagger
- React, Vite
- Docker Compose

## Требования

- JDK 17, если запускаете simulator jar локально;
- Docker и Docker Compose;
- Gradle wrapper из репозитория для локальной сборки без Docker.

## Переменные окружения

Создайте локальный `.env` из примера:

```bash
cp .env.example .env
```

`.env` содержит локальные порты, имена контейнеров и демонстрационный пароль ClickHouse. Файл не должен попадать в Git.

## Запуск

1. Запустите MTConnect-симулятор на host-машине:

```bash
java -jar simulator/mtconnect-simulator-0.0.1.jar --server.port=5050
```

После запуска simulator endpoints доступны на одном порту:

```text
http://localhost:5050/probe
http://localhost:5050/current
http://localhost:5050/assets/tools
http://localhost:5050/assets/programs
```

Jar симулятора оставлен в репозитории как демонстрационный артефакт. Исходный код указан в отдельном проекте [FauxNucMTConnectSimulator](https://github.com/lectorem-dev/FauxNucMTConnectSimulator.git).

2. Запустите систему:

```bash
docker compose up --build
```

3. В форме настройки источника используйте:

```text
host: host.docker.internal
port: 5050
path: /current
```

`host.docker.internal` нужен, чтобы backend-контейнер мог обратиться к симулятору, запущенному на host-машине.

## Основные адреса

- Frontend: `http://localhost:3000`
- Backend Swagger UI: `http://localhost:8080/swagger-ui.html`
- ClickHouse UI: `http://localhost:5521`
- MTConnect simulator: `http://localhost:5050/current`

## Скриншоты

![Скриншот работы MTConnect симулятора](doc/simulator-current.png)
![Система в Docker](doc/docker.png)
![Скриншот веб-интерфейса ClickHouse](doc/clickhouse-ui.png)
![Панель мониторинга MTConnect](doc/Панель-мониторинга-MTConnect.png)
![Подключенные устройства 1](doc/Подключенные-устройства-1.png)
![Настройки отображения](doc/Настройки-отображения.png)
![Подключенные устройства 2](doc/Подключенные-устройства-2.png)
![Экспорт данных устройства](doc/Экспорт-данных-устройства.png)
![Экспорт в Excel](doc/Экспорт-Excel.png)
![Отчет по смене](doc/Отчет-по-смене.png)
![Отчет по смене пример](doc/shift-report-Lectorem.png)

## Ограничения текущей версии

- симулятор запускается отдельно от основного Docker Compose;
- frontend и backend рассчитаны на локальный демонстрационный запуск;
- авторизация и управление пользователями не реализованы;
- поддержка других XML-форматов требует адаптации парсинга.
