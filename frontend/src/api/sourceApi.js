const API_BASE = 'http://localhost:8080/api/source';

export async function getCurrentConfig() {
    const res = await fetch(`${API_BASE}/current`);
    if (!res.ok) throw new Error('Failed to get config');
    return res.json();
}

export async function applyConfig(config) {
    const res = await fetch(`${API_BASE}/configure`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(config),
    });

    if (!res.ok) {
        const text = await res.text();
        console.error('Apply config failed:', text);
        throw new Error(text || 'Failed to apply config');
    }

    return res.text();
};