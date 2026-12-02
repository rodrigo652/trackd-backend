# Trackd

O Trackd é um backend para descobrir, avaliar e comentar álbuns — uma experiência de *Letterboxd para música*. Os dados do catálogo e das faixas vêm da API do Spotify; as avaliações da comunidade ficam armazenadas no próprio Trackd.

## Funcionalidades

- Buscar álbuns por nome ou artista.
- Consultar detalhes, faixas, média das notas e avaliações de um álbum.
- Criar conta e entrar com usuário ou e-mail.
- Avaliar cada álbum uma vez por usuário, com nota de 1 a 5 e comentário opcional.
- Proteger operações de escrita usando autenticação JWT.


## Tecnologias

- Java 17
- Spring Boot 4
- Spring Web MVC, Spring Security, Spring Data JPA e Bean Validation
- PostgreSQL
- JWT (JJWT)
- Spotify Web API (Client Credentials)
- Maven Wrapper

## Pré-requisitos

- JDK 17
- PostgreSQL
- Credenciais de aplicação da [Spotify for Developers](https://developer.spotify.com/)

Crie um banco PostgreSQL chamado `trackd` (ou configure outro nome em `DB_URL`). Antes de iniciar a aplicação, configure as variáveis de ambiente:

| Variável | Finalidade | Exemplo local |
| --- | --- | --- |
| `DB_URL` | URL JDBC do PostgreSQL | `jdbc:postgresql://localhost:5432/trackd` |
| `DB_USERNAME` | Usuário do banco | `postgres` |
| `DB_PASSWORD` | Senha do banco | sua senha local |
| `SPOTIFY_CLIENT_ID` | Client ID da aplicação Spotify | valor do seu app |
| `SPOTIFY_CLIENT_SECRET` | Client Secret da aplicação Spotify | valor do seu app |
| `JWT_SECRET` | Chave Base64 usada para assinar tokens | chave secreta própria, com pelo menos 32 bytes |
| `JWT_EXPIRATION_MS` | Validade do JWT em milissegundos | `86400000` (24 horas) |

Não publique credenciais reais. Use valores próprios no ambiente local e configure segredos separados no ambiente de implantação.

### Executar no Windows (PowerShell)

Defina as variáveis na mesma janela do PowerShell em que iniciará a aplicação:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/trackd"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "sua-senha"
$env:SPOTIFY_CLIENT_ID = "seu-client-id"
$env:SPOTIFY_CLIENT_SECRET = "seu-client-secret"
$env:JWT_SECRET = "sua-chave-base64-com-pelo-menos-32-bytes"
$env:JWT_EXPIRATION_MS = "86400000"

.\mvnw.cmd spring-boot:run
```

A API ficará disponível em `http://localhost:8080`.

Para executar os testes:

```powershell
.\mvnw.cmd test
```

O teste de contexto do Spring precisa que a configuração de banco esteja acessível.

## API

As rotas abaixo usam o prefixo `/api`. As operações de busca e consulta são públicas. Para criar uma avaliação, envie o token recebido no cadastro ou login no cabeçalho `Authorization: Bearer <token>`.

| Método | Rota | Acesso | Descrição |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Público | Criar usuário e receber JWT |
| `POST` | `/api/auth/login` | Público | Entrar com usuário ou e-mail e receber JWT |
| `GET` | `/api/albums/search?q={termo}&limit={limite}` | Público | Buscar álbuns no Spotify; o limite padrão é 10 |
| `GET` | `/api/albums/{spotifyAlbumId}` | Público | Consultar detalhes, faixas e avaliações do álbum |
| `GET` | `/api/reviews/albums/{spotifyAlbumId}` | Público | Listar avaliações do álbum |
| `GET` | `/api/reviews/albums/{spotifyAlbumId}/average` | Público | Consultar a média das notas |
| `POST` | `/api/reviews/albums/{spotifyAlbumId}` | JWT | Criar uma avaliação |

### Exemplos

Cadastro:

```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "musicfan",
  "email": "musicfan@example.com",
  "password": "senha-segura"
}
```

Login:

```http
POST /api/auth/login
Content-Type: application/json

{
  "login": "musicfan",
  "password": "senha-segura"
}
```

As respostas de cadastro e login incluem `token`, `type` (`Bearer`), `userId`, `username` e `email`.

Busca de álbuns:

```http
GET /api/albums/search?q=Daft%20Punk&limit=5
```

Criar uma avaliação (substitua `<spotifyAlbumId>` e `<jwt>`):

```http
POST /api/reviews/albums/<spotifyAlbumId>
Authorization: Bearer <jwt>
Content-Type: application/json

{
  "rating": 5,
  "comment": "Um álbum que sempre vale revisitar."
}
```

Cada usuário pode avaliar um álbum uma única vez. A nota precisa estar entre 1 e 5; o comentário é opcional.
