export const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'

const SEM_TIPO = { id: 0, name: 'Typeless' }

function prepararPokemon(pokemon) {
  return pokemon.types && pokemon.types.length > 0 ? pokemon : { ...pokemon, types: [SEM_TIPO] }
}

function mensagemDeErro(status) {
  if (status === 400) return 'Dados inválidos. Confira os campos e tente de novo.'
  if (status === 404) return 'Pokémon não encontrado.'
  return `A API respondeu com erro ${status}.`
}

async function requisicao(caminho, opcoes = {}) {
  const cabecalhos = opcoes.body ? { 'Content-Type': 'application/json' } : {}
  let resposta

  try {
    resposta = await fetch(`${API_URL}${caminho}`, { ...opcoes, headers: cabecalhos })
  } catch {
    throw new Error('Não foi possível conectar à API.')
  }

  if (!resposta.ok) {
    throw new Error(mensagemDeErro(resposta.status))
  }

  return resposta.status === 204 ? null : resposta.json()
}

export async function listarPokemons() {
  const lista = await requisicao('/pokemons')
  return lista.map(prepararPokemon)
}

export function listarTreinadores() {
  return requisicao('/trainers')
}

export function listarTipos() {
  return requisicao('/types')
}

export async function criarPokemon(pokemon) {
  const salvo = await requisicao('/pokemons', { method: 'POST', body: JSON.stringify(pokemon) })
  return prepararPokemon(salvo)
}

export async function atualizarPokemon(id, pokemon) {
  const salvo = await requisicao(`/pokemons/${id}`, { method: 'PUT', body: JSON.stringify(pokemon) })
  return prepararPokemon(salvo)
}

export function excluirPokemon(id) {
  return requisicao(`/pokemons/${id}`, { method: 'DELETE' })
}
