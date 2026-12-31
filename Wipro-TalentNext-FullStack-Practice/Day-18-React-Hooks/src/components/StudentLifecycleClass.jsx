import { Component } from 'react'

class StudentLifecycleClass extends Component {
  componentDidMount() {
    console.info('StudentLifecycleClass: componentDidMount')
  }

  componentDidUpdate(previousProps) {
    if (previousProps.student.name !== this.props.student.name) {
      console.info('StudentLifecycleClass: componentDidUpdate (student changed)')
    }
  }

  componentWillUnmount() {
    console.info('StudentLifecycleClass: componentWillUnmount')
  }

  render() {
    const { student } = this.props

    return (
      <article className="lifecycle-profile">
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
}

export default StudentLifecycleClass
