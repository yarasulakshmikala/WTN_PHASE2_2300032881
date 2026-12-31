# Day 20: React Routing, Node.js, and Student API Integration

## Project overview

A React student-management frontend and a separate Node.js practice server.
The project demonstrates nested and dynamic client-side routes, Node.js core
modules, an in-memory JSON HTTP API, and a configurable React client for the
existing Day 14 Spring Boot Student Service through its API Gateway.

The React directory uses the Spring Boot API. It does not silently substitute
local sample records when the API is unavailable; instead it displays loading
and error feedback. Dashboard examples and the standalone Node server use
separate sample data. No database or credentials are included in this project.

## Technology

- React, JSX, JavaScript, and Vite
- React Router DOM
- Node.js built-in `http`, `fs`, `stream`, `buffer`, and `os` modules
- Fetch API
- Existing Spring Boot Student Service and API Gateway (Day 14 project)
- Responsive CSS

## React Router

`BrowserRouter` in `src/main.jsx` keeps the UI synchronized with the browser URL.
`Routes` matches the current route and `Route` connects paths to page
components. `Link` navigates without a full reload, `NavLink` adds an active
class for the selected route, `Outlet` renders a nested child route inside its
parent layout, and `useNavigate` performs navigation from event handlers.

### Nested dashboard routes

The `/dashboard` route renders the shared `Dashboard` layout. Its nested routes
are:

- `/dashboard` - Dashboard Overview
- `/dashboard/profile` - Student Profile
- `/dashboard/courses` - Student Courses

The parent layout's `<Outlet />` is the render location for these child pages.
Use the dashboard sub-navigation to switch between them.

### Dynamic student details

The `/students/:id` route renders the Student Details page. `useParams()` reads
the `id` URL segment. Sample IDs such as `S-201` resolve from
`src/data/students.js`; numeric IDs are requested from the Spring Boot API. A
missing sample record or backend 404 is rendered as **Student Not Found**.
Details offers Back, Students, and Dashboard navigation controls.

## Node.js fundamentals and JSON server

`node-server/server.js` uses Node's built-in `http` module. It loads
`students.json` once at startup into memory, returns JSON with the proper
`Content-Type`, validates student IDs, and handles unknown paths and methods.
It does not write changes back to the data file.

| Method | Path | Success | Failure |
| --- | --- | --- | --- |
| GET | `/` | `200 text/plain` server status | - |
| GET | `/students` | `200 application/json` student array | - |
| GET | `/students/:id` | `200 application/json` student object | `404` for invalid or unknown ID |
| Other methods | Any path | - | `405 application/json` |
| GET | Unknown path | - | `404 application/json` |

The server uses port `3001` by default; set `PORT` to choose another port.

### Modules

`examples/modules.js` imports the built-in `node:os` module and a custom
`greeting.js` module. Node also supports CommonJS `require`; this project uses
ES module `import`/`export` syntax as declared by `node-server/package.json`.

### npm and package.json

The root `package.json` describes and manages the React app and its dependencies.
`node-server/package.json` provides scripts for the standalone server and
examples; the Node examples use built-in modules and need no third-party
packages. `npm install` resolves the React app dependencies and records exact
versions in `package-lock.json`.

### Buffers

`examples/buffers.js` creates a Buffer from UTF-8 text and prints its text, byte
length, and hexadecimal bytes. Buffers represent raw binary data and are useful
for files, network packets, and other data that is not already JavaScript text.

### Streams

`examples/streams.js` pipes a readable file stream into a writable file stream
using `pipeline`. Stream processing handles chunks incrementally and can avoid
loading a large file fully into memory. Running it creates
`examples/stream-output.txt`.

### File system

`examples/filesystem.js` reads the example input with both synchronous
`readFileSync` and asynchronous `readFile`, then writes an output file with
`writeFile`. A synchronous operation blocks the event loop until it finishes;
asynchronous file operations allow Node to continue processing other work.
Running the example creates `examples/filesystem-output.txt`.

## Spring Boot REST API integration

### Backend inspected

The existing backend was inspected at
`Wipro-TalentNext-FullStack-Practice/Day-14-Backend-Mini-Project`. Its Student
Controller defines these routes:

| Method | Path | React use |
| --- | --- | --- |
| GET | `/api/students` | Load the directory |
| GET | `/api/students/{id}` | Load dynamic student details |
| POST | `/api/students` | Register a student |
| PUT | `/api/students/{id}` | Update a student |
| DELETE | `/api/students/{id}` | Delete after confirmation |

The request fields match the existing `StudentRequest`: `name`, `email`,
`department`, `phone`, and `dateOfBirth` (ISO date, optional). The response
includes `id` with those student fields.

`src/services/studentApi.js` provides reusable Fetch API calls and is configured
with `VITE_STUDENT_API_BASE_URL`. By default this is `/api/students`. Vite
proxies `/api` requests to `http://localhost:8080`, the existing Day 14 API
Gateway. Set `STUDENT_API_PROXY_TARGET` to use another backend gateway address.

The Spring Boot student list endpoint supports `name`, `email`, and
`department` query parameters, but not ID search. The UI filters the records
already retrieved from the list endpoint in the browser by name, ID, or
department; it does not claim to call a backend ID search endpoint.

