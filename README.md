# GymApi

Subir o banco de dados com o comando:

```bash
docker-compose up -d
```

Acessando o banco de dados:

```bash
docker exec -it gymapi_db_1 psql -U postgres
```


Como rodar teste unitário:

```bash
./mvnw test -Dtest=NomeDaClasseDeTeste
```