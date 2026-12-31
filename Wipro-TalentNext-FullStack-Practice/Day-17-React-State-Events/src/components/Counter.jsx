import { useState } from 'react'

function Counter() {
  const [count, setCount] = useState(0)

  return (
    <section className="exercise-card counter-card" aria-labelledby="counter-heading">
      <div className="section-heading">
        <span className="exercise-number">01</span>
        <div>
          <p className="eyebrow">USESTATE</p>
          <h2 id="counter-heading">Counter</h2>
        </div>
      </div>
      <p className="section-description">
        Change the state and watch React update the displayed value.
      </p>
      <div className="counter-display" aria-live="polite">
        <span>Current count</span>
        <strong>{count}</strong>
      </div>
      <div className="button-row">
        <button
          className="button button-primary"
          type="button"
          onClick={() => setCount((currentCount) => currentCount + 1)}
        >
          Increment
        </button>
        <button
          className="button button-secondary"
          type="button"
          onClick={() => setCount((currentCount) => Math.max(0, currentCount - 1))}
        >
          Decrement
        </button>
        <button
          className="button button-quiet"
          type="button"
          onClick={() => setCount(0)}
        >
          Reset
        </button>
      </div>
      <p className="helper-text">The count cannot go below zero.</p>
    </section>
  )
}

export default Counter
