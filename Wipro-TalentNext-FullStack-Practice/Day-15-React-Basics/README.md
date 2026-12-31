# Day 15: React Basics

## Project overview

A beginner-friendly React application for the Wipro TalentNext hands-on lab on React introduction and project setup. The page renders a reusable student welcome card from static sample data.

## Objective

- Check the installed Node.js and npm versions.
- Create a React application with Vite directly in this folder.
- Explore the main files in a React project.
- Build and import a functional JSX component that displays sample student details.

## Technologies used

- React and JavaScript (JSX)
- Vite
- Node.js and npm
- HTML and CSS

No backend connection or later-day exercises are included.

## Exercise 1: Verify Node.js and npm

Node.js includes the JavaScript runtime used to run Vite tooling; npm installs the project dependencies. Node.js and npm were already available in the development environment:

```text
node --version  -> v22.18.0
npm --version   -> 10.9.3
```

Check the versions on another machine with:

```powershell
node --version
npm --version
```

If either command is unavailable, install the current Node.js LTS release from [nodejs.org](https://nodejs.org/), which includes npm, then open a new terminal and rerun both checks.

## Exercise 2: Create a React application with Vite

The Vite React scaffold was created directly inside the existing Day 15 folder; there is no nested app folder. The equivalent setup commands are:

```powershell
npm create vite@latest . -- --template react
npm install
```

Run the development server:

```powershell
npm run dev
```

Vite prints a local URL (usually `http://localhost:5173`). Open it in a browser. Stop the server with `Ctrl+C`.

## Exercise 3: Understand the project structure

| File/folder | Purpose |
|---|---|
| `package.json` | Project metadata, dependencies, and npm scripts such as `dev`, `build`, and `preview`. |
| `src/` | Application source code: React components and their styles. |
| `public/` | Static files served as-is from the site root, such as the favicon. |
| `src/App.jsx` | Main page component. It supplies sample student data and composes the `Welcome` component. |
| `src/main.jsx` | JavaScript entry point. It creates a React root and renders `App` into the HTML element with ID `root`. |
| `index.html` | Vite's HTML entry document. Its `#root` element is the mount point for React. |
| `src/components/Welcome.jsx` | Reusable functional component that displays student fields and a welcome message. |
| `src/components/Welcome.css` | Responsive visual styles for the student welcome card. |
| `src/App.css` | Layout and responsive styles for the page around the card. |
| `src/index.css` | Global page defaults and shared base styles. |

### How React renders this page

`index.html` provides `<div id="root"></div>`. `src/main.jsx` calls `createRoot(...)` and renders `<App />` into that element. `App.jsx` defines sample data and passes it to `<Welcome student={student} />` as a prop. `Welcome.jsx` uses JSX to turn that data into accessible HTML elements.

The welcome component is reusable: another page can import it and pass a different student object with the same fields.

## Exercise 4: Welcome component

The card displays:

- **Student Name:** Sample Learner
- **Student ID:** WTN-DEMO-001
- **Department:** Computer Science
- **College:** TalentNext Demo College
- A short welcome message

The values are sample data only; no personal student information is used.

## Expected output

The page has an introductory heading and a responsive welcome card. The card includes a sample-profile badge, student details, and a welcome message. On narrow screens the layout becomes a single column and labels stack above their values.

## Build and verification

Install dependencies and build the production bundle:

```powershell
npm install
npm run build
```

The Vite build writes static output to `dist/`. To serve that output locally:

```powershell
npm run preview
```

## Exercises completed

1. Verified the installed Node.js and npm versions.
2. Created the React/Vite project in this existing folder.
3. Documented the key files and React entry/render flow.
4. Built a reusable functional `Welcome` component with sample student information and responsive CSS.
