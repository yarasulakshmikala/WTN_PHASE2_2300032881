function RenderPropsExample({ student, render }) {
  return (
    <section className="panel render-props-panel" aria-labelledby="render-props-heading">
      <div className="panel-heading">
        <div>
          <p className="eyebrow">RENDER PROPS</p>
          <h2 id="render-props-heading">Custom student view</h2>
        </div>
      </div>
      {render(student)}
    </section>
  )
}

export default RenderPropsExample
