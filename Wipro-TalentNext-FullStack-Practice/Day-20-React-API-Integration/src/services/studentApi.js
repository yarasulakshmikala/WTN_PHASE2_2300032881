const studentApiBaseUrl = import.meta.env.VITE_STUDENT_API_BASE_URL || '/api/students'

async function request(path = '', options = {}) {
  const headers = { Accept: 'application/json', ...options.headers }

  if (options.body) {
    headers['Content-Type'] = 'application/json'
  }

  let response
  try {
    response = await fetch(`${studentApiBaseUrl}${path}`, { ...options, headers })
  } catch {
    throw new Error(
      'Could not reach the Student API. Start the Day 14 services or check the configured API URL.',
    )
  }

  if (response.status === 204) {
    return null
  }

  const responseText = await response.text()
  let body = null
  if (responseText) {
    try {
      body = JSON.parse(responseText)
    } catch {
      body = null
    }
  }

  if (!response.ok) {
    const validationMessages = body?.validationErrors
      ? Object.values(body.validationErrors).join(' ')
      : ''
    const message = validationMessages || body?.message || `Student API request failed (${response.status}).`
    const error = new Error(message)
    error.status = response.status
    throw error
  }

  return body
}

export const studentApi = {
  getAll: () => request(),
  getById: (id) => request(`/${encodeURIComponent(id)}`),
  create: (student) => request('', { method: 'POST', body: JSON.stringify(student) }),
  update: (id, student) =>
    request(`/${encodeURIComponent(id)}`, { method: 'PUT', body: JSON.stringify(student) }),
  remove: (id) => request(`/${encodeURIComponent(id)}`, { method: 'DELETE' }),
}

export { studentApiBaseUrl }
