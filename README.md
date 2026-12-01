# Pokédex - React + Spring Boot + MongoDB

Atividade 04 de Desenvolvimento e Integração de Aplicações Web (PUC Minas). É a continuação da Pokédex da Atividade 03: o arquivo `pokedex-data.json` saiu e agora os dados vêm de uma API REST feita em Spring Boot, salvos no MongoDB.

Gabriel Vinícius Soares Doti

```text
Script_Pokedex.sql -> MongoDB -> Spring Boot (porta 8080) -> React + Vite (porta 5173)
```

## O que precisa ter instalado

- Java 17 ou mais novo
- Maven 3.9 ou mais novo (ou uma IDE com Maven, tipo o IntelliJ)
- Node.js 20.19+ ou 22.12+
- Uma conta no MongoDB Atlas (ou o MongoDB instalado no PC)

## 1. Configurando o MongoDB

### MongoDB Atlas

1. Crie uma conta em <https://www.mongodb.com/atlas> e um cluster gratuito.
2. Em **Database Access**, crie um usuário com senha e permissão de leitura e escrita.
3. Em **Network Access**, libere o seu IP.
4. Em **Connect > Drivers**, copie a string de conexão.
5. Na pasta `backend`, copie o arquivo `.env.example` com o nome `.env` e cole a sua string:

```properties
MONGODB_URI=mongodb+srv://USUARIO:SENHA@SEU-CLUSTER.mongodb.net/?retryWrites=true&w=majority
MONGODB_DATABASE=pokedex
```

Se a senha tiver caracteres especiais (`@`, `#`, `/`...), eles precisam ser codificados na URL (ex.: `@` vira `%40`).

O `.env` está no `.gitignore`, então a senha não vai pro GitHub. Também dá pra definir `MONGODB_URI` como variável de ambiente do sistema.

### MongoDB local

Se o MongoDB estiver rodando no PC em `localhost:27017`, não precisa configurar nada.

### Carga dos dados

Não precisa importar nada na mão. Na primeira vez que o backend roda, ele cria e popula as coleções que estiverem vazias:

| Coleção | Documentos |
| --- | --- |
| `pokemons` | 151 |
| `types` | 18 |
| `trainers` | 12 |

Pra voltar aos dados originais, apague as coleções no Atlas e reinicie o backend.

## 2. Rodando o backend

```bash
cd backend
mvn spring-boot:run
```

A API fica em <http://localhost:8080/api/pokemons>.

## 3. Rodando o frontend

Em outro terminal:

```bash
cd frontend
npm install
npm run dev
```

Abra <http://localhost:5173>. O backend precisa estar rodando.

Se a API estiver em outro endereço, copie `frontend/.env.example` para `frontend/.env` e mude o `VITE_API_URL`.

## Endpoints

| Método | Endpoint | Descrição |
| --- | --- | --- |
| GET | `/api/pokemons` | Lista todos os Pokémon |
| GET | `/api/pokemons?name=char&type=fire` | Filtra por nome e/ou tipo |
| GET | `/api/pokemons/{id}` | Busca um Pokémon pelo ID |
| POST | `/api/pokemons` | Cadastra um Pokémon |
| PUT | `/api/pokemons/{id}` | Atualiza um Pokémon |
| DELETE | `/api/pokemons/{id}` | Remove um Pokémon |
| GET | `/api/types` | Lista os tipos |
| GET | `/api/trainers` | Lista os treinadores e os times |

Exemplo de corpo pro POST e pro PUT (no POST o `id` é opcional):

```json
{
  "id": 152,
  "name": "Chikorita",
  "stats": { "hp": 45, "attack": 49, "defense": 65, "specialAttack": 49, "specialDefense": 65, "speed": 45 },
  "types": [{ "name": "Grass" }]
}
```

Respostas de erro: `400` (dados inválidos), `404` (não encontrado) e `409` (número já cadastrado). O arquivo `backend/requests.http` tem as requisições prontas pra testar.

## Como modelamos o banco

No MySQL eram várias tabelas ligadas por tabelas de relacionamento. No MongoDB ficou assim:

- Os atributos e os tipos ficam **dentro** do documento do Pokémon, porque são sempre lidos juntos.
- O treinador guarda uma lista com os **IDs** dos Pokémon (referência), pra não duplicar os dados.
- Quando um Pokémon é excluído, ele também sai do time dos treinadores.

```json
{
  "_id": 25,
  "name": "Pikachu",
  "stats": { "hp": 35, "attack": 55, "defense": 30, "specialAttack": 50, "specialDefense": 40, "speed": 90 },
  "types": [{ "_id": 5, "name": "Electric" }]
}
```

Os arquivos em `backend/src/main/resources/data/` foram gerados a partir do `Script_Pokedex.sql` com o comando `python scripts/sql_para_json.py`.

## Organização

```text
├── backend/
│   ├── src/main/java/br/pucminas/pokedex/
│   │   ├── config/       # CORS e carga inicial
│   │   ├── controller/   # endpoints
│   │   ├── exception/    # tratamento de erros
│   │   ├── model/        # documentos
│   │   ├── repository/   # acesso ao MongoDB
│   │   └── service/      # regras
│   └── pom.xml
├── frontend/
│   └── src/
│       ├── components/   # telas, ficha e formulário
│       ├── services/     # chamadas à API
│       └── utils/
├── scripts/              # conversão do SQL pra JSON
└── Script_Pokedex.sql
```

## Funcionalidades

- Pesquisa por nome ou número e filtro por tipo
- Ficha com os detalhes e atributos
- Cadastro (botão **+ Novo Pokémon**), edição e exclusão (dentro da ficha)
- Área dos treinadores
- Desafios opcionais: consulta por tipo e por nome na API, treinadores no MongoDB e relação com os Pokémon

## Imagens e modelos 3D

- Sprites: [PokeAPI/sprites](https://github.com/PokeAPI/sprites)
- Modelos 3D: [Pokemon-3D-api](https://github.com/Pokemon-3D-api/assets)
