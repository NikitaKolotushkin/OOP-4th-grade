(async () => {
  const N = window.Northline, params = new URLSearchParams(location.search);
  const roomId = params.get('roomId');
  const form = N.one('#create-booking-form'), message = N.one('#create-message');
  const checkInInput = N.one('#create-checkin'), checkOutInput = N.one('#create-checkout'), guestsInput = N.one('#create-guests');
  checkInInput.value = params.get('checkIn') || N.plusDays(1);
  checkOutInput.value = params.get('checkOut') || N.plusDays(3);
  guestsInput.value = params.get('guestCount') || '2';
  checkInInput.min = N.plusDays(0); checkOutInput.min = N.nextDate(checkInInput.value);
  let room = null, clients = [];
  const submitButton = form.querySelector('button[type="submit"]');
  submitButton.disabled = true;
  if (!roomId) { N.setMessage(message, 'Сначала выберите свободный номер в поиске.', 'error'); form.querySelectorAll('input,select,button').forEach(el=>el.disabled=true); return; }
  async function loadSelection() {
    submitButton.disabled = true;
    try {
      clients = await N.api('/clients');
      N.one('#create-client').innerHTML = '<option value="">Выберите клиента</option>' + clients.map(c => `<option value="${c.id}">${N.esc(c.fullName)} · ${N.esc(c.email)}</option>`).join('');
      const query = new URLSearchParams({ checkIn: checkInInput.value, checkOut: checkOutInput.value, guestCount: guestsInput.value });
      const available = await N.api(`/rooms/available?${query}`);
      room = available.find(r => String(r.id) === roomId) || null;
      if (!room) {
        N.setMessage(message, 'Выбранный номер не доступен на эти даты или для такого количества гостей. Вернитесь к поиску и выберите другой вариант.', 'error');
        submitButton.disabled = true;
      } else {
        N.one('#create-room-name').textContent = `Номер ${room.number}`;
        N.one('#create-hotel').textContent = room.hotelName;
        N.one('#create-room-type').textContent = room.roomTypeName;
        N.one('#create-capacity').textContent = `${room.capacity} гост.`;
        N.one('#create-price').textContent = N.money(room.pricePerNight);
        updateTotal();
        submitButton.disabled = false;
        if (!message.hidden && message.classList.contains('error')) message.hidden = true;
      }
    } catch (error) { submitButton.disabled = true; N.setMessage(message, error.message, 'error'); }
  }
  function updateTotal() {
    const count = N.nights(checkInInput.value, checkOutInput.value);
    N.one('#create-nights').textContent = count > 0 ? `${count} ноч.` : '—';
    N.one('#create-total').textContent = room && count > 0 ? N.money(Number(room.pricePerNight) * count) : '—';
  }
  checkInInput.addEventListener('change', async () => { checkOutInput.min = N.nextDate(checkInInput.value); if (checkOutInput.value <= checkInInput.value) checkOutInput.value = N.nextDate(checkInInput.value); updateTotal(); await loadSelection(); });
  checkOutInput.addEventListener('change', async () => { updateTotal(); await loadSelection(); });
  guestsInput.addEventListener('change', loadSelection);
  form.addEventListener('submit', async event => {
    event.preventDefault();
    if (!room) return;
    const request = { clientId:Number(N.one('#create-client').value), roomId:Number(roomId), checkIn:checkInInput.value, checkOut:checkOutInput.value, guestCount:Number(guestsInput.value) };
    if (!request.clientId) { N.setMessage(message, 'Выберите клиента.', 'error'); return; }
    if (request.checkIn < N.plusDays(0) || request.checkOut <= request.checkIn) { N.setMessage(message, 'Проверьте даты: заезд не может быть в прошлом, выезд должен быть позже заезда.', 'error'); return; }
    try {
      const booking = await N.api('/bookings', { method:'POST', body:JSON.stringify(request) });
      N.toast('Бронирование создано. Открываем детали…', 'success');
      location.href = `/booking.html?id=${booking.bookingId}`;
    } catch (error) { N.setMessage(message, error.message, 'error'); }
  });
  await loadSelection();
})();
