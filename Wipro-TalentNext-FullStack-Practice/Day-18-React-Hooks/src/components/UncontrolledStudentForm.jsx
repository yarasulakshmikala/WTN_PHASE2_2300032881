import { useRef, useState } from 'react'

function UncontrolledStudentForm() {
  const nameRef = useRef(null)
  const rollNumberRef = useRef(null)
  const emailRef = useRef(null)
  const [submittedStudent, setSubmittedStudent] = useState(null)
  const [error, setError] = useState('')

  function handleSubmit(event) {
    event.preventDefault()
    const student = {
      name: nameRef.current.value.trim(),
      rollNumber: rollNumberRef.current.value.trim(),
      email: emailRef.current.value.trim(),
    }

    if (!student.name || !student.rollNumber || !student.email) {
      setError('Complete all three fields before submitting.')
      setSubmittedStudent(null)
      return
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(student.email)) {
      setError('Enter a valid email address.')
      setSubmittedStudent(null)
      return
    }

    setError('')
    setSubmittedStudent(student)
    event.currentTarget.reset()
  }

  return (
    <section className="demo-card" aria-labelledby="uncontrolled-heading">
      <div className="card-title-row">
        <span className="step-badge">02</span>
        <div>
          <p className="eyebrow">useRef · FORM VALUES</p>
          <h2 id="uncontrolled-heading">Uncontrolled student form</h2>
        </div>
      </div>
      <p className="card-copy">
        The browser owns these input values; refs read them only when submitted.
      </p>
      <form className="form-grid" onSubmit={handleSubmit} noValidate>
        <label className="field">
          <span>Student name</span>
          <input ref={nameRef} className="text-input" name="name" placeholder="Full name" />
        </label>
        <label className="field">
          <span>Roll number</span>
          <input ref={rollNumberRef} className="text-input" name="rollNumber" placeholder="e.g. WTN-1801" />
        </label>
        <label className="field field-wide">
          <span>Email</span>
          <input ref={emailRef} className="text-input" name="email" type="email" placeholder="student@example.com" />
        </label>
        {error && <p className="form-error field-wide" role="alert">{error}</p>}
        <button className="button button-primary field-wide" type="submit">Read form values</button>
      </form>
      {submittedStudent && (
        <div className="submitted-box" role="status">
          <strong>{submittedStudent.name}</strong>
          <span>{submittedStudent.rollNumber} · {submittedStudent.email}</span>
        </div>
      )}
    </section>
  )
}

export default UncontrolledStudentForm
