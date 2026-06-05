import request from './request'

export function createStudyPlan(data) {
  return request.post('/study-plan', data)
}

export function listStudyPlans() {
  return request.get('/study-plan/list')
}

export function completeStudyPlan(id) {
  return request.post(`/study-plan/${id}/complete`)
}

export function deleteStudyPlan(id) {
  return request.delete(`/study-plan/${id}`)
}
