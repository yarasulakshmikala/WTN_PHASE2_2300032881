import { useState } from 'react'

const subjects = [
  { key: 'mathematics', label: 'Mathematics' },
  { key: 'science', label: 'Science' },
  { key: 'english', label: 'English' },
  { key: 'computerScience', label: 'Computer Science' },
  { key: 'socialStudies', label: 'Social Studies' },
]

const emptyMarks = Object.fromEntries(subjects.map(({ key }) => [key, '']))

function MarksCalculator() {
  const [marks, setMarks] = useState(emptyMarks)
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')

  function handleChange(event) {
    const { name, value } = event.target
    setMarks((currentMarks) => ({ ...currentMarks, [name]: value }))
    setResult(null)
    setError('')
  }

  function handleSubmit(event) {
    event.preventDefault()

    const missingSubjects = subjects.filter(({ key }) => marks[key].trim() === '')
    if (missingSubjects.length > 0) {
      setError(`Enter marks for: ${missingSubjects.map(({ label }) => label).join(', ')}.`)
      setResult(null)
      return
    }

    const invalidSubjects = subjects.filter(({ key }) => {
      const mark = Number(marks[key])
      return !Number.isFinite(mark) || mark < 0 || mark > 100
    })
    if (invalidSubjects.length > 0) {
      setError(`Marks must be between 0 and 100 for: ${invalidSubjects.map(({ label }) => label).join(', ')}.`)
      setResult(null)
      return
    }

    const numericMarks = subjects.map(({ key }) => Number(marks[key]))
    const total = Number(numericMarks.reduce((sum, mark) => sum + mark, 0).toFixed(2))
    const average = total / subjects.length
    const passed = numericMarks.every((mark) => mark >= 35)

    setError('')
    setResult({ total, average, passed })
  }

  function handleReset() {
    setMarks(emptyMarks)
    setResult(null)
    setError('')
  }

  return (
    <section className="exercise-card" aria-labelledby="marks-heading">
      <div className="section-heading">
        <span className="exercise-number">02</span>
        <div>
          <p className="eyebrow">INPUT + VALIDATION</p>
          <h2 id="marks-heading">Marks calculator</h2>
        </div>
      </div>
      <p className="section-description">
        Enter a mark from 0 to 100 for each subject. Pass requires at least 35 in
        every subject.
      </p>
      <form className="marks-form" onSubmit={handleSubmit} noValidate>
        <div className="marks-grid">
          {subjects.map(({ key, label }) => (
            <label className="field" key={key}>
              <span>{label}</span>
              <input
                type="number"
                name={key}
                min="0"
                max="100"
                step="any"
                value={marks[key]}
                onChange={handleChange}
                placeholder="0-100"
                inputMode="decimal"
                aria-label={`${label} marks`}
              />
            </label>
          ))}
        </div>
        {error && <p className="message message-error" role="alert">{error}</p>}
        <div className="button-row">
          <button className="button button-primary" type="submit">Calculate result</button>
          <button className="button button-quiet" type="button" onClick={handleReset}>Clear marks</button>
        </div>
      </form>
      {result && (
        <div className={`result-panel ${result.passed ? 'result-pass' : 'result-fail'}`} aria-live="polite">
          <div>
            <span>Total</span>
            <strong>{result.total} / 500</strong>
          </div>
          <div>
            <span>Average</span>
            <strong>{result.average.toFixed(2)}%</strong>
          </div>
          <div>
            <span>Outcome</span>
            <strong>{result.passed ? 'Pass' : 'Fail'}</strong>
          </div>
        </div>
      )}
    </section>
  )
}

export default MarksCalculator
