import { useState, useEffect } from 'react';
import DeviceFilterSettings from './DeviceFilterSettings';

export default function DeviceList({ streams, resetFiltersSignal }) {
    const [filters, setFilters] = useState({}); // { [uuid]: { dataItemId: true/false } }
    const [editingDevice, setEditingDevice] = useState(null);

    // Сбрасываем фильтры при обновлении Source Config
    // resetFiltersSignal может быть просто счетчиком, увеличиваемый при обновлении
    useEffect(() => {
        setFilters({});
    }, [resetFiltersSignal]);

    if (!streams) return <p>No data yet...</p>;

    const handleSaveFilter = (uuid, selectedParams) => {
        setFilters((prev) => ({ ...prev, [uuid]: selectedParams }));
    };

    return (
        <div>
            <h2>Devices</h2>
            {streams.deviceStreams.map((d) => {
                const deviceFilter = filters[d.uuid];
                const visibleItems = d.dataItems.filter((di) => deviceFilter ? deviceFilter[di.dataItemId] : true);

                return (
                    <div key={d.uuid} style={{ border: '1px solid #ccc', margin: '1em', padding: '0.5em' }}>
                        <strong>{d.name}</strong> ({d.uuid})
                        <button style={{ marginLeft: '1em' }} onClick={() => setEditingDevice(d)}>
                            Настройка отображения
                        </button>
                        <ul style={{
                            listStyleType: "none",
                            paddingLeft: 0,
                            margin: 0,
                            fontFamily: "'JetBrains Mono', monospace"
                        }}>
                            {visibleItems.map((di) => {
                                const tsNumber = Number(di.timestamp);
                                const date = new Date(tsNumber);
                                let fullFormatted = "Invalid Date";

                                if (!isNaN(date.getTime())) {
                                    const formatted = date.toLocaleString("ru-RU", {
                                        day: "2-digit",
                                        month: "2-digit",
                                        year: "numeric",
                                        hour: "2-digit",
                                        minute: "2-digit",
                                        second: "2-digit",
                                        hour12: false
                                    });
                                    const ms = String(date.getMilliseconds()).padStart(3, "0");
                                    fullFormatted = `${formatted}.${ms}`;
                                }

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
        </div>
    );
}