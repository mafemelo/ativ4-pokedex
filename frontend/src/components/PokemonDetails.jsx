import { useState } from 'react'
import Modal from './Modal'
import TypeBadge from './TypeBadge'
import StatBar from './StatBar'
import PokemonImage from './PokemonImage'
import { typeColors, statLabels, formatId } from '../data/typeColors'
import '../css/PokemonDetails.css'

function PokemonDetails({ pokemon, favorito, onToggleFavorito, onEdit, onDelete, onClose, treinadores }) {
  const [confirmando, setConfirmando] = useState(false)
  const { id, name, types, stats } = pokemon
  const cor = typeColors[types[0].name]
  const total = Object.values(stats).reduce((soma, v) => soma + v, 0)

  return (
    <Modal onClose={onClose} label={`Detalhes de ${name}`}>
      <div className="details" style={{ '--tc': cor }}>
        <div className="details-hero">
          <span className="details-id">{formatId(id)}</span>
          <PokemonImage id={id} name={name} className="details-img" />
        </div>

        <div className="details-body">
          <h2 className="details-name">{name}</h2>
          <div className="details-types">
            {types.map((t) => (
              <TypeBadge key={t.id} name={t.name} />
            ))}
          </div>

          <div className="details-stats">
            {Object.entries(stats).map(([chave, valor]) => (
              <StatBar key={chave} label={statLabels[chave]} value={valor} />
            ))}
          </div>

          <p className="details-total">
            Total dos atributos: <strong>{total}</strong>
          </p>

          {treinadores.length > 0 && (
            <p className="details-trainers">
              Treinadores com este Pokémon: <strong>{treinadores.join(', ')}</strong>
            </p>
          )}

          <div className="details-actions">
            <button
              className={`btn ${favorito ? 'btn-primary' : 'btn-ghost'}`}
              onClick={() => onToggleFavorito(id)}
            >
              {favorito ? '★ Nos favoritos' : '☆ Favoritar'}
            </button>
            <button className="btn btn-ghost" onClick={onEdit}>
              Editar
            </button>
            {confirmando ? (
              <>
                <button className="btn btn-danger" onClick={onDelete}>
                  Confirmar exclusão
                </button>
                <button className="btn btn-ghost" onClick={() => setConfirmando(false)}>
                  Cancelar
                </button>
              </>
            ) : (
              <button className="btn btn-ghost btn-danger-text" onClick={() => setConfirmando(true)}>
                Excluir
              </button>
            )}
          </div>
        </div>
      </div>
    </Modal>
  )
}

export default PokemonDetails
