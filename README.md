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

Campos aceitos em `sort`: `nome`, `cargo`, `cpf`, `ativo`, `data_Nascimento`, `data_Cadastro`, `data_Atualizacao`. Qualquer outro campo retorna `400 Bad Request`.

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