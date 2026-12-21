const API = {
    getToken() {
        return localStorage.getItem('otel_token');
    },
    getRol() {
        return localStorage.getItem('otel_rol');
    },
    getAdSoyad() {
        return localStorage.getItem('otel_ad_soyad') || '';
    },
    saveAuth(auth) {
        localStorage.setItem('otel_token', auth.token);
        localStorage.setItem('otel_rol', auth.rol);
        localStorage.setItem('otel_ad_soyad', auth.adSoyad);
        localStorage.setItem('otel_kullanici', auth.kullaniciAdi);
    },
    clearAuth() {
        localStorage.removeItem('otel_token');
        localStorage.removeItem('otel_rol');
        localStorage.removeItem('otel_ad_soyad');
        localStorage.removeItem('otel_kullanici');
    },
    logout() {
        this.clearAuth();
        window.location.href = '/index.html';
    },
    requireRole(allowedRoles) {
        const token = this.getToken();
        const rol = this.getRol();
        if (!token || !allowedRoles.includes(rol)) {
            window.location.href = '/index.html';
            return false;
        }
        return true;
    },
    redirectByRole(rol) {
        if (rol === 'YONETICI') window.location.href = '/yonetici.html';
        else if (rol === 'RESEPSIYON') window.location.href = '/resepsiyon.html';
        else window.location.href = '/misafir.html';
    },
    async request(url, options = {}) {
        const headers = Object.assign({ 'Content-Type': 'application/json' }, options.headers || {});
        const token = this.getToken();
        if (token) {
            headers['Authorization'] = 'Bearer ' + token;
        }
        const resp = await fetch(url, { ...options, headers });
        if (resp.status === 401 && !url.includes('/api/auth/login')) {
            this.clearAuth();
            window.location.href = '/index.html';
            throw new Error('Oturum sureniz doldu, lutfen tekrar giris yapin.');
        }
        if (resp.status === 204) {
            return null;
        }
        const text = await resp.text();
        let data = null;
        try {
            data = text ? JSON.parse(text) : null;
        } catch {
            data = { hata: text };
        }
        if (!resp.ok) {
            const msg = (data && data.hata) ? data.hata : ('Islem basarisiz (HTTP ' + resp.status + ')');
            throw new Error(msg);
        }
        return data;
    },
    get(url) {
        return this.request(url, { method: 'GET' });
    },
    post(url, body) {
        return this.request(url, { method: 'POST', body: body !== undefined ? JSON.stringify(body) : undefined });
    },
    put(url, body) {
        return this.request(url, { method: 'PUT', body: body !== undefined ? JSON.stringify(body) : undefined });
    },
    del(url) {
        return this.request(url, { method: 'DELETE' });
    }
};

function showAlert(message, type = 'danger') {
    let box = document.getElementById('alertBox');
    if (!box) {
        box = document.createElement('div');
        box.id = 'alertBox';
        document.body.appendChild(box);
    }
    const el = document.createElement('div');
    el.className = `alert alert-${type} alert-dismissible fade show shadow-sm`;
    el.role = 'alert';
    el.innerHTML = `${esc(message)}<button type="button" class="btn-close" data-bs-dismiss="alert"></button>`;
    box.appendChild(el);
    setTimeout(() => el.remove(), 5000);
}

function esc(str) {
    if (str === null || str === undefined) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function paraFormat(val) {
    const num = Number(val || 0);
    return num.toLocaleString('tr-TR', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + ' TL';
}

function tarihSaatFormat(val) {
    if (!val) return '-';
    return String(val).replace('T', ' ').substring(0, 16);
}

function durumBadge(durum) {
    const map = {
        bos: 'success',
        onayli: 'primary',
        beklemede: 'warning text-dark',
        dolu: 'danger',
        temizlikte: 'info text-dark',
        bakimda: 'secondary',
        iptal: 'dark',
        tamamlandi: 'success',
        GIRIS: 'primary',
        CIKIS: 'warning text-dark'
    };
    const cls = map[durum] || 'secondary';
    return `<span class="badge bg-${cls} badge-durum">${esc(durum)}</span>`;
}

function setupNavbarUser() {
    const el = document.getElementById('navUser');
    if (el) {
        el.textContent = `${API.getAdSoyad()} (${API.getRol()})`;
    }
    const btn = document.getElementById('btnLogout');
    if (btn) {
        btn.addEventListener('click', () => API.logout());
    }
}
