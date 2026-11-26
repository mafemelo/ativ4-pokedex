import { useState } from 'react'
import Modal from './Modal'
import { statLabels } from '../data/typeColors'
import '../css/Form.css'

const STATS_INICIAIS = {
  hp: 50,
  attack: 50,
  defense: 50,
  specialAttack: 50,
  specialDefense: 50,
  speed: 50,
}

function PokemonForm({ pokemon, types, onSave, onClose }) {
  const editando = pokemon !== null

  const [nome, setNome] = useState(editando ? pokemon.name : '')
  const [stats, setStats] = useState(editando ? { ...pokemon.stats } : STATS_INICIAIS)
  const [tiposEscolhidos, setTiposEscolhidos] = useState(
    editando ? pokemon.types.filter((t) => t.id !== 0).map((t) => t.id) : [],
  )
  const [erro, setErro] = useState('')
  const [salvando, setSalvando] = useState(false)

  const tiposDisponiveis = types.filter((t) => t.id !== 0)

  const alterarStat = (chave, valor) => setStats({ ...stats, [chave]: valor })

  const alternarTipo = (id) => {
    setTiposEscolhidos((atual) => (atual.includes(id) ? atual.filter((t) => t !== id) : [...atual, id]))
  }

  const enviar = async (evento) => {
    evento.preventDefault()
    setErro('')
    setSalvando(true)

    const dados = {
      name: nome.trim(),
      stats: Object.fromEntries(Object.entries(stats).map(([chave, valor]) => [chave, Number(valor)])),
      types: tiposEscolhidos.map((id) => tiposDisponiveis.find((t) => t.id === id)),
    }
    if (editando) dados.id = pokemon.id

    try {
      await onSave(dados)
    } catch (e) {
      setErro(e.message)
      setSalvando(false)
    }
  }

  return (
    <Modal onClose={onClose} label={editando ? `Editar ${pokemon.name}` : 'Novo Pokémon'}>
      <form className="pokemon-form" onSubmit={enviar}>
        <h2>{editando ? 'Editar Pokémon' : 'Novo Pokémon'}</h2>

        <label className="field">
          <span>Nome</span>
          <input
            type="text"
            value={nome}
            onChange={(e) => setNome(e.target.value)}
            maxLength={30}
            required
          />
        </label>

        <fieldset className="field-group">
          <legend>Atributos (0 a 255)</legend>
          <div className="stats-grid">
            {Object.entries(statLabels).map(([chave, rotulo]) => (
              <label key={chave} className="field">
                <span>{rotulo}</span>
                <input
                  type="number"
                  min="0"
                  max="255"
                  step="1"
                  required
                  value={stats[chave]}
                  onChange={(e) => alterarStat(chave, e.target.value)}
                />
              </label>
            ))}
          </div>
        </fieldset>

        <fieldset className="field-group">
          <legend>Tipos (até 2)</legend>
          <div className="types-grid">
            {tiposDisponiveis.map((tipo) => {
              const marcado = tiposEscolhidos.includes(tipo.id)
              return (
                <label key={tipo.id} className={`type-option ${marcado ? 'checked' : ''}`}>
                  <input
                    type="checkbox"
                    checked={marcado}
                    disabled={!marcado && tiposEscolhidos.length >= 2}
                    onChange={() => alternarTipo(tipo.id)}
                  />
                  {tipo.name}
                </label>
              )
            })}
          </div>
          <p className="field-help">Sem nenhum tipo marcado, o Pokémon fica como Typeless.</p>
        </fieldset>

        {erro && (
          <p className="form-error" role="alert">
            {erro}
          </p>
        )}

        <div className="form-actions">
          <button type="button" className="btn btn-ghost" onClick={onClose}>
            Cancelar
          </button>
          <button type="submit" className="btn btn-primary" disabled={salvando}>
            {salvando ? 'Salvando...' : 'Salvar'}
          </button>
        </div>
      </form>
    </Modal>
  )
}

export default PokemonForm
