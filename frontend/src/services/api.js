import axios from 'axios'
const http = axios.create({ baseURL: '/api', timeout: 12000, headers: { Accept: 'application/json' } })
export function clearAuth() { delete http.defaults.headers.common.Authorization }
export async function signIn(username,password) {
  const token = 'Basic ' + btoa(unescape(encodeURIComponent(`${username}:${password}`)))
  try { const {data} = await http.get('/me',{headers:{Authorization:token}}); http.defaults.headers.common.Authorization = token; return data }
  catch(error) { clearAuth(); throw error }
}
export const api = {
  async list(kind) { return (await http.get('/'+kind)).data },
  async save(kind,item) { return (await (item.id ? http.put(`/${kind}/${item.id}`,item) : http.post('/'+kind,item))).data },
  async remove(kind,id) { await http.delete(`/${kind}/${id}`) }
}
export function errorText(error) {
  const code = error.response?.status || error.status
  if (code===401) return 'Сесію завершено. Увійдіть у систему ще раз.'
  if (code===403) return 'Недостатньо прав для цієї дії.'
  if (code===409) return 'Запис пов’язаний з іншими даними або вже існує. Перевірте пов’язані заявки.'
  if (code===404) return 'Запис уже видалено. Оновіть сторінку.'
  if (!error.response && !error.status && error.isAxiosError) return 'Сервер недоступний. Перевірте його запуск і налаштування API_TARGET.'
  return error.response?.data?.detail || error.message || 'Не вдалося виконати дію.'
}
