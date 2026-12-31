# Day 18: React Hooks, Refs, Lifecycle and Forms

## Project overview

A frontend-only Student Management learning dashboard for practicing React
`useRef`, class and function component lifecycles, `useEffect`, and controlled
and uncontrolled forms. The demos use only local, illustrative student data.
Form submissions are displayed in the browser and are not sent to a backend.

## Objectives and exercises

1. Focus an input using `useRef`.
2. Read uncontrolled student form fields from refs on submit.
3. Focus and highlight a referenced DOM panel without direct DOM styling.
4. Demonstrate class component mount, update, and unmount lifecycle methods.
5. Demonstrate corresponding function component behavior with `useEffect`.
6. Submit a controlled student registration form with field-specific validation.
7. Compare controlled and uncontrolled input patterns.

## Technology

- React and JavaScript (JSX)
- Vite
- HTML and responsive CSS
- React hooks: `useRef`, `useState`, and `useEffect`
- React class component lifecycle methods

## Understanding `useRef`

`useRef(initialValue)` returns a stable ref object with a mutable `.current`
property. When passed to an element's `ref` prop, React assigns that DOM element
to `.current` after it mounts. Updating a ref does not itself trigger a
re-render.

### Input focus

`InputFocusDemo` attaches a ref to an input and calls its `focus()` method from
the Focus Input button. This is a focused imperative action for a user-facing
interaction.

### Reading uncontrolled inputs

`UncontrolledStudentForm` does not store input text in React state. Refs point
to the name, roll number, and email elements; submission reads and validates
their current values. On success it displays the submitted sample details and
resets the form. It checks that all values are present and that the email uses
a basic valid format.

### DOM element access

`DOMAccessDemo` uses a ref to focus a message panel. React state controls the
highlight class; the component does not assign inline styles or otherwise
mutate the DOM directly.

## Controlled vs uncontrolled components

| Pattern | Where the current value lives | This project |
| --- | --- | --- |
| Controlled | React state; `value` is set from state and `onChange` updates it. | `StudentRegistrationForm` |
| Uncontrolled | The DOM input; a ref reads the value when needed. | `UncontrolledStudentForm` |

Controlled inputs make it straightforward to validate and render field-level
feedback as state changes. Uncontrolled inputs can be concise for simple forms
that only need values at submission time.

## Class component lifecycle

`StudentLifecycleClass` displays a student profile and logs lifecycle activity:

- `componentDidMount()` runs after the component is inserted into the page.
- `componentDidUpdate(previousProps)` runs after an update; this example logs
  when the student's name prop changes.
- `componentWillUnmount()` runs just before the component is removed.

The parent `LifecycleDemo` controls mounting and unmounting and supplies
different student profiles to demonstrate updates. Open the browser console,
then use Show next student and Mount/Unmount examples to observe the messages.

## `useEffect` and lifecycle comparison

`StudentLifecycleHooks` uses two effects:

- An effect with an empty dependency array logs setup on mount and returns a
  cleanup function that logs when the component unmounts.
- An effect depending on `student` logs when the student prop changes (and also
  runs for the initial value).

| Class lifecycle method | Function component equivalent in this demo |
| --- | --- |
| `componentDidMount` | Effect setup after render (`useEffect(..., [])`). |
| `componentDidUpdate` | Effect with dependencies; runs after initial render and when a dependency changes. |
| `componentWillUnmount` | Cleanup function returned by an effect. |

These are conceptual correspondences rather than a one-to-one mapping for all
cases. In development, React Strict Mode may run effect setup and cleanup an
extra time to help reveal unsafe side effects; duplicate console messages in
that mode are expected.

## Registration form and validation

`StudentRegistrationForm` is a reusable controlled form for Student Name, Roll
Number, Email, Department, and Gender. Values are held in `useState`, and
`onChange` keeps each field synchronized with React. A valid submission is
displayed as a local confirmation, and the fields reset.

`validateRegistration` in `registrationValidation.js` applies these rules:

- Student name, roll number, and email are required (whitespace-only values
  count as empty).
- Email must match a basic `name@domain` format.
- Roll number must contain 3-20 letters, digits, or hyphens.
- A department and gender option must be selected.
- Invalid submissions are prevented and show messages next to the affected
  fields.

No external form validation package is used.

## Folder structure

```text
Day-18-React-Hooks/
├── public/
├── src/
│   ├── components/
│   │   ├── DOMAccessDemo.jsx
│   │   ├── FormValidation.jsx
│   │   ├── InputFocusDemo.jsx
│   │   ├── registrationValidation.js
│   │   ├── StudentLifecycleClass.jsx
│   │   ├── StudentLifecycleHooks.jsx
│   │   ├── StudentRegistrationForm.jsx
│   │   └── UncontrolledStudentForm.jsx
│   ├── App.jsx
│   ├── App.css
│   ├── index.css
│   └── main.jsx
├── index.html
├── package.json
└── README.md
```

## Setup and execution

Requirements: Node.js and npm. Verify they are available:

```powershell
node --version
npm --version
```

From the Day 18 project folder, install dependencies and start Vite:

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

The dashboard presents focus and DOM access demos, a ref-based uncontrolled
form, a controlled registration form with field-level errors, and class and
hook-based student profiles. Buttons and form submissions demonstrate each
behavior without a server.

## Exercises completed

- `useRef` focus, reading form values, and DOM element access.
- Class `componentDidMount`, `componentDidUpdate`, and
  `componentWillUnmount` logging.
- Function component mount, prop update, and cleanup logging with `useEffect`.
- Controlled registration with required-field, email, roll number, department,
  and gender validation.
- Uncontrolled registration using refs and simple validation.
- Responsive layout, learning descriptions, and lifecycle/form pattern
  documentation.
