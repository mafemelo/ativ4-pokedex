import '../css/EmptyState.css'

function EmptyState({ titulo, mensagem, textoBotao, onAction }) {
  return (
    <div className="empty-state">
      <h2>{titulo}</h2>
      <p>{mensagem}</p>
      <button className="btn btn-primary" onClick={onAction}>
        {textoBotao}
      </button>
    </div>
  )
}

export default EmptyState
