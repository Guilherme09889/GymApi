# GymApi

Subir o banco de dados com o comando:

```bash
docker-compose up -d
```

Acessando o banco de dados:

```bash
docker exec -it academia_postgres psql -U user -d academia
```


Como rodar teste unitário:

```bash
./mvnw test -Dtest=NomeDaClasseDeTeste
```

## Listagem paginada de funcionários

`GET /funcionarios` retorna os funcionários em páginas, usando os parâmetros de query do Spring Data:

| Parâmetro | Descrição | Padrão | Exemplo |
|---|---|---|---|
| `page` | número da página (começa em 0) | `0` | `page=1` |
| `size` | quantidade de itens por página (máximo 100) | `10` | `size=20` |
| `sort` | campo e direção de ordenação | `nome,asc` | `sort=cargo,desc` |

Campos aceitos em `sort`: `id`, `nome`, `cargo`, `cpf`, `ativo`, `data_Nascimento`, `data_Cadastro`, `data_Atualizacao`. Qualquer outro campo retorna `400 Bad Request`.

Exemplos:

```bash
# primeira página, valores padrão (10 itens, ordenado por nome)
curl http://localhost:8080/funcionarios

# página 2, 5 itens por página
curl "http://localhost:8080/funcionarios?page=1&size=5"

# ordenado por cargo, decrescente
curl "http://localhost:8080/funcionarios?sort=cargo,desc"

# combinando todos os parâmetros
curl "http://localhost:8080/funcionarios?page=0&size=20&sort=data_Cadastro,desc"
```

Resposta (`200 OK`):

```json
{
  "conteudo": [
    {
      "id": 1,
      "cpf": "12345678900",
      "nome": "Maria Silva",
      "ativo": true,
      "data_Nascimento": "1990-05-10",
      "telefone": "11999998888",
      "email": "maria@exemplo.com",
      "endereco": {
        "cep": "01310-100",
        "logradouro": "Av. Paulista",
        "numero": "1000",
        "complemento": null,
        "bairro": "Bela Vista",
        "cidade": "São Paulo",
        "estado": "SP"
      },
      "cargo": "Instrutora",
      "data_Cadastro": "2026-01-10T09:00:00",
      "data_Atualizacao": null
    }
  ],
  "paginaAtual": 0,
  "tamanhoPagina": 10,
  "totalElementos": 1,
  "totalPaginas": 1
}
```

## Criar funcionário (`POST`)

`POST /funcionarios` cria um novo funcionário. Corpo básico (campos de `CriarFuncionario`):

```json
{
  "cpf": "12345678900",
  "nome": "Maria Silva",
  "ativo": true,
  "data_Nascimento": "1990-05-10",
  "telefone": "11999998888",
  "email": "maria@exemplo.com",
  "endereco": {
    "cep": "01310100",
    "logradouro": "Av. Paulista",
    "numero": "1000",
    "complemento": "",
    "bairro": "Bela Vista",
    "cidade": "São Paulo",
    "estado": "SP"
  },
  "senha": "senha123",
  "cargo": "Instrutora"
}
```

```bash
curl -X POST http://localhost:8080/funcionarios \
  -H "Content-Type: application/json" \
  -d '{
    "cpf": "12345678900",
    "nome": "Maria Silva",
    "ativo": true,
    "data_Nascimento": "1990-05-10",
    "telefone": "11999998888",
    "email": "maria@exemplo.com",
    "endereco": {
      "cep": "01310100",
      "logradouro": "Av. Paulista",
      "numero": "1000",
      "complemento": "",
      "bairro": "Bela Vista",
      "cidade": "São Paulo",
      "estado": "SP"
    },
    "senha": "senha123",
    "cargo": "Instrutora"
  }'
```

`senha` é obrigatória e precisa ter no mínimo 6 caracteres. O `role` não é informado no corpo — todo funcionário criado por esse endpoint recebe `Role.ADMIN` automaticamente, fixado no `FuncionarioService`.

Resposta esperada: `201 Created`. CPF, telefone ou email já cadastrados, ou senha inválida (menos de 6 caracteres), retornam `409 Conflict` (o controller trata qualquer `IllegalArgumentException` de validação como conflito, não como `400`).

> Sujeito a rate limiting: no máximo 5 requisições por minuto por IP (veja seção abaixo).

## Atualizar funcionário (`PATCH`)

`PATCH /funcionarios/{id}` atualiza parcialmente um funcionário existente — envie apenas os campos que deseja alterar (campos de `PatchFuncionarios`, todos opcionais):

```json
{
  "nome": "Maria Silva Atualizada",
  "cargo": "Instrutora Sênior"
}
```

```bash
curl -X PATCH http://localhost:8080/funcionarios/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Maria Silva Atualizada",
    "cargo": "Instrutora Sênior"
  }'
```

Resposta esperada: `200 OK` com os dados atualizados. Corpo vazio (`{}`) ou `id` inexistente retornam `400 Bad Request`.

> Sujeito a rate limiting: no máximo 5 requisições por minuto por IP.

## Excluir funcionário (`DELETE`)

`DELETE /funcionarios/{id}` remove um funcionário pelo `id`:

```bash
curl -X DELETE http://localhost:8080/funcionarios/1
```

Não precisa de corpo. Resposta esperada: `200 OK`. `id` inexistente retorna `400 Bad Request`.

> Sujeito a rate limiting: no máximo 5 requisições por minuto por IP.

## Variáveis de ambiente

O segredo usado para assinar o token JWT (`api.security.token.secret` no `application.yaml`) é lido da variável de ambiente `JWT_SECRET`. Se ela não existir, a aplicação não sobe (erro de placeholder não resolvido) — não há valor padrão.

Para definir no terminal Linux apenas para a sessão atual (vale enquanto esse terminal estiver aberto):

```bash
export JWT_SECRET="sua-chave-secreta-aqui"
```

Para tornar permanente (disponível em novos terminais), adicione a linha ao arquivo de configuração do seu shell e recarregue:

```bash
echo 'export JWT_SECRET="sua-chave-secreta-aqui"' >> ~/.bashrc
source ~/.bashrc
```

> Se você usa `zsh` em vez de `bash`, troque `~/.bashrc` por `~/.zshrc`.

Para conferir se a variável foi definida corretamente:

```bash
echo $JWT_SECRET
```

## Rate limiting

As rotas de `/funcionarios/**` são protegidas por um interceptor (`RateLimitingInterceptor`) baseado em [Bucket4j](https://github.com/bucket4j/bucket4j), com um balde (bucket) por combinação de IP + método HTTP:

| Método | Limite |
|---|---|
| `GET` | 30 requisições/minuto |
| `POST` | 5 requisições/minuto |
| `PATCH` | 5 requisições/minuto |
| `DELETE` | 5 requisições/minuto |

Ao estourar o limite, a resposta é `429 Too Many Requests` com o corpo `Muitas requisições. Tente novamente em alguns instantes.`