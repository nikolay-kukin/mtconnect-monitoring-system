import ShiftPanel from '../components/ShiftPanel';
import ConfigForm from '../components/ConfigForm';
import DeviceList from '../components/DeviceList';
import useWebSocket from '../hooks/useWebSocket';
import { useState } from 'react';

export default function Dashboard() {
    const { data: streams, connected } = useWebSocket();
    const [resetFiltersSignal, setResetFiltersSignal] = useState(0);

    return (
        <div style={{ padding: '1em' }}>
            <h1
                style={{
                    fontFamily: "'JetBrains Mono', blood",
                    fontSize: '2rem',
                    fontWeight: 900,
                    color: '#000',
                }}
            >
                Панель мониторинга MTConnect
            </h1>
            <ShiftPanel isConnected={connected} />
            <ConfigForm onApplied={() => setResetFiltersSignal((prev) => prev + 1)} />
            <DeviceList streams={streams} resetFiltersSignal={resetFiltersSignal} />
        </div>
    );
}