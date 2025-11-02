import { useState } from 'react';
import { getCurrentConfig, applyConfig } from '../api/sourceApi';

export default function ConfigForm() {
    const [config, setConfig] = useState({
        host: '192.168.1.3',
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
            alert('Failed to load config');
        }
    };

    const handleApplyConfig = async () => {
        try {
            await applyConfig(config);
            // Просто обновляем состояние, не показываем alert
            console.log('Config applied successfully');
        } catch (e) {
            console.error(e);
        }
    };

    return (
        <div>
            <h2>Source Configuration</h2>
            <div>
                <label>Host: </label>
                <input name="host" value={config.host} onChange={handleChange} />
            </div>
            <div>
                <label>Port: </label>
                <input name="port" value={config.port} onChange={handleChange} type="number" />
            </div>
            <div>
                <label>Path: </label>
                <input name="path" value={config.path} onChange={handleChange} />
            </div>
            <div>
                <label>Interval: </label>
                <input name="intervalSec" value={config.intervalSec} onChange={handleChange} type="number" />
            </div>
            <button onClick={handleGetConfig}>Get Current Config</button>
            <button onClick={handleApplyConfig}>Apply Config</button>
        </div>
    );
}