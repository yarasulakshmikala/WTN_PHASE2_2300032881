function StudentDetails({ student }) {
  return (
    <dl className="student-detail-list">
      <div><dt>Student ID</dt><dd>{student.id}</dd></div>
      <div><dt>Name</dt><dd>{student.name}</dd></div>
      <div><dt>Email</dt><dd>{student.email}</dd></div>
      <div><dt>Department</dt><dd>{student.department}</dd></div>
      <div><dt>Phone</dt><dd>{student.phone || 'Not provided'}</dd></div>
      <div><dt>Date of birth</dt><dd>{student.dateOfBirth || 'Not provided'}</dd></div>
    </dl>
  )
}

export default StudentDetails
