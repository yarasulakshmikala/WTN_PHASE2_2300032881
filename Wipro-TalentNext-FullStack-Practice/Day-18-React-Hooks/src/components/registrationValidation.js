const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const rollNumberPattern = /^[A-Za-z0-9-]{3,20}$/

export function validateRegistration(values) {
  const errors = {}

  if (!values.name.trim()) errors.name = 'Student name is required.'
  if (!values.rollNumber.trim()) {
    errors.rollNumber = 'Roll number is required.'
  } else if (!rollNumberPattern.test(values.rollNumber.trim())) {
    errors.rollNumber = 'Use 3-20 letters, numbers, or hyphens.'
  }
  if (!values.email.trim()) {
    errors.email = 'Email is required.'
  } else if (!emailPattern.test(values.email.trim())) {
    errors.email = 'Enter a valid email address.'
  }
  if (!values.department) errors.department = 'Select a department.'
  if (!values.gender) errors.gender = 'Select a gender option.'

  return errors
}
