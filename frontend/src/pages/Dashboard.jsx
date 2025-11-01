import ConfigForm from '../components/ConfigForm';
import DeviceList from '../components/DeviceList';
import useWebSocket from '../hooks/useWebSocket';

export default function Dashboard() {
    const streams = useWebSocket(`ws://${window.location.host}/ws/streams`);

    return (
        <div style={{ padding: '1em' }}>
            <h1>MTConnect Monitoring Dashboard</h1>
            <ConfigForm />
            <DeviceList streams={streams} />
        </div>
    );
}