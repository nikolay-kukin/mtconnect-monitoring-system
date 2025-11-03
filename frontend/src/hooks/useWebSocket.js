import { useEffect, useState, useRef } from 'react';

export default function useWebSocket() {
    const [data, setData] = useState({ deviceStreams: [] }); // всегда объект с массивом
    const [connected, setConnected] = useState(false); // 👈 добавили флаг
    const wsRef = useRef(null);

    const PRIMARY_WS = import.meta.env.VITE_WS_BASE;
    const FALLBACK_WS = 'ws://localhost:8080/ws/streams';

    // Проверка структуры данных
    const isValidStreamFormat = (obj) => {
        if (!obj || typeof obj !== 'object') return false;
        if (!Array.isArray(obj.deviceStreams)) return false;

        for (const device of obj.deviceStreams) {
            if (typeof device.name !== 'string' || typeof device.uuid !== 'string') return false;
            if (!Array.isArray(device.dataItems)) return false;

            for (const di of device.dataItems) {
                if (
                    typeof di.dataItemId !== 'string' ||
                    typeof di.value !== 'string' ||
                    typeof di.timestamp !== 'string' ||
                    typeof di.type !== 'string'
                )
                    return false;
            }
        }
        return true;
    };

    useEffect(() => {
        let wsUrl = PRIMARY_WS || FALLBACK_WS;
        let ws;

        const connect = (url) => {
            console.log('🔌 Connecting to WebSocket:', url);
            ws = new WebSocket(url);
            wsRef.current = ws;

            ws.onopen = () => {
                console.log('✅ WebSocket connected');
                setConnected(true); // 👈 фиксируем успешное подключение
            };

            ws.onmessage = (event) => {
                try {
                    const parsed = JSON.parse(event.data);

                    if (isValidStreamFormat(parsed)) {
                        setData(parsed);
                        console.log('🔹 Received streams:', parsed.deviceStreams.length, 'devices');
                    } else {
                        console.error('❌ WS received data with unexpected format:', parsed);
                    }
                } catch (e) {
                    console.error('❌ Invalid JSON from WS:', event.data);
                }
            };

            ws.onerror = (err) => {
                console.error('❌ WebSocket error:', err);
                setConnected(false);
                if (url === PRIMARY_WS) {
                    console.warn('⚠️ Trying fallback WebSocket...');
                    connect(FALLBACK_WS);
                }
            };

            ws.onclose = () => {
                console.log('❌ WebSocket closed');
                setConnected(false);
            };
        };

        connect(wsUrl);

        return () => {
            if (wsRef.current && wsRef.current.readyState === WebSocket.OPEN) {
                wsRef.current.close();
            }
        };
    }, [PRIMARY_WS]);

    // 👇 Возвращаем теперь объект, а не только data
    return { data, connected };
}