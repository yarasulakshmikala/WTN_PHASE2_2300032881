import { useRef } from 'react'

function InputFocusDemo() {
  const inputRef = useRef(null)

  return (
    <section className="demo-card" aria-labelledby="input-focus-heading">
      <div className="card-title-row">
        <span className="step-badge">01</span>
        <div>
          <p className="eyebrow">useRef · FOCUS</p>
          <h2 id="input-focus-heading">Focus an input</h2>
        </div>
      </div>
      <p className="card-copy">
        A ref gives this component access to the input DOM element.
      </p>
      <div className="inline-control">
        <input ref={inputRef} className="text-input" type="text" placeholder="Click the button to focus me" />
        <button className="button button-primary" type="button" onClick={() => inputRef.current?.focus()}>
          Focus Input
        </button>
      </div>
    </section>
  )
}

export default InputFocusDemo
