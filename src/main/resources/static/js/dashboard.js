(async () => {
  const N = window.Northline;
  try {
    const [hotels, bookings] = await Promise.all([N.api('/hotels'), N.api('/bookings')]);
    const roomsTotal = hotels.reduce((sum, hotel) => sum + Number(hotel.roomCount || 0), 0);
    N.one('#stat-hotels').textContent = hotels.length;
    N.one('#stat-rooms').textContent = roomsTotal;
    N.one('#stat-bookings').textContent = bookings.length;
    N.one('#stat-active').textContent = bookings.filter(b => ['CREATED','CONFIRMED'].includes(b.status)).length;
    N.one('#featured-hotels').innerHTML = hotels.slice(0,3).map((h,i) => N.card(h,i)).join('') || N.empty('Каталог пока пуст','Добавьте отели через REST API.');
    const latest = [...bookings].sort((a,b) => String(b.createdAt || '').localeCompare(String(a.createdAt || ''))).slice(0,3);
    N.one('#recent-bookings').innerHTML = latest.length ? latest.map(N.bookingRow).join('') : N.empty('Бронирований пока нет','Создайте первую бронь после выбора отеля.','/hotels.html','Перейти к отелям');
    bindBookingActions();
  } catch (error) {
    N.one('#featured-hotels').innerHTML = N.empty('Не удалось загрузить данные', error.message, '/index.html', 'Повторить');
    N.toast(error.message, 'error');
  }
  function bindBookingActions() {
    const list = N.one('#recent-bookings');
    list.addEventListener('click', async event => {
      const confirm = event.target.closest('[data-confirm]');
      const cancel = event.target.closest('[data-cancel]');
      if (!confirm && !cancel) return;
      try {
        const id = (confirm || cancel).dataset[confirm ? 'confirm' : 'cancel'];
        await N.api(`/bookings/${id}/${confirm ? 'confirm' : 'cancel'}`, { method: 'POST' });
        N.toast(`Бронирование № ${id}: статус обновлён`, 'success');
        location.reload();
      } catch (error) { N.toast(error.message, 'error'); }
    });
  }
})();
