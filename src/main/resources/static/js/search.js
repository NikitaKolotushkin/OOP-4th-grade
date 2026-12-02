(async () => {
  const N = window.Northline, form = N.one('#availability-form'), params = new URLSearchParams(location.search);
  const citySelect = N.one('#available-city'), hotelSelect = N.one('#available-hotel');
  N.one('#available-checkin').value = params.get('checkIn') || N.plusDays(1);
  N.one('#available-checkout').value = params.get('checkOut') || N.plusDays(3);
  N.one('#available-checkin').min = N.plusDays(0);
  N.one('#available-checkout').min = N.nextDate(N.one('#available-checkin').value);
  N.one('#available-guests').value = params.get('guestCount') || '2';
  let hotels = [];
  try {
    hotels = await N.api('/hotels');
    const cities = [...new Set(hotels.map(h => h.city))].sort((a,b)=>a.localeCompare(b,'ru'));
    citySelect.innerHTML = '<option value="">Все города</option>' + cities.map(city => `<option value="${N.esc(city)}">${N.esc(city)}</option>`).join('');
    hotelSelect.innerHTML = '<option value="">Все отели</option>' + hotels.map(h => `<option value="${h.id}">${N.esc(h.name)} · ${N.esc(h.city)}</option>`).join('');
    if (params.get('hotelId')) hotelSelect.value = params.get('hotelId');
    if (params.get('city')) citySelect.value = params.get('city');
  } catch (error) { N.toast(error.message, 'error'); }
  citySelect.addEventListener('change', () => {
    const city = citySelect.value;
    const filtered = hotels.filter(h => !city || h.city === city);
    const previous = hotelSelect.value;
    hotelSelect.innerHTML = '<option value="">Все отели</option>' + filtered.map(h => `<option value="${h.id}">${N.esc(h.name)} · ${N.esc(h.city)}</option>`).join('');
    if (filtered.some(h => String(h.id) === previous)) hotelSelect.value = previous;
  });
  N.one('#available-checkin').addEventListener('change', () => {
    const checkin = N.one('#available-checkin').value;
    N.one('#available-checkout').min = N.nextDate(checkin);
    if (N.one('#available-checkout').value <= checkin) N.one('#available-checkout').value = N.nextDate(checkin);
  });
  form.addEventListener('submit', event => { event.preventDefault(); search(); });
  async function search() {
    const checkIn = N.one('#available-checkin').value, checkOut = N.one('#available-checkout').value;
    const guestCount = Number(N.one('#available-guests').value), hotelId = hotelSelect.value, city = citySelect.value;
    if (!checkIn || !checkOut || checkOut <= checkIn) { N.toast('Выезд должен быть позже заезда.', 'error'); return; }
    if (checkIn < N.plusDays(0)) { N.toast('Дата заезда не может быть в прошлом.', 'error'); return; }
    const candidates = hotels.filter(h => (!hotelId || String(h.id) === hotelId) && (!city || h.city === city));
    const target = N.one('#availability-results'); target.innerHTML = N.loading('Проверяем доступность на выбранные даты…');
    N.one('#availability-caption').textContent = `${N.date(checkIn)} — ${N.date(checkOut)} · ${guestCount} гост. · ${N.nights(checkIn,checkOut)} ноч.`;
    try {
      const lists = await Promise.all(candidates.map(async h => {
        const query = new URLSearchParams({ hotelId: h.id, checkIn, checkOut, guestCount });
        return N.api(`/rooms/available?${query}`);
      }));
      const rooms = lists.flat().sort((a,b) => Number(a.pricePerNight) - Number(b.pricePerNight));
      target.innerHTML = rooms.length ? rooms.map(room => `<article class="result-card"><div><span class="result-hotel">${N.esc(room.hotelName)} · ${N.esc(room.roomTypeName)}</span><h3 class="result-title">Номер ${N.esc(room.number)}</h3><p class="result-subtitle">До ${room.capacity} гостей · ${N.nights(checkIn,checkOut)} ноч. · доступен на весь период</p></div><div class="result-price"><strong>${N.money(room.pricePerNight)}</strong><span>за ночь · итого ${N.money(Number(room.pricePerNight) * N.nights(checkIn,checkOut))}</span></div><a class="button button-primary button-sm" href="/booking-create.html?roomId=${room.id}&checkIn=${checkIn}&checkOut=${checkOut}&guestCount=${guestCount}">Выбрать ↗</a></article>`).join('') : N.empty('Свободных номеров не найдено','Попробуйте другие даты, город или количество гостей.','/search.html','Изменить поиск');
    } catch (error) { target.innerHTML = N.empty('Поиск не удался', error.message, '/search.html', 'Попробовать снова'); }
  }
  if (params.has('checkIn') || params.has('hotelId') || params.has('city')) search();
})();
