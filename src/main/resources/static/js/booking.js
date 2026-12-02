(async () => {
  const N = window.Northline, id = new URLSearchParams(location.search).get('id'), target = N.one('#booking-detail');
  if (!id) { target.innerHTML = N.empty('Бронирование не выбрано','Откройте запись из списка бронирований.','/bookings.html','К списку бронирований'); return; }
  async function load() {
    target.innerHTML = N.loading('Загружаем данные…');
    try {
      const booking = await N.api(`/bookings/${id}`);
      target.innerHTML = `<section class="page-heading"><div class="page-heading-copy"><p class="overline">BOOKING / ${String(booking.bookingId).padStart(5,'0')}</p><h1>Детали <em>бронирования.</em></h1><p class="description">Проверьте данные поездки, итоговую стоимость и текущий статус.</p></div><div class="heading-actions"><a class="button button-outline" href="/bookings.html">← Все бронирования</a></div></section>
      <section class="booking-detail-grid"><article class="panel booking-detail-main"><div class="detail-ref"><h2>${N.esc(booking.hotelName)}</h2><span class="status-pill ${N.statusClass(booking.status)}">${N.statusText(booking.status)}</span></div><div class="detail-info-grid">
      <div class="detail-info"><span>Номер</span><strong>№ ${N.esc(booking.roomNumber)}</strong></div><div class="detail-info"><span>Тип записи</span><strong>Бронирование № ${booking.bookingId}</strong></div>
      <div class="detail-info"><span>Клиент</span><strong>${N.esc(booking.clientName)}</strong></div><div class="detail-info"><span>Количество гостей</span><strong>${booking.guestCount}</strong></div>
      <div class="detail-info"><span>Дата заезда</span><strong>${N.date(booking.checkIn)}</strong></div><div class="detail-info"><span>Дата выезда</span><strong>${N.date(booking.checkOut)}</strong></div>
      <div class="detail-info"><span>Создано</span><strong>${booking.createdAt ? new Intl.DateTimeFormat('ru-RU',{dateStyle:'medium',timeStyle:'short'}).format(new Date(booking.createdAt)) : '—'}</strong></div><div class="detail-info"><span>Цена за ночь зафиксирована</span><strong>${N.money(booking.pricePerNight)}</strong></div></div>
      <div style="display:flex;gap:9px;flex-wrap:wrap;margin-top:21px">${booking.status === 'CREATED' ? `<button class="button button-primary" id="detail-confirm">Подтвердить бронь ✓</button>` : ''}${booking.status === 'CONFIRMED' && booking.checkOut <= N.plusDays(0) ? `<button class="button button-accent" id="detail-complete">Завершить проживание ✓✓</button>` : ''}${['CREATED','CONFIRMED'].includes(booking.status) ? `<button class="button button-danger" id="detail-cancel">Отменить бронирование ×</button>` : ''}</div></article>
      <aside class="detail-total-panel"><p class="overline">PRICE SUMMARY</p><h2>Стоимость поездки</h2><p>Цена за ночь фиксируется в момент бронирования. Изменение цены номера позже не влияет на эту бронь.</p><div class="total-amount">${N.money(booking.total)}<small>Итог за весь период</small></div><div class="detail-info"><span style="color:#a8bec1">Ночей</span><strong style="color:white">${booking.nights}</strong></div><div class="detail-info"><span style="color:#a8bec1">Расчёт</span><strong style="color:white">${N.money(booking.pricePerNight)} × ${booking.nights}</strong></div></aside></section>`;
      const confirm = N.one('#detail-confirm'), cancel = N.one('#detail-cancel'), complete = N.one('#detail-complete');
      if (confirm) confirm.addEventListener('click', () => update('confirm'));
      if (cancel) cancel.addEventListener('click', () => update('cancel'));
      if (complete) complete.addEventListener('click', () => update('complete'));
    } catch (error) { target.innerHTML = N.empty('Бронирование не найдено', error.message, '/bookings.html', 'К списку бронирований'); }
  }
  async function update(action) { try { await N.api(`/bookings/${id}/${action}`, { method:'POST' }); N.toast('Статус обновлён', 'success'); await load(); } catch (error) { N.toast(error.message, 'error'); } }
  await load();
})();
