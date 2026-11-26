# Pokédex Fullstack

Pokédex com **React + Vite** no front-end, **Spring Boot** no back-end e **MongoDB Atlas** como banco de dados. Projeto da Atividade 04.

**Integrantes:** Maria Fernanda Melo e Reis

## Visão geral

A aplicação mostra os 151 Pokémon de Kanto, com busca, filtro por tipo, ordenação, favoritos, comparação entre dois Pokémon e lista de treinadores. Também é possível cadastrar, editar e excluir Pokémon. Todos os dados vêm de uma API REST que grava no MongoDB.

```
backend/            API em Spring Boot (Controller, Service, Repository, Model)
frontend/           Interface em React + Vite
Script_Pokedex.sql  Script com os dados dos 151 Pokémon
README.md
```

## Pré-requisitos

- Java 21 ou superior (testado com o Java 25)
- Node.js
- Git
- Uma conta no MongoDB Atlas (o plano gratuito é suficiente)

O Maven não precisa ser instalado, porque o projeto já inclui o Maven Wrapper (`mvnw`).

## Como executar

### 1. Baixar o projeto

```
git clone URL_DO_REPOSITORIO
cd NOME_DA_PASTA
```

### 2. Configurar o MongoDB Atlas

1. Acesse https://cloud.mongodb.com e crie um cluster gratuito (M0).
2. Em **Database & Network Access**, na aba **Database Users**, crie um usuário e uma senha. Prefira uma senha só com letras e números.
3. Na aba **Network Access**, libere o seu IP. Para testes, pode usar `0.0.0.0/0` (qualquer IP).
4. Em **Database > Connect > Drivers**, copie a string de conexão (`mongodb+srv://...`).
5. Na pasta `backend`, copie o arquivo `.env.example` para `.env` e preencha com os seus dados:

```
MONGODB_URI=mongodb+srv://USUARIO:SENHA@seu-cluster.mongodb.net/?retryWrites=true&w=majority
MONGODB_DATABASE=pokedex
```

Se a senha tiver caracteres especiais (`@`, `#`, `/`, `:`), troque-os pelo código URL (por exemplo, `@` vira `%40`).

> O arquivo `.env` fica fora do Git (está no `.gitignore`), então a senha não é publicada. Somente o `.env.example`, sem senha, faz parte do repositório.

### 3. Iniciar o backend

Windows (PowerShell):

```
cd backend
.\mvnw.cmd spring-boot:run
```

Mac / Linux:

```
cd backend
chmod +x mvnw
./mvnw spring-boot:run
```

A API fica disponível em http://localhost:8080. Na primeira execução, se a coleção `pokemons` estiver vazia, o backend lê o `Script_Pokedex.sql` e importa os dados automaticamente (151 Pokémon, 18 tipos e 12 treinadores). Nas execuções seguintes nada é importado de novo.

Para executar os testes: `.\mvnw.cmd test` (Windows) ou `./mvnw test` (Mac / Linux).

### 4. Iniciar o frontend

Em outro terminal, com o backend ainda rodando:

```
cd frontend
npm install
npm run dev
```

Abra http://localhost:5173 no navegador.

Se a API estiver em outro endereço, copie `frontend/.env.example` para `frontend/.env` e altere o valor de `VITE_API_URL`.

## API

| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/api/pokemons` | Lista todos os Pokémon |
| GET | `/api/pokemons/{id}` | Busca um Pokémon pelo id |
| POST | `/api/pokemons` | Cadastra um Pokémon (o id é gerado pelo servidor) |
| PUT | `/api/pokemons/{id}` | Atualiza um Pokémon |
| DELETE | `/api/pokemons/{id}` | Exclui um Pokémon |
| GET | `/api/trainers` | Lista os treinadores e seus Pokémon |
| GET | `/api/types` | Lista os tipos |

Exemplo de corpo para o `POST /api/pokemons`:

```json
{
  "name": "Exemplomon",
  "stats": { "hp": 50, "attack": 50, "defense": 50, "specialAttack": 50, "specialDefense": 50, "speed": 50 },
  "types": [{ "id": 2, "name": "Fire" }]
}
```

## Banco de dados

O banco `pokedex` tem três coleções:

- `pokemons`: id, nome, atributos e tipos
- `types`: id e nome do tipo
- `trainers`: id, nome, insígnias e lista de ids dos Pokémon da equipe (relação treinador–Pokémon)

## Funcionalidades

- Busca por nome ou número, filtro por tipo, ordenação, favoritos e comparação
- Cadastro, edição e exclusão de Pokémon pela interface, com os dados gravados no MongoDB
- Ao excluir um Pokémon, ele também é removido da equipe dos treinadores
- Pokémon sem tipo ficam como `Typeless`
- Tema claro e escuro

## Solução de problemas

- **A tela mostra "Não foi possível carregar":** o backend não está em execução ou o CORS não libera a porta do front-end. Por padrão, é liberado `http://localhost:5173`; para mudar, defina `CORS_ORIGINS` no `.env` do backend.
- **Erro de autenticação no MongoDB (`bad auth`):** confira o usuário e a senha no `.env`, lembrando de codificar caracteres especiais.
- **Erro de conexão com o MongoDB:** verifique se o seu IP está liberado em **Network Access** no Atlas.
- **`mvnw` sem permissão no Mac / Linux:** execute `chmod +x mvnw`.