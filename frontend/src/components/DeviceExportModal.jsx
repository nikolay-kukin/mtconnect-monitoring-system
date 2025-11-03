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
            // --- Конвертация локального времени в UTC millis ---
            const parseToUtcMillis = (dateString) => {
                const [datePart, timePart] = dateString.split(", ");
                const [day, month, year] = datePart.split(".").map(Number);
                const [hour, minute, secondMs] = timePart.split(":");
                const [second, ms] = secondMs.split(".").map(Number);

                // Создаём объект как локальное время
                const localDate = new Date(year, month - 1, day, hour, minute, second, ms);

                // Просто возвращаем UTC millis
                return localDate.getTime();
            };

            const startMillis = parseToUtcMillis(startTime);
            const endMillis = parseToUtcMillis(endTime);

            // --- Отправляем на бэк UTC миллисекунды ---
            const blob = await exportDeviceExcel({
                deviceUuid,
                startTime: startMillis,
                endTime: endMillis
            });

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
        <div style={{
            position: 'fixed', top: '20%', left: '30%', background: '#fff',
            border: '1px solid #ccc', padding: '1em', zIndex: 1000
        }}>
            <h3>Экспорт данных устройства</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5em' }}>
                <input placeholder="Device UUID" value={deviceUuid} onChange={e => setDeviceUuid(e.target.value)} />
                <input placeholder="Start Time (dd.MM.yyyy, HH:mm:ss.SSS)" value={startTime} onChange={e => setStartTime(e.target.value)} />
                <input placeholder="End Time (dd.MM.yyyy, HH:mm:ss.SSS)" value={endTime} onChange={e => setEndTime(e.target.value)} />
            </div>
            <div style={{ marginTop: '0.5em' }}>
                <button onClick={handleDownload} disabled={loading}>Скачать Excel</button>
                <button onClick={onClose} style={{ marginLeft: '1em' }}>Отмена</button>
            </div>
        </div>
    );
}