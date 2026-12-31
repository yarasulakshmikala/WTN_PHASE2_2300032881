import { useRef, useState } from 'react'

function DOMAccessDemo() {
  const messageRef = useRef(null)
  const [highlighted, setHighlighted] = useState(false)

  function highlightMessage() {
    setHighlighted(true)
    messageRef.current?.focus()
  }

  return (
    <section className="demo-card" aria-labelledby="dom-access-heading">
      <div className="card-title-row">
        <span className="step-badge">03</span>
        <div>
          <p className="eyebrow">useRef · DOM ACCESS</p>
          <h2 id="dom-access-heading">Reference a DOM element</h2>
        </div>
      </div>
      <p className="card-copy">
        The button focuses the message panel and applies a visual highlight using React state.
      </p>
      <div
        ref={messageRef}
        className={`dom-message${highlighted ? ' dom-message-highlight' : ''}`}
        tabIndex="-1"
      >
        This panel is referenced with useRef. The ref focuses it; React state controls its styling.
      </div>
      <button className="button button-secondary" type="button" onClick={highlightMessage}>
        Focus and highlight panel
      </button>
    </section>
  )
}

export default DOMAccessDemo
