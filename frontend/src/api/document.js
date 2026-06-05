import request from './request'

export function uploadText(data) {
  return request.post('/document/upload-text', data)
}

export function uploadFile(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/document/upload-file', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function listDocuments() {
  return request.get('/document/list')
}

export function searchDocuments(keyword) {
  return request.get('/document/search', { params: { keyword } })
}

export function getDocument(id) {
  return request.get(`/document/${id}`)
}

export function listChunks(id) {
  return request.get(`/document/${id}/chunks`)
}

export function deleteDocument(id) {
  return request.delete(`/document/${id}`)
}
