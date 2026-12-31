import { useEffect } from 'react'

function withLogger(WrappedComponent, componentName = WrappedComponent.name) {
  function WithLogger(props) {
    useEffect(() => {
      console.info(`${componentName} rendered`)
    })

    return <WrappedComponent {...props} />
  }

  WithLogger.displayName = `withLogger(${componentName})`

  return WithLogger
}

export default withLogger
