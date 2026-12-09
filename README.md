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