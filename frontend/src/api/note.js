import request from './request'

export function createNote(data) {
  return request.post('/note', data)
}

export function listNotes() {
  return request.get('/note/list')
}

export function searchNotes(keyword) {
  return request.get('/note/search', { params: { keyword } })
}

export function updateNote(id, data) {
  return request.put(`/note/${id}`, data)
}

export function deleteNote(id) {
  return request.delete(`/note/${id}`)
}

export function exportNotes() {
  return request.get('/note/export', { responseType: 'blob' })
}
