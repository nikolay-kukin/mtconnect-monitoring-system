# MTConnectMonitoringSystem

Простой прототип мониторинга MTConnect-источника с WebSocket и минимальной фронт-страницей.

## Как собрать и запустить

Docker с платформой

```bash
docker compose up --build
```

Симулятор в качестве источника данных 
`ipconfig getifaddr en0` чтобы понять как обратиться к нему из докера

```bash
java -jar simulator/mtconnect-simulator-0.0.1.jar
```