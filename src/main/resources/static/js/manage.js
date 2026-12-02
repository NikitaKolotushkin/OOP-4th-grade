(() => {
  const N = window.Northline;
  const data = { hotels: [], rooms: [], types: [], clients: [], bookings: [] };
  const byId = id => N.one(`#${id}`);
  const options = (items, value, label, firstText) =>
    `<option value="">${N.esc(firstText)}</option>` + items.map(item =>
      `<option value="${item[value]}">${N.esc(label(item))}</option>`).join('');
  const price = value => N.money(value);
  const action = (kind, id, text, className = '') =>
    `<button class="table-action ${className}" type="button" data-${kind}="${id}">${text}</button>`;
  const safeMessage = (prefix, error) => N.toast(`${prefix}: ${error.message}`, 'error');

  function switchTab(name) {
    N.all('[data-tab]').forEach(button => {
      const active = button.dataset.tab === name;
      button.classList.toggle('active', active);
      button.setAttribute('aria-selected', String(active));
    });
    N.all('[data-panel]').forEach(panel => {
      const active = panel.dataset.panel === name;
      panel.classList.toggle('active', active);
      panel.hidden = !active;
    });
  }

  function updateCounts() {
    byId('manage-count-hotels').textContent = data.hotels.length;
    byId('manage-count-rooms').textContent = data.rooms.length;
    byId('manage-count-clients').textContent = data.clients.length;
    byId('manage-count-bookings').textContent = data.bookings.length;
  }

  function renderHotels() {
    byId('hotel-row-count').textContent = `Записей: ${data.hotels.length}`;
    byId('hotel-rows').innerHTML = data.hotels.length ? data.hotels.map(h => `
      <tr><td class="mono">${h.id}</td><td><strong>${N.esc(h.name)}</strong><small>${N.esc(h.city)} · ${N.esc(h.address)}</small></td>
      <td>${h.roomCount ?? 0}</td><td class="table-actions-cell">${action('edit-hotel', h.id, 'Изменить')}${action('delete-hotel', h.id, 'Удалить', 'danger')}</td></tr>`).join('')
      : '<tr><td colspan="4" class="table-empty">Отелей пока нет. Создайте первую запись через форму.</td></tr>';
  }

  function renderTypes() {
    byId('type-row-count').textContent = `Записей: ${data.types.length}`;
    byId('type-rows').innerHTML = data.types.length ? data.types.map(t => `
      <tr><td class="mono">${t.id}</td><td><strong>${N.esc(t.name)}</strong></td><td>${N.esc(t.description || '—')}</td>
      <td class="table-actions-cell">${action('edit-type', t.id, 'Изменить')}${action('delete-type', t.id, 'Удалить', 'danger')}</td></tr>`).join('')
      : '<tr><td colspan="4" class="table-empty">Типов номеров пока нет.</td></tr>';
  }

  function renderRooms() {
    byId('room-row-count').textContent = `Записей: ${data.rooms.length}`;
    byId('room-rows').innerHTML = data.rooms.length ? data.rooms.map(r => `
      <tr><td><strong>${N.esc(r.number)}</strong><small>ID ${r.id}</small></td><td>${N.esc(r.hotelName)}</td>
      <td>${N.esc(r.roomTypeName)}<small>До ${r.capacity} гост.</small></td><td>${price(r.pricePerNight)}<small>/ ночь</small></td>
      <td class="table-actions-cell">${action('edit-room', r.id, 'Изменить')}${action('delete-room', r.id, 'Удалить', 'danger')}</td></tr>`).join('')
      : '<tr><td colspan="5" class="table-empty">Номеров пока нет. Сначала добавьте отель и тип номера.</td></tr>';
  }

  function renderClients() {
    byId('client-row-count').textContent = `Записей: ${data.clients.length}`;
    byId('client-rows').innerHTML = data.clients.length ? data.clients.map(c => `
      <tr><td class="mono">${c.id}</td><td><strong>${N.esc(c.fullName)}</strong></td><td>${N.esc(c.email)}</td>
      <td class="table-actions-cell">${action('edit-client', c.id, 'Изменить')}${action('delete-client', c.id, 'Удалить', 'danger')}</td></tr>`).join('')
      : '<tr><td colspan="4" class="table-empty">Клиентов пока нет.</td></tr>';
  }

  function renderBookings() {
    byId('booking-row-count').textContent = `Записей: ${data.bookings.length}`;
    byId('manage-booking-rows').innerHTML = data.bookings.length ? [...data.bookings]
      .sort((a, b) => b.bookingId - a.bookingId).map(b => {
        const edit = b.status === 'CREATED' ? action('edit-booking', b.bookingId, 'Изменить') : '';
        const confirm = b.status === 'CREATED' ? action('confirm-booking', b.bookingId, 'Подтвердить') : '';
        const cancel = ['CREATED', 'CONFIRMED'].includes(b.status) ? action('cancel-booking', b.bookingId, 'Отменить', 'danger') : '';
        const complete = b.status === 'CONFIRMED' && b.checkOut <= N.plusDays(0) ? action('complete-booking', b.bookingId, 'Завершить') : '';
        const remove = b.status === 'CREATED' ? action('delete-booking', b.bookingId, 'Удалить', 'danger') : '';
        return `<tr><td><a class="table-id-link" href="/booking.html?id=${b.bookingId}">#${b.bookingId} ↗</a><small class="status-pill ${N.statusClass(b.status)}">${N.statusText(b.status)}</small></td>
          <td><strong>${N.esc(b.clientName)}</strong><small>${N.esc(b.hotelName)} · № ${N.esc(b.roomNumber)}</small></td>
          <td>${N.date(b.checkIn)}<small>до ${N.date(b.checkOut)} · ${b.nights} ноч.</small></td><td><strong>${price(b.total)}</strong><small>${price(b.pricePerNight)} / ночь</small></td>
          <td class="table-actions-cell table-actions-stack">${edit}${confirm}${cancel}${complete}${remove}</td></tr>`;
      }).join('') : '<tr><td colspan="5" class="table-empty">Бронирований пока нет. Можно создать первую запись здесь или через обычную форму.</td></tr>';
  }

  function fillSelects() {
    const hotelSelect = byId('room-hotel'), typeSelect = byId('room-type');
    const clientSelect = byId('manage-booking-client'), roomSelect = byId('manage-booking-room');
    const current = { hotel: hotelSelect.value, type: typeSelect.value, client: clientSelect.value, room: roomSelect.value };
    hotelSelect.innerHTML = options(data.hotels, 'id', h => `${h.name} — ${h.city}`, 'Выберите отель');
    typeSelect.innerHTML = options(data.types, 'id', t => t.name, 'Выберите тип');
    clientSelect.innerHTML = options(data.clients, 'id', c => `${c.fullName} (${c.email})`, 'Выберите клиента');
    roomSelect.innerHTML = options(data.rooms, 'id', r => `${r.hotelName} / № ${r.number} / ${price(r.pricePerNight)}`, 'Выберите номер');
    if (current.hotel) hotelSelect.value = current.hotel;
    if (current.type) typeSelect.value = current.type;
    if (current.client) clientSelect.value = current.client;
    if (current.room) roomSelect.value = current.room;
  }

  async function refreshAll() {
    byId('manage-refresh').disabled = true;
    try {
      const [hotels, types, rooms, clients, bookings] = await Promise.all([
        N.api('/hotels'), N.api('/room-types'), N.api('/rooms'), N.api('/clients'), N.api('/bookings')
      ]);
      Object.assign(data, { hotels, types, rooms, clients, bookings });
      fillSelects(); renderHotels(); renderTypes(); renderRooms(); renderClients(); renderBookings(); updateCounts();
    } catch (error) {
      N.toast(`Не удалось загрузить данные: ${error.message}`, 'error');
    } finally { byId('manage-refresh').disabled = false; }
  }

  function resetForm(id) {
    const form = byId(id);
    form.reset();
    const hidden = form.querySelector('input[type="hidden"]');
    if (hidden) hidden.value = '';
    const titleId = { 'hotel-form': 'hotel-form-title', 'room-form': 'room-form-title', 'type-form': 'type-form-title',
      'client-form': 'client-form-title', 'booking-form': 'booking-form-title' }[id];
    const title = byId(titleId);
    if (title) title.textContent = { 'hotel-form': 'Добавить отель', 'room-form': 'Добавить номер',
      'type-form': 'Добавить тип', 'client-form': 'Добавить клиента', 'booking-form': 'Создать бронирование' }[id];
  }

  function editHotel(id) {
    const item = data.hotels.find(h => h.id === id); if (!item) return;
    switchTab('hotels'); byId('hotel-id').value = item.id; byId('hotel-name').value = item.name;
    byId('hotel-city').value = item.city; byId('hotel-address').value = item.address;
    byId('hotel-form-title').textContent = `Изменить отель #${id}`; byId('hotel-name').focus();
  }
  function editType(id) {
    const item = data.types.find(t => t.id === id); if (!item) return;
    switchTab('types'); byId('type-id').value = item.id; byId('type-name').value = item.name;
    byId('type-description').value = item.description || ''; byId('type-form-title').textContent = `Изменить тип #${id}`; byId('type-name').focus();
  }
  function editRoom(id) {
    const item = data.rooms.find(r => r.id === id); if (!item) return;
    switchTab('rooms'); byId('room-id').value = item.id; byId('room-hotel').value = item.hotelId;
    byId('room-number').value = item.number; byId('room-type').value = item.roomTypeId;
    byId('room-capacity').value = item.capacity; byId('room-price').value = item.pricePerNight;
    byId('room-form-title').textContent = `Изменить номер #${id}`; byId('room-number').focus();
  }
  function editClient(id) {
    const item = data.clients.find(c => c.id === id); if (!item) return;
    switchTab('clients'); byId('client-id').value = item.id; byId('client-name').value = item.fullName;
    byId('client-email').value = item.email; byId('client-form-title').textContent = `Изменить клиента #${id}`; byId('client-name').focus();
  }
  function editBooking(id) {
    const item = data.bookings.find(b => b.bookingId === id); if (!item || item.status !== 'CREATED') return;
    switchTab('bookings'); byId('manage-booking-id').value = item.bookingId; byId('manage-booking-client').value = item.clientId;
    byId('manage-booking-room').value = item.roomId; byId('manage-checkin').value = item.checkIn;
    byId('manage-checkout').value = item.checkOut; byId('manage-guests').value = item.guestCount;
    byId('booking-form-title').textContent = `Изменить бронирование #${id}`; byId('manage-booking-client').focus();
  }

  async function saveForm(event, kind) {
    event.preventDefault();
    const form = event.currentTarget;
    const id = form.querySelector('input[type="hidden"]')?.value;
    let path, method, body;
    if (kind === 'hotel') {
      path = id ? `/hotels/${id}` : '/hotels'; method = id ? 'PUT' : 'POST';
      body = { name: byId('hotel-name').value.trim(), city: byId('hotel-city').value.trim(), address: byId('hotel-address').value.trim() };
    } else if (kind === 'type') {
      path = id ? `/room-types/${id}` : '/room-types'; method = id ? 'PUT' : 'POST';
      body = { name: byId('type-name').value.trim(), description: byId('type-description').value.trim() };
    } else if (kind === 'client') {
      path = id ? `/clients/${id}` : '/clients'; method = id ? 'PUT' : 'POST';
      body = { fullName: byId('client-name').value.trim(), email: byId('client-email').value.trim() };
    } else if (kind === 'room') {
      const hotelId = Number(byId('room-hotel').value);
      const roomFields = { number: byId('room-number').value.trim(), roomTypeId: Number(byId('room-type').value),
        capacity: Number(byId('room-capacity').value), pricePerNight: Number(byId('room-price').value) };
      path = id ? `/rooms/${id}` : `/hotels/${hotelId}/rooms`; method = id ? 'PUT' : 'POST';
      body = id ? { hotelId, ...roomFields } : roomFields;
    } else {
      path = id ? `/bookings/${id}` : '/bookings'; method = id ? 'PUT' : 'POST';
      body = { clientId: Number(byId('manage-booking-client').value), roomId: Number(byId('manage-booking-room').value),
        checkIn: byId('manage-checkin').value, checkOut: byId('manage-checkout').value, guestCount: Number(byId('manage-guests').value) };
    }
    const submit = form.querySelector('button[type="submit"]'); submit.disabled = true;
    try {
      await N.api(path, { method, body: JSON.stringify(body) });
      N.toast(id ? 'Изменения сохранены' : 'Запись создана', 'success'); resetForm(form.id); await refreshAll();
    } catch (error) { safeMessage('Не удалось сохранить запись', error); }
    finally { submit.disabled = false; }
  }

  async function requestAction(path, method, message, refresh = true) {
    try { await N.api(path, { method }); N.toast(message, 'success'); if (refresh) await refreshAll(); }
    catch (error) { safeMessage('Действие не выполнено', error); }
  }

  document.addEventListener('DOMContentLoaded', async () => {
    N.all('[data-tab]').forEach(button => button.addEventListener('click', () => switchTab(button.dataset.tab)));
    byId('manage-refresh').addEventListener('click', refreshAll);
    byId('hotel-form').addEventListener('submit', event => saveForm(event, 'hotel'));
    byId('room-form').addEventListener('submit', event => saveForm(event, 'room'));
    byId('type-form').addEventListener('submit', event => saveForm(event, 'type'));
    byId('client-form').addEventListener('submit', event => saveForm(event, 'client'));
    byId('booking-form').addEventListener('submit', event => saveForm(event, 'booking'));
    N.all('[data-reset-form]').forEach(button => button.addEventListener('click', () => resetForm(button.dataset.resetForm)));
    byId('manage-checkin').min = N.plusDays(0); byId('manage-checkin').value = N.plusDays(3);
    byId('manage-checkout').min = N.plusDays(1); byId('manage-checkout').value = N.plusDays(5);
    byId('manage-checkin').addEventListener('change', () => { byId('manage-checkout').min = N.nextDate(byId('manage-checkin').value); if (byId('manage-checkout').value <= byId('manage-checkin').value) byId('manage-checkout').value = N.nextDate(byId('manage-checkin').value); });

    document.body.addEventListener('click', async event => {
      const button = event.target.closest('button'); if (!button) return;
      const pairs = [
        ['edit-hotel', id => editHotel(id)], ['edit-room', id => editRoom(id)], ['edit-type', id => editType(id)],
        ['edit-client', id => editClient(id)], ['edit-booking', id => editBooking(id)]
      ];
      for (const [key, handler] of pairs) if (button.dataset[key] !== undefined) { handler(Number(button.dataset[key])); return; }
      const deletes = [
        ['delete-hotel', '/hotels/', 'Удалить отель? Сначала потребуется удалить его номера.'],
        ['delete-room', '/rooms/', 'Удалить номер? Номер с историей бронирований удалить нельзя.'],
        ['delete-type', '/room-types/', 'Удалить тип номера? У типа не должно быть назначенных номеров.'],
        ['delete-client', '/clients/', 'Удалить клиента? Клиента с историей бронирований удалить нельзя.'],
        ['delete-booking', '/bookings/', 'Удалить новое бронирование? Историю подтверждённых броней удалять нельзя.']
      ];
      for (const [key, path, promptText] of deletes) {
        if (button.dataset[key] !== undefined) {
          const id = Number(button.dataset[key]); if (window.confirm(promptText)) await requestAction(`${path}${id}`, 'DELETE', 'Запись удалена');
          return;
        }
      }
      const bookingActions = [
        ['confirm-booking', 'confirm', 'Бронирование подтверждено'],
        ['cancel-booking', 'cancel', 'Бронирование отменено'],
        ['complete-booking', 'complete', 'Проживание завершено']
      ];
      for (const [key, operation, message] of bookingActions) {
        if (button.dataset[key] !== undefined) {
          await requestAction(`/bookings/${Number(button.dataset[key])}/${operation}`, 'POST', message); return;
        }
      }
    });
    await refreshAll();
  });
})();