The Student page shows loading and API error states, offers registration, and
asks for confirmation before deleting. Details uses the dynamic route to fetch
and edit a student. API updates use PUT. Network and backend validation errors
are surfaced in the UI.

### Backend startup and CORS

The Day 14 Gateway currently routes `/api/students/**` to the Student Service
and does not define a CORS policy. During local Vite development, the Vite
proxy forwards requests server-side, so the browser uses the same Vite origin
and does not require a Spring CORS change.

To start the existing backend, use its README and environment sample. From a
PowerShell terminal:

```powershell
Set-Location D:\WTN_PHASE2\Wipro-TalentNext-FullStack-Practice\Day-14-Backend-Mini-Project
Copy-Item .env.example .env
# Edit .env and set local-only database passwords.
.\mvnw.cmd -DskipTests package
docker compose config
docker compose up -d --build
```

The backend Gateway is `http://localhost:8080`. Its Compose setup requires
Docker Desktop and Java 21 for packaging. Stop it with `docker compose down`
from the Day 14 folder.

For a deployed frontend that calls the API directly from a different origin,
configure CORS on the backend/API Gateway for the frontend origin (for local
Vite, `http://localhost:5173`), the required GET/POST/PUT/DELETE/OPTIONS
methods, and the `Content-Type`/`Accept` headers. The backend was not changed in
this exercise.

## Folder structure

```text
Day-20-React-API-Integration/
├── node-server/
│   ├── examples/
│   │   ├── buffers.js
│   │   ├── filesystem.js
│   │   ├── greeting.js
│   │   ├── modules.js
│   │   ├── stream-input.txt
│   │   └── streams.js
│   ├── package.json
│   ├── server.js
│   └── students.json
├── src/
│   ├── components/
│   │   ├── ErrorMessage.jsx
│   │   ├── Footer.jsx
│   │   ├── Header.jsx
│   │   ├── Loading.jsx
│   │   ├── StudentDetails.jsx
│   │   ├── StudentForm.jsx
│   │   └── StudentList.jsx
│   ├── data/
│   │   ├── courses.js
│   │   └── students.js
│   ├── pages/
│   │   ├── About.jsx
│   │   ├── Dashboard.jsx
│   │   ├── DashboardOverview.jsx
│   │   ├── Home.jsx
│   │   ├── NotFound.jsx
│   │   ├── StudentCourses.jsx
│   │   ├── StudentDetails.jsx
│   │   ├── StudentProfile.jsx
│   │   └── Students.jsx
│   ├── services/studentApi.js
│   ├── App.jsx
│   ├── App.css
│   ├── index.css
│   └── main.jsx
├── .env.example
├── index.html
├── package.json
├── vite.config.js
└── README.md
```

## Setup and run

Requirements: Node.js and npm. Check versions:

```powershell
node --version
npm --version
```

From the Day 20 project folder:

```powershell
npm install
Copy-Item .env.example .env
npm run dev
```

Open the Vite URL printed in the terminal (normally `http://localhost:5173`).
The React directory requires the Day 14 services to be running for API-backed
records; without them, it displays a connection error. To create a production
build:

```powershell
npm run build
```

## Run the Node.js server

In another PowerShell terminal:

```powershell
Set-Location D:\WTN_PHASE2\Wipro-TalentNext-FullStack-Practice\Day-20-React-API-Integration\node-server
npm start
```

Test `http://localhost:3001/`, `http://localhost:3001/students`, and
`http://localhost:3001/students/101` in a browser. Use `Ctrl+C` in the server
terminal to stop it. A custom port can be set for the current PowerShell
session with `$env:PORT=3002` before `npm start`.

Run the Node.js examples from the `node-server` directory:

```powershell
npm run example:modules
npm run example:buffers
npm run example:streams
npm run example:filesystem
```

The stream and filesystem examples create output text files when run.

## Troubleshooting

- **React Student API connection error:** Start Day 14 services and check
  `http://localhost:8080/api/students`. Adjust `STUDENT_API_PROXY_TARGET` if
  Gateway uses another host or port; restart Vite after changing `.env`.
- **Direct browser CORS error:** Use the Vite proxy in development, or configure
  the Gateway CORS policy for the deployed frontend origin.
- **Student update/create validation error:** Check required name, valid email,
  department, and the backend's date-of-birth validation.
- **Node server port in use:** Set a free port, for example
  `$env:PORT=3002; npm start`.
- **Node JSON data not reloaded:** Restart the server after changing
  `students.json`; the array is loaded into memory at process startup.

## Exercises completed

- Nested Dashboard Overview, Student Profile, and Student Courses routes using
  `Outlet`.
- Dynamic `/students/:id` details using `useParams`, including a not-found
  state and Back/Dashboard navigation.
- React navigation with `Link`, `NavLink`, and `useNavigate`.
- Built-in Node HTTP server with JSON list/detail routes and status handling.
- Custom/built-in modules, npm scripts, buffers, readable/writable streams, and
  synchronous/asynchronous file system examples.
- Configurable React Spring Boot API client for student registration, listing,
  client-side search, detail retrieval/update, and confirmed deletion.
