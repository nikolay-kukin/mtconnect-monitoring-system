import { useEffect, useState, useRef } from 'react';

export default function useWebSocket() {
    const [data, setData] = useState(null);
    const wsRef = useRef(null); // ссылка на WebSocket, чтобы проверять readyState

    // Автоматически определяем адрес backend'а
    const backendHost =
        import.meta.env.DEV
            ? 'localhost:8080' // dev — Spring Boot
            : window.location.host; // продакшн

    const wsUrl = `ws://${backendHost}/ws/streams`;

    useEffect(() => {
        console.log('🔌 Connecting to WebSocket:', wsUrl);

        // Проверяем, не создан ли уже WebSocket
        if (!wsRef.current || wsRef.current.readyState === WebSocket.CLOSED) {
            const ws = new WebSocket(wsUrl);
            wsRef.current = ws;

            ws.onmessage = (event) => {
                try {
                    setData(JSON.parse(event.data));
                } catch (e) {
                    console.error('Invalid JSON from WS:', event.data);
                }
            };

            ws.onerror = (err) => console.error('WebSocket error:', err);
            ws.onclose = () => console.log('WebSocket closed');
        }

        // Очистка при размонтировании или повторном вызове useEffect
        return () => {
            if (wsRef.current && wsRef.current.readyState === WebSocket.OPEN) {
                wsRef.current.close();
            }
        };
    }, [wsUrl]);

    return data;
}