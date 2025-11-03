const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:8080/api';
const FALLBACK_BASE = 'http://localhost:8080/api';

// Это на время разработки чтобы вне докера поднимать пока фронт пишем
async function fetchWithFallback(url, options) {
    try {
        const res = await fetch(url, options);
        if (!res.ok) throw new Error(`Status ${res.status}`);
        return res;
    } catch (err) {
        console.warn(`Primary API failed (${url}): ${err.message}. Trying fallback...`);
        const fallbackUrl = url.replace(API_BASE, FALLBACK_BASE);
        const fallbackRes = await fetch(fallbackUrl, options);
        if (!fallbackRes.ok) {
            const text = await fallbackRes.text();
            console.error('Fallback API failed:', text);
            throw new Error(text || 'Failed to fetch from fallback API');
        }
        return fallbackRes;
    }
}

export async function exportShiftReport({ operatorName, startTime, endTime }) {
    const res = await fetchWithFallback(`${API_BASE}/report/shift`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            operatorName,
            startTime,
            endTime
        }),
    });

    if (!res.ok) {
        const text = await res.text();
        throw new Error(`Ошибка при получении отчета: ${text}`);
    }

    const blob = await res.blob();
    return blob;
}

export async function exportDeviceExcel({ deviceUuid, startTime, endTime }) {
    const res = await fetchWithFallback(`${API_BASE}/export/excel`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ deviceUuid, startTime, endTime }),
    });

    const blob = await res.blob();
    return blob;
}

export async function getCurrentConfig() {
    const res = await fetchWithFallback(`${API_BASE}/source/current`);
    return res.json();
}

export async function applyConfig(config) {
    const res = await fetchWithFallback(`${API_BASE}/source/configure`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(config),
    });

    return res.text();
}