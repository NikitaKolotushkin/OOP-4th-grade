(async () => {
  const N = window.Northline, form = N.one('#booking-filters'), list = N.one('#bookings-list');
  try {
    const clients = await N.api('/clients');
    N.one('#booking-client-filter').innerHTML = '<option value="">Все клиенты</option>' + clients.map(c => `<option value="${c.id}">${N.esc(c.fullName)}</option>`).join('');
  } catch (error) { N.toast(error.message, 'error'); }
  async function load() {
    list.innerHTML = N.loading('Загружаем бронирования…');
    const params = new URLSearchParams();
    if (N.one('#booking-client-filter').value) params.set('clientId', N.one('#booking-client-filter').value);
    if (N.one('#booking-status-filter').value) params.set('status', N.one('#booking-status-filter').value);
    try {
      const bookings = await N.api(`/bookings${params.size ? `?${params}` : ''}`);
      N.one('#bookings-total').textContent = bookings.length;
      N.one('#bookings-created').textContent = bookings.filter(b=>b.status==='CREATED').length;
      N.one('#bookings-confirmed').textContent = bookings.filter(b=>b.status==='CONFIRMED').length;
      N.one('#booking-result-count').textContent = `Показано записей: ${bookings.length}`;
      list.innerHTML = bookings.length ? [...bookings].sort((a,b)=>b.bookingId-a.bookingId).map(N.bookingRow).join('') : N.empty('Записей по фильтрам нет','Сбросьте фильтры или создайте новое бронирование.','/search.html','Найти номер');
    } catch (error) { list.innerHTML = N.empty('Не удалось загрузить список', error.message); }
  }
  form.addEventListener('submit', event => { event.preventDefault(); load(); });
  list.addEventListener('click', async event => {
    const conf = event.target.closest('[data-confirm]'), cancel = event.target.closest('[data-cancel]'), complete = event.target.closest('[data-complete]');
    if (!conf && !cancel && !complete) return;
    const button = conf || cancel || complete;
    const id = button.dataset[conf ? 'confirm' : cancel ? 'cancel' : 'complete'];
    const operation = conf ? 'confirm' : cancel ? 'cancel' : 'complete';
    button.disabled = true;
    try { await N.api(`/bookings/${id}/${operation}`, { method:'POST' }); N.toast(`Бронирование № ${id} обновлено`, 'success'); await load(); }
    catch (error) { N.toast(error.message, 'error'); button.disabled = false; }
  });
  await load();
})();
