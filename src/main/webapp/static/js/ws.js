const EXPIRED_KEY = 'viewExpiredReloadAt';

window.faces?.ajax?.addOnError((e) => {
    if (e.status !== 'serverError' || !/ViewExpiredException/.test(e.description ?? '')) return;
    try {
        const last = Number(sessionStorage.getItem(EXPIRED_KEY) ?? 0);
        if (Date.now() - last < 5000) return;
        sessionStorage.setItem(EXPIRED_KEY, String(Date.now()));
    } catch {}
    location.reload();
});


const ctx = document.querySelector('meta[name="ctx"]')?.content ?? '';
const proto = location.protocol === 'https:' ? 'wss://' : 'ws://';

let attempt = 0;
let everConnected = false;
let timer = null;

function reload() {
    clearTimeout(timer);
    timer = setTimeout(() => window.reloadHistory?.(), 150);
}

function connect() {
    const nonce = crypto.randomUUID().replaceAll('-', '');
    const ws = new WebSocket(`${proto}${location.host}${ctx}/ws?n=${nonce}`);

    ws.onopen = () => {
        attempt = 0;
        if (everConnected) reload();
        everConnected = true;
    };
    ws.onmessage = (e) => {
        try {
            if (JSON.parse(e.data).type === 'changed') reload();
        } catch {}
    };
    ws.onclose = () => {
        const delay = Math.min(30000, 500 * 2 ** attempt++) + Math.random() * 300;
        setTimeout(connect, delay);
    };
}

connect();