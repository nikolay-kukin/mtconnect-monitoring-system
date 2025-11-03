import { useState, useEffect } from 'react';
import { exportShiftReport } from '../api/sourceApi';

export default function ShiftPanel({ isConnected }) {
    const [shiftStart, setShiftStart] = useState(null);
    const [shiftInitialized, setShiftInitialized] = useState(false);
    const [elapsed, setElapsed] = useState('00:00:00');
    const [showModal, setShowModal] = useState(false);

    useEffect(() => {
        if (isConnected && !shiftInitialized) {
            const now = new Date();
            setShiftStart(now);
            setShiftInitialized(true);
        }
    }, [isConnected, shiftInitialized]);

    useEffect(() => {
        if (!shiftStart) return;
        const interval = setInterval(() => {
            const diff = Date.now() - shiftStart.getTime();
            const totalSeconds = Math.floor(diff / 1000);
            const h = String(Math.floor(totalSeconds / 3600)).padStart(2, '0');
            const m = String(Math.floor((totalSeconds % 3600) / 60)).padStart(2, '0');
            const s = String(totalSeconds % 60).padStart(2, '0');
            setElapsed(`${h}:${m}:${s}`);
        }, 1000);
        return () => clearInterval(interval);
    }, [shiftStart]);

    const fullFormatted = shiftStart
        ? `${shiftStart.toLocaleString('ru-RU', {
            day: '2-digit',
            month: '2-digit',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit',
            second: '2-digit',
            hour12: false,
        })}.${String(shiftStart.getMilliseconds()).padStart(3, '0')}`
        : '—';

    return (
        <div
            style={{
                marginBottom: '1em',
                padding: '1em',
                border: '1px solid #ccc',
                borderRadius: 8,
                fontFamily: "'JetBrains Mono', monospace",
                fontSize: '1rem', // единый размер шрифта для всего компонента
                background: '#f9f9f9',
                boxShadow: '0 2px 5px rgba(0,0,0,0.1)',
            }}
        >
            <h3>Текущая смена</h3>
            <div style={{ marginBottom: 6 }}>Начало смены: <strong>{fullFormatted}</strong></div>
            <div style={{ marginBottom: 10 }}>Время работы: <strong>{elapsed}</strong></div>

            <button
                style={{
                    marginTop: 8,
                    padding: '6px 12px',
                    fontFamily: "'JetBrains Mono', monospace",
                    cursor: shiftStart ? 'pointer' : 'not-allowed',
                    borderRadius: 4,
                    border: '1px solid #000',   // черная рамка
                    backgroundColor: '#e0e0e0', // светло-серый фон
                    color: '#000',              // черный текст
                }}
                disabled={!shiftStart}
                onClick={() => setShowModal(true)}
            >
                Сформировать отчет по смене
            </button>

            {showModal && (
                <ShiftReportModal
                    startDate={shiftStart}
                    onClose={() => setShowModal(false)}
                />
            )}
        </div>
    );
}

// Вспомогательная функция
const parseToUtcMillis = (dateString) => {
    const [datePart, timePart] = dateString.split(', ');
    const [day, month, year] = datePart.split('.').map(Number);
    const [hour, minute, secondMs] = timePart.split(':');
    const [second, ms] = secondMs.split('.').map(Number);
    return new Date(year, month - 1, day, hour, minute, second, ms).getTime();
};

// Модальное окно оставляем без изменений
function ShiftReportModal({ startDate, onClose }) {
    const formatForDisplay = (date) =>
        `${date.toLocaleString('ru-RU', {
            day: '2-digit',
            month: '2-digit',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit',
            second: '2-digit',
            hour12: false,
        })}.${String(date.getMilliseconds()).padStart(3, '0')}`;

    const [operator, setOperator] = useState('');
    const [startTimeStr, setStartTimeStr] = useState(formatForDisplay(startDate));
    const [endTimeStr, setEndTimeStr] = useState(formatForDisplay(new Date()));
    const [loading, setLoading] = useState(false);

    const handleDownload = async () => {
        setLoading(true);
        try {
            const startMillis = parseToUtcMillis(startTimeStr);
            const endMillis = parseToUtcMillis(endTimeStr);

            const blob = await exportShiftReport({
                operatorName: operator || 'Оператор',
                startTime: startMillis,
                endTime: endMillis,
            });

            const url = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `shift-report-${operator || 'operator'}.pdf`;
            a.click();
            a.remove();
        } catch (err) {
            alert('Ошибка при формировании отчета: ' + err.message);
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
                background: '#fff',
                border: '1px solid #ccc',
                borderRadius: 8,
                padding: '1em',
                zIndex: 1000,
                fontFamily: "'JetBrains Mono', monospace",
                fontSize: '1rem',
                boxShadow: '0 4px 12px rgba(0,0,0,0.15)',
            }}
        >
            <h3>Отчет по смене</h3>

            <label>Оператор:</label>
            <input
                type="text"
                value={operator}
                onChange={(e) => setOperator(e.target.value)}
                style={{
                    width: '100%',
                    marginBottom: 8,
                    fontFamily: 'inherit',   // наследуем JetBrains Mono
                    fontSize: 'inherit',     // наследуем единый размер шрифта
                }}
            />

            <label>Начало смены (dd.MM.yyyy, HH:mm:ss.SSS):</label>
            <input
                type="text"
                value={startTimeStr}
                onChange={(e) => setStartTimeStr(e.target.value)}
                style={{
                    width: '100%',
                    marginBottom: 8,
                    fontFamily: 'inherit',   // наследуем JetBrains Mono
                    fontSize: 'inherit',     // наследуем единый размер шрифта
                }}
            />

            <label>Окончание смены (dd.MM.yyyy, HH:mm:ss.SSS):</label>
            <input
                type="text"
                value={endTimeStr}
                onChange={(e) => setEndTimeStr(e.target.value)}
                style={{
                    width: '100%',
                    marginBottom: 8,
                    fontFamily: 'inherit',   // наследуем JetBrains Mono
                    fontSize: 'inherit',     // наследуем единый размер шрифта
                }}
            />

            <div>
                <button onClick={handleDownload} disabled={loading} style={{ padding: '6px 12px' }}>
                    {loading ? 'Формируется...' : 'Скачать PDF'}
                </button>
                <button style={{ marginLeft: 10, padding: '6px 12px' }} onClick={onClose}>
                    Отмена
                </button>
            </div>
        </div>
    );
}