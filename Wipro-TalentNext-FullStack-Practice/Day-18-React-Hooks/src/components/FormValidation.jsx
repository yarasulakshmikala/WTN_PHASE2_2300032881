function FormValidation() {
  return (
    <section className="validation-note" aria-labelledby="validation-heading">
      <h3 id="validation-heading">Validation rules</h3>
      <ul>
        <li>Name, roll number, and email are required.</li>
        <li>Email must use a valid name@domain format.</li>
        <li>Roll number must contain 3-20 letters, numbers, or hyphens.</li>
        <li>Choose a department and a gender option.</li>
      </ul>
    </section>
  )
}

export default FormValidation
