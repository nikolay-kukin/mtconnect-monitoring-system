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
                        <ul style={{ listStyleType: "none", paddingLeft: 0, margin: 0 }}>
                            {visibleItems.map((di) => (
                                <li key={di.dataItemId}>
                                    {di.dataItemId}:{" "}
                                    <span style={{ color: "#F29766"}}>{di.value}</span>{" "}
                                    ({di.timestamp}) [{di.type}]
                                </li>
                            ))}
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