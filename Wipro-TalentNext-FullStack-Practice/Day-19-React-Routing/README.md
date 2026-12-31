# Day 19: React Router and Context API

## Project overview

A frontend-only Student Management System for practicing React Router,
Context API, and protected routes. The application contains Home, Students,
Courses, About, Login, a protected Student Dashboard, and a not-found page.
Student and course records are sample data; there is no backend.

The login is a deliberately simple learning demonstration. It keeps
authentication in memory, uses example credentials shown on the Login page,
and is not production authentication. It does not store real passwords or
connect to an authentication service.

## Objectives and exercises

- Build separate page components with a shared Header and Footer.
- Navigate using React Router links and highlight the active route.
- Display a Not Found page for unknown paths.
- Share student data through StudentContext and consume it in multiple pages.
- Demonstrate a simple AuthContext login and logout.
- Protect the Student Dashboard and return unauthenticated visitors to Login.
- Restore the requested destination after a successful login.

## Technology stack

- React and JavaScript (JSX)
- Vite
- React Router DOM
- React Context API and hooks
- HTML and responsive CSS

## React Router

React Router maps a URL path to a page component and updates the displayed
route without reloading the application.

- `BrowserRouter` uses the browser history API to keep the current URL and UI
  in sync. It wraps the app in `src/main.jsx`.
- `Routes` selects the matching route definition.
- `Route` connects a path to its page element. The `*` route displays NotFound
  when no other route matches.
- `Link` navigates from page content without a full reload.
- `NavLink` creates navigation links and applies its active state to the
  current page.

The app intentionally uses only top-level routes. Nested routing and dynamic
student-ID routes are not part of this practice.

## Context API and shared student data

Context makes a value available to components below a provider without passing
it through every intermediate component as props.

- `createContext` creates a context object.
- A provider supplies the shared value to its descendants.
- `useContext` reads the nearest provider's value from a function component.

`StudentProvider` in `src/context/StudentContext.jsx` shares the student list
and its count. The Home, Students, and protected Dashboard pages read this data
with the `useStudents` hook in `src/hooks/useStudents.js`. The sample records
themselves live separately in `src/data/students.js`.

## Authentication context and demo credentials

`AuthProvider` in `src/context/AuthContext.jsx` holds the current demo user in
React state and exposes `login`, `logout`, and `isAuthenticated` to consumers.
The `useAuth` hook in `src/hooks/useAuth.js` reads those values from context.
The Header displays the signed-in name and a Log out button after login. The
Login page shows the sample credentials:

- Username: `student`
- Password: `learn-react`

These are only hardcoded example values to demonstrate context. The app does
not persist the login across reloads, verify identity with a server, encrypt
credentials, or provide security. Do not use this pattern for real users.

## Protected routes and redirect behavior

`ProtectedRoute` reads authentication status from AuthContext. If a visitor
does not have a demo session, it redirects them to `/login` and stores the
requested location in router state. After valid login, Login navigates back to
that requested path (or to `/dashboard` when there was no prior destination).
Logging out clears the in-memory user and returns to Login.

## Pages and components

- **Home:** introduction and shared student count.
- **Students:** sample directory read from StudentContext.
- **Courses:** sample course catalog.
- **About:** brief explanation of the learning goals.
- **Login:** demo credential form with invalid-login feedback.
- **StudentDashboard:** protected view with shared student summaries.
- **NotFound:** fallback page for invalid paths.
- **Header / Footer:** common layout and navigation.

## Folder structure

```text
Day-19-React-Routing/
├── public/
├── src/
│   ├── components/
│   │   ├── Footer.jsx
│   │   ├── Header.jsx
│   │   └── ProtectedRoute.jsx
│   ├── context/
│   │   ├── AuthContext.jsx
│   │   ├── StudentContext.jsx
│   │   ├── authContextValue.js
│   │   └── studentContextValue.js
│   ├── data/
│   │   ├── courses.js
│   │   └── students.js
│   ├── hooks/
│   │   ├── useAuth.js
│   │   └── useStudents.js
│   ├── pages/
│   │   ├── About.jsx
│   │   ├── Courses.jsx
│   │   ├── Home.jsx
│   │   ├── Login.jsx
│   │   ├── NotFound.jsx
│   │   ├── Student.jsx
│   │   └── StudentDashboard.jsx
│   ├── App.jsx
│   ├── App.css
│   ├── index.css
│   └── main.jsx
├── index.html
├── package.json
└── README.md
```

## Setup and execution

Requirements: Node.js and npm. Check the installed versions:

```powershell
node --version
npm --version
```

From the project directory, install dependencies and start the Vite server:

```powershell
npm install
npm run dev
```

Open the local URL printed by Vite (by default `http://localhost:5173`).
Create a production build with:

```powershell
npm run build
```

## Expected output

The Header links navigate between the four public pages and show the active
route. The Login page accepts the displayed demo credentials. Visiting
`/dashboard` before login redirects to Login; after a valid login the dashboard
shows shared student information. Logging out returns to Login. An unknown
path displays the Not Found page.

## Exercises completed

1. Created the requested page components, common Header/Footer, and local
   sample student/course records.
2. Configured BrowserRouter, Routes, Route, Link/NavLink, and a fallback route.
3. Added StudentContext and shared student data on Home, Students, and
   Dashboard.
4. Added AuthContext, demo login, invalid-credential feedback, login status,
   and logout controls.
5. Protected the dashboard and implemented login redirect/return behavior.
