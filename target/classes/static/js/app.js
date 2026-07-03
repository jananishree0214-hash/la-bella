// ═══════════════════════════════
//  La Bella – API + Shared Utils
// ═══════════════════════════════

const BASE = '/api';

// ── Auth ──
const Auth = {
  save: (t, u) => { localStorage.setItem('lb_t', t); localStorage.setItem('lb_u', u); },
  token: ()    => localStorage.getItem('lb_t'),
  user:  ()    => localStorage.getItem('lb_u'),
  clear: ()    => { localStorage.removeItem('lb_t'); localStorage.removeItem('lb_u'); },
  check: ()    => { if (!localStorage.getItem('lb_t')) location.href = '/login.html'; }
};

// ── Fetch API wrapper ──
async function http(method, url, body) {
  const headers = { 'Content-Type': 'application/json' };
  const token = Auth.token();
  if (token) headers['Authorization'] = 'Bearer ' + token;
  const opts = { method, headers };
  if (body !== undefined) opts.body = JSON.stringify(body);
  try {
    const r = await fetch(BASE + url, opts);
    if (r.status === 401) { Auth.clear(); location.href = '/login.html'; return null; }
    const data = await r.json();
    if (!r.ok) throw new Error(data.error || data.message || 'Request failed');
    return data;
  } catch (e) { toast(e.message, 'error'); throw e; }
}

const api = {
  get:    url       => http('GET',    url),
  post:   (url, b)  => http('POST',   url, b),
  put:    (url, b)  => http('PUT',    url, b),
  del:    url       => http('DELETE', url),
};

// ── Helpers ──
const fmt = {
  inr: n  => '₹ ' + Number(n||0).toLocaleString('en-IN'),
  date: d => d ? new Date(d).toLocaleDateString('en-IN',{day:'2-digit',month:'short',year:'numeric'}) : '—',
  badge(s) {
    const map = { IN_PROGRESS:'badge-progress',PENDING:'badge-pending',READY:'badge-ready',DELIVERED:'badge-delivered',CANCELLED:'badge-cancelled' };
    const lbl = { IN_PROGRESS:'In Progress',PENDING:'Pending',READY:'Ready',DELIVERED:'Delivered',CANCELLED:'Cancelled' };
    return `<span class="badge ${map[s]||''}">${lbl[s]||s}</span>`;
  }
};

function toast(msg, type='success') {
  document.querySelectorAll('.toast').forEach(t => t.remove());
  const el = document.createElement('div');
  el.className = 'toast' + (type==='error' ? ' error' : '');
  el.textContent = msg;
  document.body.appendChild(el);
  setTimeout(() => el.remove(), 3200);
}

function openModal(id)  { document.getElementById(id)?.classList.add('open'); }
function closeModal(id) { document.getElementById(id)?.classList.remove('open'); }

document.addEventListener('click', e => {
  if (e.target.classList.contains('modal-overlay')) e.target.classList.remove('open');
});

// ── Sidebar HTML ──
function renderSidebar(active) {
  const links = [
    { id:'dashboard',    icon:'🏠', label:'Dashboard',    href:'dashboard.html' },
    { id:'customers',    icon:'👥', label:'Customers',    href:'customers.html' },
    { id:'measurements', icon:'📏', label:'Measurements', href:'measurements.html' },
    { id:'orders',       icon:'📋', label:'Orders',       href:'orders.html' },
    { id:'designs',      icon:'🎨', label:'Design Selection',href:'designs.html' },
    { id:'workers',      icon:'👷', label:'Workers',      href:'workers.html' },
    { id:'attendance',   icon:'✅', label:'Attendance',   href:'attendance.html' },
    { id:'expenses',     icon:'💸', label:'Expenses',     href:'expenses.html' },
    { id:'payments',     icon:'💳', label:'Payments',     href:'payments.html' },
    { id:'delivery',     icon:'🚚', label:'Delivery',     href:'delivery.html' },
    { id:'reports',      icon:'📊', label:'Reports',      href:'reports.html' },
    { id:'billing',      icon:'🧾', label:'Billing',      href:'billing.html' },
  ];
  return `
  <nav class="sidebar">
    <div class="sidebar-brand">
     <img src="/images/logo.jpg" 
     style="width:100px;height:100px;object-fit:cover;border-radius:50%;margin-bottom:8px;display:block;margin-left:auto;margin-right:auto;border:3px solid rgba(255,255,255,0.4);" 
     alt="La Bella Logo"/>
    </div>
    ${links.map(l => `
      <a class="nav-link ${l.id===active?'active':''}" href="/${l.href}">
        <span class="ni">${l.icon}</span> ${l.label}
      </a>`).join('')}
    <div class="sidebar-footer">
      <button class="logout-btn" onclick="Auth.clear();location.href='/login.html'">
        🚪 Logout (${Auth.user()||'Admin'})
      </button>
    </div>
  </nav>`;
}

function pageShell(active, title, sub, content) {
  return renderSidebar(active) + `
  <main class="main">
    <div class="topbar">
      <div>
        <h1 class="page-title">${title}</h1>
        ${sub ? `<div class="page-sub">${sub}</div>` : ''}
      </div>
      <div class="topbar-right">
        <div class="user-chip">
          <div class="user-avatar">A</div>
          <span>${Auth.user()||'Admin'}</span>
        </div>
      </div>
    </div>
    ${content}
  </main>`;
}
