# Pokédex Fullstack

Atividade 04 – Pokédex com **React + Spring Boot + MongoDB**.

Integrantes: Nome 1 e Nome 2

## Como o projeto está organizado

```
backend/            API em Spring Boot (Controller, Service, Repository, Model)
frontend/           Interface em React + Vite
Script_Pokedex.sql  Script original com os dados dos 151 Pokémon
README.md
```

O front-end não usa mais o arquivo JSON da atividade anterior. Tudo vem da API, que guarda os dados no MongoDB.

## O que você precisa ter instalado

- Java 21 ou mais novo (testado com o 25)
- Node.js
- Uma conta no MongoDB Atlas

Não precisa instalar o Maven: o projeto já tem o Maven Wrapper (`mvnw`).

## 1. Configurar o MongoDB Atlas

1. Em https://cloud.mongodb.com crie um cluster gratuito (M0).
2. Em **Database Access**, crie um usuário com senha.
3. Em **Network Access**, libere o seu IP (para a aula pode usar `0.0.0.0/0`).
4. Em **Connect > Drivers**, copie a string de conexão (`mongodb+srv://...`).
5. Entre na pasta `backend`, copie o arquivo `.env.example` para `.env` e preencha:

```
MONGODB_URI=mongodb+srv://USUARIO:SENHA@seu-cluster.mongodb.net/?retryWrites=true&w=majority
MONGODB_DATABASE=pokedex
```

Se a senha tiver caracteres especiais (`@`, `#`, `/`, `:`), troque por código URL (ex.: `@` vira `%40`).

O arquivo `.env` está no `.gitignore`, então a senha **não vai para o GitHub**. Só o `.env.example` (sem senha) é enviado.

## 2. Rodar o backend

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

A API sobe em http://localhost:8080. Na primeira vez, se a coleção `pokemons` estiver vazia, o backend lê o `Script_Pokedex.sql` e importa tudo sozinho (151 Pokémon, 18 tipos e 12 treinadores). Nas próximas vezes ele não importa de novo.

Para rodar os testes: `.\mvnw.cmd test`

## 3. Rodar o frontend

Em outro terminal:

```
cd frontend
npm install
npm run dev
```

Abra http://localhost:5173. Se a API estiver em outro endereço, copie `frontend/.env.example` para `frontend/.env` e mude o `VITE_API_URL`.

## Endpoints

| Método | Rota | O que faz |
|--------|------|-----------|
| GET | /api/pokemons | Lista todos os Pokémon |
| GET | /api/pokemons/{id} | Busca um Pokémon |
| POST | /api/pokemons | Cria um Pokémon (o id é gerado pelo servidor) |
| PUT | /api/pokemons/{id} | Atualiza um Pokémon |
| DELETE | /api/pokemons/{id} | Exclui um Pokémon |
| GET | /api/trainers | Lista os treinadores e seus Pokémon |
| GET | /api/types | Lista os tipos |

Exemplo de corpo do POST:

```json
{
  "name": "Exemplomon",
  "stats": { "hp": 50, "attack": 50, "defense": 50, "specialAttack": 50, "specialDefense": 50, "speed": 50 },
  "types": [{ "id": 2, "name": "Fire" }]
}
```

## Coleções no MongoDB

- `pokemons`: id, nome, atributos e tipos
- `types`: id e nome do tipo
- `trainers`: id, nome, insígnias e lista de ids dos Pokémon (relação treinador–Pokémon)

## Funcionalidades

- Busca por nome ou número, filtro por tipo, ordenação, favoritos e comparação (tudo do projeto anterior)
- Cadastrar, editar e excluir Pokémon pela interface, salvando na API
- Ao excluir um Pokémon, ele também sai da equipe dos treinadores
- Pokémon sem tipo ficam como Typeless

## Problemas comuns

- **A tela mostra "Não foi possível carregar"**: o backend não está rodando ou o CORS não libera a porta do front. Por padrão libera `http://localhost:5173`; para mudar use `CORS_ORIGINS` no `.env`.
- **Erro de autenticação no Mongo**: confira usuário, senha (codificada) e se o IP está liberado no Network Access.
- **`mvnw` não executa no Mac/Linux**: rode `chmod +x mvnw`.
