export const statusLabels = { NEW: 'Нова', PLANNED: 'Заплановано', DONE: 'Виконано' }
export const scopes = ['Локальна робота', 'Кілька приміщень', 'Увесь будинок']
export const fullName = client => client ? `${client.firstName} ${client.lastName}` : 'Мешканця видалено'
export const formatDate = value => value ? new Intl.DateTimeFormat('uk-UA', { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' }).format(new Date(value)) : 'Не вказано'
export function validate(kind, item) {
  if (kind === 'clients') {
    if (!item.firstName?.trim() || !item.lastName?.trim()) return 'Укажіть ім’я та прізвище мешканця.'
    if (item.firstName.length > 100 || item.lastName.length > 100) return 'Ім’я та прізвище мають містити до 100 символів.'
  }
  if (kind === 'categories' && (!item.name?.trim() || item.name.length > 100)) return 'Назва виду робіт має містити від 1 до 100 символів.'
  if (kind === 'requests') {
    if (!item.clientId || !item.categoryId) return 'Оберіть мешканця та вид робіт.'
    if (!item.address?.trim() || item.address.length > 200) return 'Укажіть адресу до 200 символів.'
    if (!item.desiredAt || Number.isNaN(new Date(item.desiredAt).getTime())) return 'Укажіть бажаний час виконання.'
    if (!scopes.includes(item.workScope)) return 'Оберіть масштаб робіт.'
    if (!item.description?.trim()) return 'Коротко опишіть проблему.'
    if (!Object.hasOwn(statusLabels, item.status)) return 'Невідомий стан заявки.'
    if (item.status !== 'NEW' && !item.brigade?.trim()) return 'Для планування призначте бригаду.'
  }
  return ''
}
export function filterRequests(items, { q = '', status = '', category = '', client = '' } = {}, clients = [], categories = []) {
  const needle = q.toLocaleLowerCase('uk-UA').trim()
  return items.filter(item => (!client || item.clientId === Number(client)) && (!status || item.status === status) && (!category || item.categoryId === Number(category)) && (!needle || [item.id, item.address, item.description, item.brigade, fullName(clients.find(c => c.id === item.clientId)), categories.find(c => c.id === item.categoryId)?.name].join(' ').toLocaleLowerCase('uk-UA').includes(needle)))
}
export function seedData() {
  const day = new Date(); day.setDate(day.getDate() + 1); day.setHours(9,0,0,0)
  const at = hour => { const d = new Date(day); d.setHours(hour); return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}T${String(hour).padStart(2,'0')}:00` }
  return {
    clients: [ {id:1,firstName:'Олена',lastName:'Ковальчук',age:0}, {id:2,firstName:'Андрій',lastName:'Мельник',age:0}, {id:3,firstName:'Ірина',lastName:'Бондар',age:0}, {id:4,firstName:'Максим',lastName:'Шевченко',age:0} ],
    categories: [ {id:1,name:'Сантехнічні роботи'}, {id:2,name:'Електромонтажні роботи'}, {id:3,name:'Обслуговування будинку'}, {id:4,name:'Опалення'} ],
    requests: [
      {id:104,clientId:1,categoryId:1,address:'вул. Антоновича, 24 · кв. 18',description:'Протікає змішувач на кухні. Потрібна заміна ущільнювача.',workScope:'Локальна робота',desiredAt:at(10),brigade:'',status:'NEW'},
      {id:103,clientId:2,categoryId:2,address:'вул. Саксаганського, 51 · під’їзд 2',description:'Не працює освітлення на другому поверсі.',workScope:'Кілька приміщень',desiredAt:at(11),brigade:'Бригада №2 · електрики',status:'PLANNED'},
      {id:102,clientId:3,categoryId:4,address:'вул. Жилянська, 12 · кв. 7',description:'Перевірити радіатори та відновити циркуляцію теплоносія.',workScope:'Кілька приміщень',desiredAt:at(14),brigade:'Бригада №1 · сантехніки',status:'PLANNED'},
      {id:101,clientId:4,categoryId:3,address:'вул. Велика Васильківська, 36',description:'Відрегулювати доводчик вхідних дверей.',workScope:'Локальна робота',desiredAt:at(9),brigade:'Бригада №3 · майстри',status:'DONE'}
    ]
  }
}
