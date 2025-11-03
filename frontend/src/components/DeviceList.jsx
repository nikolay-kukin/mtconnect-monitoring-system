import { useState, useEffect } from 'react';
import DeviceFilterSettings from './DeviceFilterSettings';
import DeviceExportModal from "./DeviceExportModal";

export default function DeviceList({ streams, resetFiltersSignal }) {
    const [filters, setFilters] = useState({}); // { [uuid]: { dataItemId: true/false } }
    const [editingDevice, setEditingDevice] = useState(null);
    const [exportingDevice, setExportingDevice] = useState(null);

    useEffect(() => setFilters({}), [resetFiltersSignal]);

    useEffect(() => console.log('🔹 Received streams:', streams), [streams]);

    if (!streams?.deviceStreams?.length) return <p>Данных пока нет...</p>;

    const handleSaveFilter = (uuid, selectedParams) => {
        setFilters((prev) => ({ ...prev, [uuid]: selectedParams }));
    };

    return (
        <div>
            <h2
                style={{
                    fontFamily: "'JetBrains Mono', blood",
                    fontSize: '1.8rem',
                    fontWeight: 900,
                    marginBottom: '0.5em',
                }}
            >
                Подключенные устройства
            </h2>
            {streams.deviceStreams.map((d) => {
                const deviceFilter = filters[d.uuid];
                const visibleItems = d.dataItems.filter((di) =>
                    deviceFilter ? deviceFilter[di.dataItemId] : true
                );

                return (
                    <div
                        key={d.uuid}
                        style={{
                            border: '1px solid #ccc',
                            borderRadius: 8,
                            padding: '1em',
                            marginBottom: '1em',
                            fontFamily: "'JetBrains Mono', monospace",
                            background: '#f9f9f9',
                            boxShadow: '0 2px 5px rgba(0,0,0,0.1)',
                        }}
                    >
                        {/* Имя устройства как подзаголовок */}
                        <h3 style={{ marginTop: 0, marginBottom: 8 }}>{d.name}</h3>
                        <div style={{ marginBottom: 8, color: '#555' }}>UUID: {d.uuid}</div>

                        {/* Кнопки на отдельной линии */}
                        <div style={{ marginBottom: 12 }}>
                            <button
                                onClick={() => setEditingDevice(d)}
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
                                Настройка отображения
                            </button>
                            <button
                                onClick={() => setExportingDevice(d)}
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
                                Экспорт в Excel
                            </button>
                        </div>

                        {/* Дата / значения как раньше */}
                        <ul style={{ listStyleType: 'none', paddingLeft: 0, margin: 0 }}>
                            {visibleItems.map((di) => {
                                const tsNumber = Number(di.timestamp);
                                const date = new Date(tsNumber);
                                const fullFormatted = !isNaN(date.getTime())
                                    ? `${date.toLocaleString("ru-RU", {
                                        day: "2-digit",
                                        month: "2-digit",
                                        year: "numeric",
                                        hour: "2-digit",
                                        minute: "2-digit",
                                        second: "2-digit",
                                        hour12: false
                                    })}.${String(date.getMilliseconds()).padStart(3, "0")}`
                                    : "Invalid Date";

                                return (
                                    <li key={di.dataItemId} style={{ marginBottom: "4px" }}>
                                        <span style={{ color: "#1F4E79", fontWeight: 500 }}>{di.dataItemId}</span>:{" "}
                                        <span style={{ color: "#F29766", fontWeight: 400 }}>{di.value}</span>{" "}
                                        (<span style={{ color: "#3C763D", fontWeight: 400 }}>{fullFormatted}</span>){" "}
                                        [<span style={{ color: "#7F7F7F", fontWeight: 400 }}>{di.type}</span>]
                                    </li>
                                );
                            })}
                        </ul>
                    </div>
                );
            })}

            {editingDevice && (
                <DeviceFilterSettings
                    device={editingDevice}
                    initialSelected={filters[editingDevice.uuid]}
                    onClose={() => setEditingDevice(null)}
                    onSave={(selected) => handleSaveFilter(editingDevice.uuid, selected)}
                />
            )}

            {exportingDevice && (
                <DeviceExportModal
                    device={exportingDevice}
                    onClose={() => setExportingDevice(null)}
                />
            )}
        </div>
    );
}