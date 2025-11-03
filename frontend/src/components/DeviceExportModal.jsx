import { useState } from 'react';
import { exportDeviceExcel } from '../api/sourceApi';

export default function DeviceExportModal({ device, onClose }) {
    const [deviceUuid, setDeviceUuid] = useState(device?.uuid || '');
    const [startTime, setStartTime] = useState('');
    const [endTime, setEndTime] = useState('');
    const [loading, setLoading] = useState(false);

    const handleDownload = async () => {
        if (!deviceUuid || !startTime || !endTime) {
            alert('Заполните все поля');
            return;
        }

        setLoading(true);
        try {
            const parseToUtcMillis = (dateString) => {
                const [datePart, timePart] = dateString.split(", ");
                const [day, month, year] = datePart.split(".").map(Number);
                const [hour, minute, secondMs] = timePart.split(":");
                const [second, ms] = secondMs.split(".").map(Number);
                const localDate = new Date(year, month - 1, day, hour, minute, second, ms);
                return localDate.getTime();
            };

            const startMillis = parseToUtcMillis(startTime);
            const endMillis = parseToUtcMillis(endTime);

            const blob = await exportDeviceExcel({ deviceUuid, startTime: startMillis, endTime: endMillis });

            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `export_${deviceUuid}.xlsx`;
            a.click();
            window.URL.revokeObjectURL(url);
        } catch (err) {
            console.error('❌ Export failed', err);
            alert('Ошибка при экспорте');
        } finally {
            setLoading(false);
        }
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
            <h3 style={{ marginTop: 0 }}>Экспорт данных устройства</h3>

            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5em', marginBottom: '0.5em' }}>
                <input
                    placeholder="Device UUID"
                    value={deviceUuid}
                    onChange={e => setDeviceUuid(e.target.value)}
                    style={{
                        padding: '6px 8px',
                        fontFamily: 'inherit',
                        fontSize: '1rem',
                        border: '1px solid #ccc',
                        borderRadius: 4,
                    }}
                />
                <input
                    placeholder="Start Time (dd.MM.yyyy, HH:mm:ss.SSS)"
                    value={startTime}
                    onChange={e => setStartTime(e.target.value)}
                    style={{
                        padding: '6px 8px',
                        fontFamily: 'inherit',
                        fontSize: '1rem',
                        border: '1px solid #ccc',
                        borderRadius: 4,
                    }}
                />
                <input
                    placeholder="End Time (dd.MM.yyyy, HH:mm:ss.SSS)"
                    value={endTime}
                    onChange={e => setEndTime(e.target.value)}
                    style={{
                        padding: '6px 8px',
                        fontFamily: 'inherit',
                        fontSize: '1rem',
                        border: '1px solid #ccc',
                        borderRadius: 4,
                    }}
                />
            </div>

            <div>
                <button
                    onClick={handleDownload}
                    disabled={loading}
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
                    Скачать Excel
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