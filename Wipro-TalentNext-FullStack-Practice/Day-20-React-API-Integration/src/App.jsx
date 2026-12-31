import { Route, Routes } from 'react-router-dom'
import './App.css'
import Footer from './components/Footer.jsx'
import Header from './components/Header.jsx'
import About from './pages/About.jsx'
import Dashboard from './pages/Dashboard.jsx'
import DashboardOverview from './pages/DashboardOverview.jsx'
import Home from './pages/Home.jsx'
import NotFound from './pages/NotFound.jsx'
import StudentCourses from './pages/StudentCourses.jsx'
import StudentDetailsPage from './pages/StudentDetails.jsx'
import StudentProfile from './pages/StudentProfile.jsx'
import Students from './pages/Students.jsx'

function App() {
  return (
    <div className="app-shell">
      <Header />
      <main className="main-content">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/students" element={<Students />} />
          <Route path="/students/:id" element={<StudentDetailsPage />} />
          <Route path="/dashboard" element={<Dashboard />}>
            <Route index element={<DashboardOverview />} />
            <Route path="profile" element={<StudentProfile />} />
            <Route path="courses" element={<StudentCourses />} />
          </Route>
          <Route path="/about" element={<About />} />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </main>
      <Footer />
    </div>
  )
}

export default App
