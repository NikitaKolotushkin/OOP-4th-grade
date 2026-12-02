(async () => {
  const N = window.Northline, form = N.one('#hotel-filters'), list = N.one('#hotel-catalog');
  const params = new URLSearchParams(location.search);
  N.one('#filter-city').value = params.get('city') || '';
  N.one('#filter-name').value = params.get('name') || '';
  async function load() {
    list.innerHTML = N.loading('Обновляем каталог…');
    const query = new URLSearchParams();
    if (N.one('#filter-city').value.trim()) query.set('city', N.one('#filter-city').value.trim());
    if (N.one('#filter-name').value.trim()) query.set('name', N.one('#filter-name').value.trim());
    try {
      const hotels = await N.api(`/hotels${query.size ? `?${query}` : ''}`);
      N.one('#hotel-results-count').textContent = `${hotels.length} ${hotels.length === 1 ? 'отель' : 'отелей'} найдено`;
      list.innerHTML = hotels.length ? hotels.map((h,i) => N.card(h,i)).join('') : N.empty('Ничего не найдено','Попробуйте изменить город или название отеля.','/hotels.html','Сбросить фильтры');
    } catch (error) {
      list.innerHTML = N.empty('Каталог недоступен', error.message);
    }
  }
  form.addEventListener('submit', event => { event.preventDefault(); load(); });
  N.one('#filter-city').addEventListener('keydown', event => { if (event.key === 'Enter') { event.preventDefault(); load(); } });
  N.one('#filter-name').addEventListener('keydown', event => { if (event.key === 'Enter') { event.preventDefault(); load(); } });
  load();
})();
