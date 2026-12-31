# Day 16: React Components, JSX, Props, HOC and Render Props

## Project overview

This frontend-only Student Management dashboard is a hands-on example of React
components and composition. It displays five sample student records, a featured
student profile, a small course catalog, and working examples of a higher-order
component (HOC) and the render props pattern. All data is local sample data; the
application does not connect to a backend.

## Objectives and exercises

- Build reusable functional components with JSX.
- Compose Header, student, course, and Footer components inside `App.jsx`.
- Pass student data through props and render five cards from an array.
- Wrap StudentList and CourseList in a `withLogger` HOC.
- Let a parent supply student-specific output through a render prop.
- Compare normal components, HOCs, and render props.

## Technologies

- React and JavaScript (JSX)
- Vite
- HTML and responsive CSS

## JSX and components

JSX is a JavaScript syntax extension that lets a component describe its UI with
HTML-like markup. A functional component is a JavaScript function that returns
JSX. Components can be composed by placing one component inside another; for
example, `App` includes the shared Header and Footer, a StudentList, and a
sidebar of examples.

## Props and reusable StudentCard

Props are read-only values passed from a parent component to a child. The student
records live separately in `src/data/students.js`. `StudentList` receives the
array, uses `map()` to render it, and passes each record's ID, name, department,
and marks to `StudentCard`. Each card is data-driven and uses the unique student
ID as its React `key`.

`StudentDetails` also receives a student through props. `App` chooses the first
sample record to demonstrate a featured profile; no state or user selection
feature is required for this exercise.

## Higher-order component: `withLogger`

A higher-order component is a function that accepts a component and returns a
new component with added behavior. `withLogger` wraps StudentList and
CourseList, preserves their props, and logs a render message to the browser
console with `useEffect`. Open the browser developer console to see the
messages. React Strict Mode may run development effects more than once as part
of its checks.

## Render props

The Render Props pattern shares a component's input or behavior through a
function prop. `RenderPropsExample` receives a `student` and a `render` callback,
then calls `render(student)`. In `App.jsx`, the parent callback decides to show
the student's name and marks in a custom summary. The reusable component owns
the surrounding panel, while its parent controls the inner presentation.

## Comparing the component patterns

| Pattern | Definition and working principle | Example here | Advantages | Basic use cases |
| --- | --- | --- | --- | --- |
| Normal component | A function receives props and returns its UI. | `StudentCard`, `StudentDetails`, `Header` | Simple, readable, and easy to compose. | Presenting a record or a shared page section. |
| Higher-order component | A function takes a component and returns an enhanced component. | `withLogger(StudentList)` and `withLogger(CourseList)` | Reuses cross-cutting behavior without changing the wrapped component. | Logging, access checks, or shared instrumentation. |
| Render props | A component calls a function prop to let its parent define part of the output. | `RenderPropsExample` calls `render(student)`. | The parent can customize rendering while reusing the component's structure or behavior. | Reusable data/behavior containers with caller-specific markup. |

Use normal components for ordinary composition. HOCs are useful when the same
enhancement should wrap multiple components. Render props are useful when a
caller needs direct control over a portion of the rendered output. These
patterns are educational examples and can coexist in a React application.

## Folder structure

```text
Day-16-React-Components-Props/
├── public/
├── src/
│   ├── components/
│   │   ├── CourseList.jsx
│   │   ├── Footer.jsx
│   │   ├── Header.jsx
│   │   ├── RenderPropsExample.jsx
│   │   ├── StudentCard.jsx
│   │   ├── StudentDetails.jsx
│   │   ├── StudentList.jsx
│   │   └── withLogger.jsx
│   ├── data/
│   │   ├── courses.js
│   │   └── students.js
│   ├── App.jsx
│   ├── App.css
│   ├── index.css
│   └── main.jsx
├── index.html
├── package.json
└── README.md
```

`src/main.jsx` mounts the React application. `src/App.jsx` composes the page and
passes sample data to its child components. `App.css` contains dashboard and
responsive component styles; `index.css` contains global styles.

## Setup and execution

Requirements: Node.js and npm. Verify their installation:

```powershell
node --version
npm --version
```

From this project folder, install dependencies and start Vite:

```powershell
npm install
npm run dev
```

Open the local URL printed by Vite (by default, `http://localhost:5173`). To
create a production build:

```powershell
npm run build
```

## Expected output

The dashboard shows the TalentNext header, a Student Management banner, five
student cards with unique IDs and marks, one featured profile, three sample
courses, a parent-rendered student summary, and the footer. The student and
course list wrappers log to the browser console.

## Exercises completed

1. Created and composed Header, Footer, StudentList, StudentDetails,
   StudentCard, and CourseList functional components.
2. Passed sample student information through props and rendered all five
   records using `map()` and stable student-ID keys.
3. Implemented and demonstrated the `withLogger` HOC on both lists.
4. Implemented a student-focused render props example whose content is supplied
   by the parent.
5. Added a comparison of normal components, HOCs, and render props.
