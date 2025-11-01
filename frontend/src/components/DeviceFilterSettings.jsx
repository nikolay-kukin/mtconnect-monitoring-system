import { useState, useEffect } from 'react';

export default function DeviceFilterSettings({ device, onClose, onSave, initialSelected }) {
    const [selectedParams, setSelectedParams] = useState({});

    // Инициализация состояния при первом подключении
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
        <div style={{ position: 'fixed', top: '20%', left: '30%', background: '#fff', border: '1px solid #ccc', padding: '1em', zIndex: 1000 }}>
            <h3>{device.name} — Настройки отображения</h3>
            <div style={{ maxHeight: '300px', overflowY: 'auto' }}>
                {device.dataItems.map((di) => (
                    <div key={di.dataItemId}>
                        <label>
                            <input
                                type="checkbox"
                                checked={selectedParams[di.dataItemId] ?? false}
                                onChange={(e) => {
                                    setSelectedParams((prev) => ({
                                        ...prev,
                                        [di.dataItemId]: e.target.checked,
                                    }));
                                }}
                            />
                            {di.dataItemId}
                        </label>
                    </div>
                ))}
            </div>
            <div style={{ marginTop: '0.5em' }}>
                <button onClick={selectAll}>Показать все</button>
                <button onClick={deselectAll}>Скрыть все</button>
            </div>
            <div style={{ marginTop: '0.5em' }}>
                <button onClick={handleSave}>Сохранить</button>
                <button onClick={onClose}>Отмена</button>
            </div>
        </div>
    );
}