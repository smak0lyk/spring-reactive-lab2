import { seedData, validate } from '../domain.mjs'
const key = 'dimservice-data-v1'
export function createDemoRepository(storage = localStorage) {
  const read = () => { const value = storage.getItem(key); if (!value) return seedData(); try { const parsed = JSON.parse(value); if (['clients','categories','requests'].every(k => Array.isArray(parsed[k]))) return parsed } catch {} return seedData() }
  const write = value => storage.setItem(key, JSON.stringify(value))
  const error = (message, status = 400) => Object.assign(new Error(message), { status })
  return {
    async list(kind) { const data = read(); write(data); return structuredClone(data[kind]) },
    async save(kind, item) {
      const problem = validate(kind, item); if (problem) throw error(problem)
      const data = read()
      if (kind === 'requests' && (!data.clients.some(c => c.id === Number(item.clientId)) || !data.categories.some(c => c.id === Number(item.categoryId)))) throw error('Оберіть наявного мешканця та вид робіт.',409)
      const index = data[kind].findIndex(x => x.id === item.id)
      if (item.id && index === -1) throw error('Запис не знайдено.',404)
      const saved = structuredClone({ ...item, id: item.id || Math.max(0,...data[kind].map(x=>x.id)) + 1 })
      if (index === -1) data[kind].push(saved); else data[kind][index] = saved
      write(data); return saved
    },
    async remove(kind,id) {
      const data = read()
      if (kind !== 'requests' && data.requests.some(r => (kind === 'clients' ? r.clientId : r.categoryId) === id)) throw error('Спочатку видаліть пов’язані заявки.',409)
      if (!data[kind].some(x=>x.id===id)) throw error('Запис не знайдено.',404)
      data[kind] = data[kind].filter(x=>x.id!==id); write(data)
    }
  }
}
