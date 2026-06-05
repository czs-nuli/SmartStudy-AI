import request from './request'

export function getAiStatus() {
  return request.get('/ai/status')
}

export function refreshEmbeddings() {
  return request.post('/ai/refresh-embeddings')
}
