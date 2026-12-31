# Day 17: React State and Events

## Project overview

A frontend-only Student Management dashboard for practicing React props, state,
and event handling. It includes a reusable student card, a stateful counter,
five-subject marks calculator, live student search, and an interactive
registration form. Data and form submissions stay in memory; there is no
backend connection.

## Objectives and exercises

1. Pass student ID, name, department, and marks to a reusable `StudentCard`
   component using props.
2. Use `useState` to build a counter with increment, decrement, and reset
   actions.
3. Validate five subject marks, then calculate total, average, and Pass/Fail.
4. Search sample students by name, ID, or department as the user types.
5. Demonstrate `onClick`, `onChange`, and `onSubmit` in a controlled
   registration form.
6. Explain state, props, `useState`, React events, and controlled inputs in the
   dashboard and this README.

## Technology stack

- React and JavaScript (JSX)
- Vite
- HTML and responsive CSS
- React `useState` hook

## Props, state, and `useState`

**Props** are read-only values passed from a parent component to a child.
`StudentSearch` passes each student's ID, name, department, and marks to
`StudentCard`, so the card can be reused for each result without owning or
hardcoding the record data.

**State** is data managed by a component that can change as a user interacts
with the page. `useState(initialValue)` returns the current value and a setter.
Calling the setter schedules React to render the component with the updated
value. Props flow into a component from its parent; state is managed within the
component that uses it.

The form controls and search field are **controlled inputs**: their `value`
comes from React state, and `onChange` updates that state. This keeps the
displayed value and the application's current data in sync.

## Event handling

React event handlers are functions passed to JSX props:

- `onClick` handles button actions, such as counter changes and clearing a
  form.
- `onChange` updates controlled search, marks, and registration inputs.
- `onSubmit` validates and handles the registration form. It calls
  `event.preventDefault()` to prevent a browser page reload. The marks
  calculator also handles its form submission this way.

## Exercise behavior and validation

### Counter

The counter starts at zero and offers Increment, Decrement, and Reset buttons.
Decrement uses a functional state update and clamps the value at zero, so it
cannot become negative.

### Marks calculator

Enter marks for Mathematics, Science, English, Computer Science, and Social
Studies. Each value must be present and between 0 and 100 inclusive; decimal
marks are accepted. Submit to see the total out of 500 and average percentage.
The result is **Pass** only if every subject is at least 35; otherwise it is
**Fail**. Invalid or missing marks show a validation message, and changing a
mark clears the previous result so stale calculations are not shown.

### Student search

The sample records are exported from `src/data/students.js`. Search filters the
records case-insensitively by name, ID, or department on every input change.
When no record matches, an empty-state message is displayed.

### Registration form

The form contains Student ID, Student name, and Department fields. All are
required after trimming whitespace. `onChange` stores their values in state,
`onSubmit` validates and displays the submitted details, and the Clear form
button uses `onClick` to reset the form. Submission is a local demonstration;
it does not add a record to a server or persistent database.

## Folder structure

```text
Day-17-React-State-Events/
├── public/
├── src/
│   ├── components/
│   │   ├── Counter.jsx
│   │   ├── MarksCalculator.jsx
│   │   ├── StudentCard.jsx
│   │   ├── StudentRegistration.jsx
│   │   └── StudentSearch.jsx
│   ├── data/
│   │   └── students.js
│   ├── App.jsx
│   ├── App.css
│   ├── index.css
│   └── main.jsx
├── index.html
├── package.json
└── README.md
```

`src/main.jsx` mounts the React application. `src/App.jsx` arranges the
exercises. Each interactive exercise is kept in its own component, and the
student sample records are separate from those components.

## Setup and run

Install Node.js and npm if they are not already installed. Check the available
versions with:

```powershell
node --version
npm --version
```

From the project directory, install dependencies and start Vite:

```powershell
npm install
npm run dev
```

Open the local address printed by Vite (by default, `http://localhost:5173`).
Create a production build with:

```powershell
npm run build
```

## Expected output

The dashboard displays the live student search and matching cards, marks
calculator, counter, registration form, and a short state/events concept guide.
Searching, calculating, counter buttons, form validation, submission, and
clearing operate entirely in the browser.
