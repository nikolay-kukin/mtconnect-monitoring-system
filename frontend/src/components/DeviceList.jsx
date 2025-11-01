export default function DeviceList({ streams }) {
    if (!streams) return <p>No data yet...</p>;

    return (
        <div>
            <h2>Devices</h2>
            {streams.deviceStreams.map((d) => (
                <div key={d.uuid} style={{ border: '1px solid #ccc', margin: '1em', padding: '0.5em' }}>
                    <strong>{d.name}</strong> ({d.uuid})
                    <ul>
                        {d.dataItems.map((di) => (
                            <li key={di.dataItemId}>
                                {di.dataItemId}: {di.value} ({di.timestamp})
                            </li>
                        ))}
                    </ul>
                </div>
            ))}
        </div>
    );
}