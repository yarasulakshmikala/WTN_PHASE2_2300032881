function ErrorMessage({ message, onRetry }) {
  return (
    <div className="error-state" role="alert">
      <div>
        <strong>We could not load student data.</strong>
        <p>{message}</p>
      </div>
      {onRetry && (
        <button className="button button-outline" type="button" onClick={onRetry}>
          Try again
        </button>
      )}
    </div>
  )
}

export default ErrorMessage
