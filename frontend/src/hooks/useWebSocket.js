import { useEffect, useState, useRef } from 'react';

export default function useWebSocket() {
    const [data, setData] = useState(null);
    const wsRef = useRef(null);

    const PRIMARY_WS = import.meta.env.VITE_WS_BASE;
    const FALLBACK_WS = 'ws://localhost:8080/ws/streams';

    useEffect(() => {
        let wsUrl = PRIMARY_WS || FALLBACK_WS;
        let ws;

        const connect = (url) => {
            console.log('🔌 Connecting to WebSocket:', url);
            ws = new WebSocket(url);
            wsRef.current = ws;

            ws.onmessage = (event) => {
                try {
                    setData(JSON.parse(event.data));
                } catch (e) {
                    console.error('Invalid JSON from WS:', event.data);
                }
            };

            ws.onerror = (err) => {
                console.error('WebSocket error:', err);
                if (url === PRIMARY_WS) {
                    console.warn('Trying fallback WebSocket...');
                    connect(FALLBACK_WS); // переключаемся на fallback
                }
            };

            ws.onclose = () => console.log('WebSocket closed');
        };

        connect(wsUrl);

        return () => {
            if (wsRef.current && wsRef.current.readyState === WebSocket.OPEN) {
                wsRef.current.close();
            }
        };
    }, [PRIMARY_WS]);

    return data;
}