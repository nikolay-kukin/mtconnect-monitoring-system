import { useState } from 'react';
import { getCurrentConfig, applyConfig } from '../api/sourceApi';

export default function ConfigForm() {
    const [config, setConfig] = useState({
        host: 'host.docker.internal',
        port: 5050,
        path: '/current',
        intervalSec: 3,
    });

    const handleChange = (e) => {
        setConfig({ ...config, [e.target.name]: e.target.value });
    };

    const handleGetConfig = async () => {
        try {
            const cfg = await getCurrentConfig();
            setConfig(cfg);
        } catch (e) {
            alert('Не удалось загрузить конфигурацию');
        }
    };

    const handleApplyConfig = async () => {
        try {
            await applyConfig(config);
            console.log('Конфигурация применена');
        } catch (e) {
            console.error(e);
        }
    };

    return (
        <div
            style={{
                marginBottom: '1em',
                padding: '1em',
                border: '1px solid #ccc',
                borderRadius: 8,
                fontFamily: "'JetBrains Mono', monospace",
                background: '#f9f9f9',
                boxShadow: '0 2px 5px rgba(0,0,0,0.1)',
            }}
        >
            <h3>Настройки подключения к серверу MTConnect</h3>

            {[
                { label: 'Host', name: 'host', type: 'text' },
                { label: 'Port', name: 'port', type: 'number' },
                { label: 'Path', name: 'path', type: 'text' },
                { label: 'Interval (сек)', name: 'intervalSec', type: 'number' },
            ].map(({ label, name, type }) => (
                <div
                    key={name}
                    style={{
                        display: 'flex',
                        alignItems: 'center',
                        marginBottom: 8,
                    }}
                >
                    <label style={{ width: 120 }}>{label}:</label>
                    <input
                        name={name}
                        type={type}
                        value={config[name]}
                        onChange={handleChange}
                        style={{
                            flex: '1',
                            maxWidth: 250,
                            padding: '6px 8px',
                            fontFamily: 'inherit',
                            fontSize: '1rem',
                            border: '1px solid #ccc',
                            borderRadius: 4,
                        }}
                    />
                </div>
            ))}

            <div style={{ marginTop: 12 }}>
                <button
                    onClick={handleGetConfig}
                    style={{
                        marginTop: 8,
                        marginRight: 8,
                        padding: '6px 12px',
                        fontFamily: "'JetBrains Mono', monospace",
                        borderRadius: 4,
                        cursor: 'pointer',
                        border: '1px solid #000',   // черная рамка
                        backgroundColor: '#e0e0e0', // светло-серый фон
                        color: '#000',              // черный текст
                    }}
                >
                    Загрузить конфигурацию
                </button>
                <button
                    onClick={handleApplyConfig}
                    style={{
                        marginTop: 8,
                        marginRight: 8,
                        padding: '6px 12px',
                        fontFamily: "'JetBrains Mono', monospace",
                        borderRadius: 4,
                        cursor: 'pointer',
                        border: '1px solid #000',   // черная рамка
                        backgroundColor: '#e0e0e0', // светло-серый фон
                        color: '#000',              // черный текст
                    }}
                >
                    Применить конфигурацию
                </button>
            </div>
        </div>
    );
}
