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
            throw new Error('Oturum süreniz doldu, lütfen tekrar giriş yapın.');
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
            const msg = (data && data.hata) ? data.hata : ('İşlem başarısız (HTTP ' + resp.status + ')');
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
    const icons = {
        success: 'bi-check-circle-fill',
        danger: 'bi-exclamation-triangle-fill',
        warning: 'bi-exclamation-circle-fill',
        info: 'bi-info-circle-fill'
    };
    const icon = icons[type] || icons.info;
    const el = document.createElement('div');
    el.className = `alert alert-${type} alert-dismissible fade show hotel-toast`;
    el.role = 'alert';
    el.innerHTML = `<i class="bi ${icon} mt-1"></i><div class="flex-grow-1">${esc(message)}</div><button type="button" class="btn-close" data-bs-dismiss="alert"></button>`;
    box.appendChild(el);
    setTimeout(() => {
        if (el.parentNode) el.remove();
    }, 5000);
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

function bugunISO() {
    const d = new Date();
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
}

function gunEkleISO(gun, bazISO = null) {
    const d = bazISO ? new Date(bazISO + 'T00:00:00') : new Date();
    d.setDate(d.getDate() + gun);
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
}

function geceHesapla(giris, cikis) {
    if (!giris || !cikis) return 0;
    const d1 = new Date(giris + 'T00:00:00');
    const d2 = new Date(cikis + 'T00:00:00');
    const diff = Math.round((d2 - d1) / 86400000);
    return diff > 0 ? diff : 0;
}

function tarihFormat(iso) {
    if (!iso) return '-';
    const parca = String(iso).substring(0, 10).split('-');
    if (parca.length !== 3) return iso;
    const aylar = ['Oca', 'Şub', 'Mar', 'Nis', 'May', 'Haz', 'Tem', 'Ağu', 'Eyl', 'Eki', 'Kas', 'Ara'];
    const ayAdi = aylar[parseInt(parca[1], 10) - 1] || parca[1];
    return `${parseInt(parca[2], 10)} ${ayAdi} ${parca[0]}`;
}

function tarihSaatFormat(val) {
    if (!val) return '-';
    const s = String(val).replace('T', ' ');
    return `${tarihFormat(s.substring(0, 10))} ${s.substring(11, 16)}`;
}

function setupDatePair(girisId, cikisId, geceBadgeId, varsayilanGirisGun = 1, varsayilanGece = 3) {
    const g = document.getElementById(girisId);
    const c = document.getElementById(cikisId);
    const badge = geceBadgeId ? document.getElementById(geceBadgeId) : null;
    if (!g || !c) return;

    const minBugun = bugunISO();
    g.min = minBugun;
    if (!g.value) g.value = gunEkleISO(varsayilanGirisGun);
    c.min = gunEkleISO(1, g.value);
    if (!c.value || c.value <= g.value) c.value = gunEkleISO(varsayilanGece, g.value);

    function guncelleGece() {
        const gece = geceHesapla(g.value, c.value);
        if (badge) {
            badge.innerHTML = `<i class="bi bi-moon-stars"></i> ${gece > 0 ? gece + ' Gece' : '-'}`;
        }
    }

    g.addEventListener('change', () => {
        if (g.value) {
            const minCikis = gunEkleISO(1, g.value);
            c.min = minCikis;
            if (!c.value || c.value <= g.value) {
                c.value = minCikis;
            }
        }
        guncelleGece();
    });

    c.addEventListener('change', guncelleGece);
    guncelleGece();
}

function tipLabel(tip) {
    if (!tip) return '-';
    const s = String(tip);
    return s.charAt(0).toUpperCase() + s.slice(1);
}

function gorevLabel(gorev) {
    const map = {
        resepsiyon: 'Resepsiyon',
        kat_gorevlisi: 'Kat Görevlisi',
        yonetici: 'Yönetici'
    };
    return map[gorev] || gorev || '-';
}

function rolLabel(rol) {
    const map = {
        YONETICI: 'Yönetici',
        RESEPSIYON: 'Resepsiyon',
        MISAFIR: 'Misafir'
    };
    return map[rol] || rol || '';
}

function durumLabel(durum) {
    const map = {
        bos: 'Müsait',
        dolu: 'Dolu',
        temizlikte: 'Temizlikte',
        bakimda: 'Bakımda',
        beklemede: 'Onay Bekliyor',
        onayli: 'Onaylandı',
        iptal: 'İptal',
        tamamlandi: 'Tamamlandı',
        GIRIS: 'Bugün Giriş',
        CIKIS: 'Bugün Çıkış'
    };
    return map[durum] || durum || '-';
}

function durumBadge(durum) {
    const map = {
        bos: { cls: 'bg-success-subtle text-success border border-success-subtle', icon: 'bi-check-circle' },
        onayli: { cls: 'bg-primary-subtle text-primary border border-primary-subtle', icon: 'bi-patch-check' },
        beklemede: { cls: 'bg-warning-subtle text-warning-emphasis border border-warning-subtle', icon: 'bi-hourglass-split' },
        dolu: { cls: 'bg-danger-subtle text-danger border border-danger-subtle', icon: 'bi-door-closed' },
        temizlikte: { cls: 'bg-info-subtle text-info-emphasis border border-info-subtle', icon: 'bi-stars' },
        bakimda: { cls: 'bg-secondary-subtle text-secondary border border-secondary-subtle', icon: 'bi-tools' },
        iptal: { cls: 'bg-dark-subtle text-dark border border-dark-subtle', icon: 'bi-x-circle' },
        tamamlandi: { cls: 'bg-success-subtle text-success border border-success-subtle', icon: 'bi-check2-all' },
        GIRIS: { cls: 'bg-primary-subtle text-primary border border-primary-subtle', icon: 'bi-box-arrow-in-right' },
        CIKIS: { cls: 'bg-warning-subtle text-warning-emphasis border border-warning-subtle', icon: 'bi-box-arrow-right' }
    };
    const cfg = map[durum] || { cls: 'bg-secondary-subtle text-secondary', icon: 'bi-dot' };
    return `<span class="badge ${cfg.cls} badge-durum"><i class="bi ${cfg.icon}"></i>${esc(durumLabel(durum))}</span>`;
}

function tierClass(tip) {
    const t = String(tip || '').toLowerCase();
    if (t.includes('suit')) return 'tier-suit';
    if (t.includes('deluxe')) return 'tier-deluxe';
    return 'tier-standart';
}

function setupNavbarUser() {
    const el = document.getElementById('navUser');
    if (el) {
        el.innerHTML = `<i class="bi bi-person-circle me-1"></i>${esc(API.getAdSoyad())} <span class="badge bg-warning text-dark ms-1">${esc(rolLabel(API.getRol()))}</span>`;
    }
    const btn = document.getElementById('btnLogout');
    if (btn) {
        btn.addEventListener('click', () => API.logout());
    }
}
