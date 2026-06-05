export function getStoredUser() {
  const raw = localStorage.getItem('user')
  if (!raw) return null
  try {
    const user = JSON.parse(raw)
    if (!user?.token) {
      localStorage.removeItem('user')
      return null
    }
    return user
  } catch {
    localStorage.removeItem('user')
    return null
  }
}

export function setStoredUser(user) {
  localStorage.setItem('user', JSON.stringify(user))
}

export function clearStoredUser() {
  localStorage.removeItem('user')
}
