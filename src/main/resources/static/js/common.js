(() => {
  const API = '/api';
  let toastTimer;
  const one = (selector, root = document) => root.querySelector(selector);
  const all = (selector, root = document) => [...root.querySelectorAll(selector)];
  const api = async (path, options = {}) => {
    const response = await fetch(`${API}${path}`, {
      ...options,
      headers: { 'Content-Type': 'application/json', ...(options.headers || {}) }
    });
    if (!response.ok) {
      let message = `Не удалось выполнить запрос (${response.status})`;
      try { const body = await response.json(); message = body.message || body.error || message; } catch (_) {}
      throw new Error(message);
    }
    if (response.status === 204) return null;
    return response.json();
  };
  const money = value => `${new Intl.NumberFormat('ru-RU', { maximumFractionDigits: 0 }).format(Number(value || 0))} ₽`;
  const date = value => value ? new Intl.DateTimeFormat('ru-RU', { day: 'numeric', month: 'short', year: 'numeric' }).format(new Date(`${value}T12:00:00`)) : '—';
  const plusDays = days => { const d = new Date(); d.setDate(d.getDate() + days); return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`; };
  const nextDate = value => { const [y,m,d] = value.split('-').map(Number); const dateObj = new Date(y,m-1,d); dateObj.setDate(dateObj.getDate()+1); return `${dateObj.getFullYear()}-${String(dateObj.getMonth()+1).padStart(2,'0')}-${String(dateObj.getDate()).padStart(2,'0')}`; };
  const nights = (from, to) => from && to ? Math.round((new Date(`${to}T12:00:00`) - new Date(`${from}T12:00:00`)) / 86400000) : 0;
  const esc = value => String(value ?? '').replace(/[&<>"']/g, c => ({ '&':'&amp;', '<':'&lt;', '>':'&gt;', '"':'&quot;', "'":'&#039;' })[c]);
  const statusText = value => ({ CREATED: 'Создано', CONFIRMED: 'Подтверждено', COMPLETED: 'Завершено', CANCELLED: 'Отменено' }[value] || value || '—');
  const statusClass = value => String(value || '').toLowerCase();
  const toast = (message, kind = 'info') => {
    const element = one('#toast');
    if (!element) { window.alert(message); return; }
    element.textContent = message;
    element.className = `toast show ${kind}`;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => element.classList.remove('show'), 4200);
  };
  const setMessage = (element, message, kind = 'info') => {
    if (!element) return;
    element.textContent = message;
    element.className = `message ${kind}`;
    element.hidden = false;
  };
  const card = (hotel, index = 0) => `
    <article class="hotel-card">
      <a href="/hotel.html?id=${hotel.id}" aria-label="Открыть отель ${esc(hotel.name)}">
        <div class="hotel-visual visual-${index % 6 + 1}">
          <span class="hotel-kicker">NORTHLINE / ${String(index+1).padStart(2,'0')}</span><span class="hotel-badge">${['CITY BASE','DESIGN STAY','QUIET PLACE'][index%3]}</span>
          <span class="hotel-visual-number">${String(index+1).padStart(2,'0')}</span>
        </div>
      </a>
      <div class="hotel-body">
        <p class="hotel-city">⌖ &nbsp;${esc(hotel.city)}</p>
        <h3>${esc(hotel.name)}</h3>
        <p class="hotel-address">${esc(hotel.address)}</p>
        <div class="hotel-meta"><span class="meta-chip">${hotel.roomCount ?? 0} номеров</span><span class="meta-chip">Городской формат</span></div>
        <div class="hotel-card-bottom"><div><span class="price-label">Стоимость от</span><span class="price-value">${hotel.fromPrice == null ? '—' : money(hotel.fromPrice)} <small>/ ночь</small></span></div><a class="card-arrow" href="/hotel.html?id=${hotel.id}" aria-label="Подробнее">↗</a></div>
      </div>
    </article>`;
  const loading = text => `<div class="loading-state"><p>${esc(text || 'Загружаем данные…')}</p></div>`;
  const empty = (title, body, link = '/hotels.html', linkText = 'Открыть каталог') => `<div class="empty-state"><span class="empty-icon">↗</span><h3>${esc(title)}</h3><p>${esc(body)}</p><p style="margin-top:16px"><a class="button button-outline button-sm" href="${link}">${esc(linkText)} ↗</a></p></div>`;
  const bookingRow = booking => `
    <article class="booking-row">
      <div class="booking-row-main"><span class="booking-ref">BOOKING / ${String(booking.bookingId).padStart(5,'0')}</span><h3>${esc(booking.hotelName)}</h3><p>Номер ${esc(booking.roomNumber)} · ${esc(booking.clientName)} · ${booking.guestCount} гост.</p><span class="status-pill ${statusClass(booking.status)}">${statusText(booking.status)}</span></div>
      <div class="booking-row-dates"><strong>${date(booking.checkIn)}</strong><span>Выезд: ${date(booking.checkOut)}</span><span>${booking.nights} ноч. · ${money(booking.pricePerNight)} / ночь</span></div>
      <div class="booking-row-total"><strong>${money(booking.total)}</strong><span>вся поездка</span></div>
      <div class="booking-row-actions"><a class="icon-action" href="/booking.html?id=${booking.bookingId}" title="Подробнее" aria-label="Подробнее">↗</a>${booking.status === 'CREATED' ? `<button class="icon-action" data-confirm="${booking.bookingId}" title="Подтвердить" aria-label="Подтвердить">✓</button>` : ''}${booking.status === 'CONFIRMED' && booking.checkOut <= plusDays(0) ? `<button class="icon-action" data-complete="${booking.bookingId}" title="Завершить проживание" aria-label="Завершить проживание">✓✓</button>` : ''}${['CREATED','CONFIRMED'].includes(booking.status) ? `<button class="icon-action cancel" data-cancel="${booking.bookingId}" title="Отменить" aria-label="Отменить">×</button>` : ''}</div>
    </article>`;
  const activeNav = () => {
    const page = document.body.dataset.page;
    all('[data-nav]').forEach(link => link.classList.toggle('active', link.dataset.nav === page));
  };
  const shell = () => {
    activeNav();
    const dateElement = one('[data-today]');
    if (dateElement) dateElement.textContent = new Intl.DateTimeFormat('ru-RU', { weekday: 'short', day: 'numeric', month: 'short' }).format(new Date());
    const menuButton = one('[data-mobile-menu]');
    if (menuButton) menuButton.addEventListener('click', () => one('.sidebar')?.classList.toggle('sidebar-open'));
  };
  window.Northline = { api, money, date, plusDays, nextDate, nights, esc, statusText, statusClass, toast, setMessage, card, loading, empty, bookingRow, one, all, shell };
  document.addEventListener('DOMContentLoaded', shell);
})();
