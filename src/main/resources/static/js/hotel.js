(async () => {
  const N = window.Northline, id = new URLSearchParams(location.search).get('id');
  const detail = N.one('#hotel-detail'), tbody = N.one('#hotel-rooms');
  if (!id) { detail.innerHTML = N.empty('Не выбран отель','Откройте каталог и выберите интересующий вариант.','/hotels.html'); tbody.innerHTML = ''; return; }
  try {
    const [hotel, rooms] = await Promise.all([N.api(`/hotels/${id}`), N.api(`/hotels/${id}/rooms`)]);
    detail.innerHTML = `
      <section class="hotel-detail-hero"><div class="detail-hero-copy"><p class="overline">NORTHLINE / HOTEL DETAILS</p><h1>${N.esc(hotel.name)}</h1><p>⌖ &nbsp;${N.esc(hotel.city)} · ${N.esc(hotel.address)}</p><p>Проверьте вместимость и цену номера, а затем укажите даты, чтобы убедиться в доступности на весь период.</p><a class="button button-accent" href="/search.html?hotelId=${hotel.id}">Найти свободный номер ↗</a></div><div class="detail-art"><span class="detail-art-label">LOCATION / ${String(hotel.id).padStart(2,'0')}</span></div></section>
      <section class="detail-stats"><div class="detail-stat"><span>Город</span><strong>${N.esc(hotel.city)}</strong></div><div class="detail-stat"><span>Номеров в отеле</span><strong>${hotel.roomCount}</strong></div><div class="detail-stat"><span>Стоимость от</span><strong>${hotel.fromPrice == null ? '—' : N.money(hotel.fromPrice)} <small style="font:10px var(--body);color:#839095">/ ночь</small></strong></div></section>`;
    N.one('#hotel-search-link').href = `/search.html?hotelId=${hotel.id}`;
    tbody.innerHTML = rooms.length ? rooms.map(room => `<tr><td class="room-name"><strong>Номер ${N.esc(room.number)}</strong><span>${N.esc(room.roomTypeName)}</span></td><td>${room.capacity} гост.</td><td class="room-price">${N.money(room.pricePerNight)}</td><td><a class="button button-primary button-sm" href="/search.html?hotelId=${hotel.id}">Проверить даты ↗</a></td></tr>`).join('') : '<tr><td colspan="4">В этом отеле пока нет номеров.</td></tr>';
  } catch (error) {
    detail.innerHTML = N.empty('Отель не найден', error.message, '/hotels.html', 'Вернуться в каталог'); tbody.innerHTML = '';
  }
})();
