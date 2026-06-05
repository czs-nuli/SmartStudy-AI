import request from './request'
import { getStoredUser } from '../utils/auth'

export function ask(data) {
  return request.post('/query/ask', data)
}

export async function askStream(data, handlers = {}) {
  const user = getStoredUser()
  const response = await fetch('/api/query/ask-stream', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8',
      Accept: 'text/event-stream',
      ...(user?.token ? { Authorization: `Bearer ${user.token}` } : {})
    },
    body: JSON.stringify(data)
  })

  if (!response.ok || !response.body) {
    throw new Error('流式问答请求失败')
  }

  const reader = response.body.getReader()
  const decoder = new TextDecoder('utf-8')
  let buffer = ''

  while (true) {
    const { value, done } = await reader.read()
    if (done) break
    buffer += decoder.decode(value, { stream: true })
    const events = buffer.split('\n\n')
    buffer = events.pop() || ''
    for (const eventText of events) {
      handleSseEvent(eventText, handlers)
    }
  }

  if (buffer.trim()) {
    handleSseEvent(buffer, handlers)
  }
}

function handleSseEvent(eventText, handlers) {
  const lines = eventText.split('\n')
  let eventName = 'message'
  const dataLines = []
  for (const line of lines) {
    if (line.startsWith('event:')) {
      eventName = line.slice(6).trim()
    } else if (line.startsWith('data:')) {
      dataLines.push(line.slice(5).trimStart())
    }
  }
  const rawData = dataLines.join('\n')
  if (!rawData) return
  if (eventName === 'references') {
    try {
      handlers.onReferences?.(JSON.parse(rawData))
    } catch {
      handlers.onReferences?.([])
    }
  } else if (eventName === 'error') {
    handlers.onError?.(rawData)
  } else {
    handlers.onMessage?.(rawData)
  }
}
