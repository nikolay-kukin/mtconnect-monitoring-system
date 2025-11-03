import { useState, useEffect } from 'react';

export default function DeviceFilterSettings({ device, onClose, onSave, initialSelected }) {
    const [selectedParams, setSelectedParams] = useState({});

    useEffect(() => {
        const init = {};
        device.dataItems.forEach((di) => {
            init[di.dataItemId] = initialSelected?.[di.dataItemId] ?? true;
        });
        setSelectedParams(init);
    }, [device, initialSelected]);

    const toggleParam = (id) => {
        setSelectedParams((prev) => ({ ...prev, [id]: !prev[id] }));
    };

    const selectAll = () => {
        const all = {};
        device.dataItems.forEach((di) => (all[di.dataItemId] = true));
        setSelectedParams(all);
    };

    const deselectAll = () => {
        const none = {};
        device.dataItems.forEach((di) => (none[di.dataItemId] = false));
        setSelectedParams(none);
    };

    const handleSave = () => {
        onSave(selectedParams);
        onClose();
    };

    return (
        <div
            style={{
                position: 'fixed',
                top: '20%',
                left: '30%',
                width: '40%',
                background: '#f9f9f9',
                border: '1px solid #ccc',
                borderRadius: 8,
                padding: '1em',
                zIndex: 1000,
                fontFamily: "'JetBrains Mono', monospace",
                boxShadow: '0 2px 5px rgba(0,0,0,0.1)',
            }}
        >
            <h3 style={{ marginTop: 0 }}>{device.name} — Настройки отображения</h3>

            <div
                style={{
                    maxHeight: '300px',
                    overflowY: 'auto',
                    border: '1px solid #ddd',
                    padding: '0.5em',
                    borderRadius: 4,
                    marginBottom: '0.5em',
                    background: '#fff',
                }}
            >
                {device.dataItems.map((di) => (
                    <div key={di.dataItemId} style={{ marginBottom: '4px' }}>
                        <label style={{ cursor: 'pointer' }}>
                            <input
                                type="checkbox"
                                checked={selectedParams[di.dataItemId] ?? false}
                                onChange={(e) =>
                                    setSelectedParams((prev) => ({
                                        ...prev,
                                        [di.dataItemId]: e.target.checked,
                                    }))
                                }
                                style={{ marginRight: 6 }}
                            />
                            {di.dataItemId}
                        </label>
                    </div>
                ))}
            </div>

            <div style={{ marginBottom: '0.5em' }}>
                <button
                    onClick={selectAll}
                    style={{
                        marginTop: 8,
                        marginRight: 8,
                        padding: '6px 12px',
                        fontFamily: "'JetBrains Mono', monospace",
                        cursor: 'pointer',
                        borderRadius: 4,
                        border: '1px solid #000',   // черная рамка
                        backgroundColor: '#e0e0e0', // светло-серый фон
                        color: '#000',              // черный текст
                    }}
                >
                    Показать все
                </button>
                <button
                    onClick={deselectAll}
                    style={{
                        marginTop: 8,
                        marginRight: 8,
                        padding: '6px 12px',
                        fontFamily: "'JetBrains Mono', monospace",
                        cursor: 'pointer',
                        borderRadius: 4,
                        border: '1px solid #000',   // черная рамка
                        backgroundColor: '#e0e0e0', // светло-серый фон
                        color: '#000',              // черный текст
                    }}
                >
                    Скрыть все
                </button>
            </div>

            <div>
                <button
                    onClick={handleSave}
                    style={{
                        marginTop: 8,
                        marginRight: 8,
                        padding: '6px 12px',
                        fontFamily: "'JetBrains Mono', monospace",
                        cursor: 'pointer',
                        borderRadius: 4,
                        border: '1px solid #000',   // черная рамка
                        backgroundColor: '#e0e0e0', // светло-серый фон
                        color: '#000',              // черный текст
                    }}
                >
                    Сохранить
                </button>
                <button
                    onClick={onClose}
                    style={{
                        marginTop: 8,
                        marginRight: 8,
                        padding: '6px 12px',
                        fontFamily: "'JetBrains Mono', monospace",
                        cursor: 'pointer',
                        borderRadius: 4,
                        border: '1px solid #000',   // черная рамка
                        backgroundColor: '#e0e0e0', // светло-серый фон
                        color: '#000',              // черный текст
                    }}
                >
                    Отмена
                </button>
            </div>
        </div>
    );
}