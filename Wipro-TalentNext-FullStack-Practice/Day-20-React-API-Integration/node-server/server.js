import { createServer } from 'node:http'
import { readFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'

const port = Number(process.env.PORT) || 3001
const dataPath = fileURLToPath(new URL('./students.json', import.meta.url))
const students = JSON.parse(readFileSync(dataPath, 'utf8'))

function sendJson(response, statusCode, data) {
  response.writeHead(statusCode, {
    'Content-Type': 'application/json; charset=utf-8',
    'Cache-Control': 'no-store',
  })
  response.end(JSON.stringify(data))
}

const server = createServer((request, response) => {
  try {
    const requestUrl = new URL(request.url, `http://${request.headers.host || 'localhost'}`)

    if (request.method !== 'GET') {
      sendJson(response, 405, { error: 'Method not allowed. This server supports GET requests only.' })
      return
    }

    if (requestUrl.pathname === '/') {
      response.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' })
      response.end('Day 20 Node.js Student JSON Server is running.')
      return
    }

    if (requestUrl.pathname === '/students') {
      sendJson(response, 200, students)
      return
    }

    const studentRoute = requestUrl.pathname.match(/^\/students\/([^/]+)\/?$/)
    if (studentRoute) {
      const studentId = Number(studentRoute[1])
      const student = Number.isSafeInteger(studentId)
        ? students.find((record) => record.id === studentId)
        : undefined

      if (!student) {
        sendJson(response, 404, { error: `Student with ID "${studentRoute[1]}" was not found.` })
        return
      }

      sendJson(response, 200, student)
      return
    }

    sendJson(response, 404, { error: 'Route not found.' })
  } catch (error) {
    console.error('Request handling failed:', error)
    sendJson(response, 500, { error: 'An unexpected server error occurred.' })
  }
})

server.listen(port, () => {
  console.log(`Node.js Student JSON Server listening at http://localhost:${port}`)
})
