import { useEffect } from 'react'

function StudentLifecycleHooks({ student }) {
  useEffect(() => {
    console.info('StudentLifecycleHooks: mounted')

    return () => {
      console.info('StudentLifecycleHooks: cleanup (unmounted)')
    }
  }, [])

  useEffect(() => {
    console.info(`StudentLifecycleHooks: student updated (${student.name})`)
  }, [student])

  return (
    <article className="lifecycle-profile hook-profile">
      <span className="profile-initials" aria-hidden="true">
        {student.name.split(' ').map((part) => part[0]).join('')}
      </span>
      <div>
        <strong>{student.name}</strong>
        <span>{student.department}</span>
      </div>
    </article>
  )
}

export default StudentLifecycleHooks
