# Laboratorio 3 - ARSW ECI 2026-2

## Autores

- julio cesar mayorquin rodriguez
- juan diego patino munoz

## Base de datos (Docker)

El proyecto necesita un Postgres corriendo en `localhost:5432`. Para levantarlo:

```bash
docker run --name arsw-postgres \
  -e POSTGRES_USER=blueprints \
  -e POSTGRES_PASSWORD=blueprints \
  -e POSTGRES_DB=blueprintsdb \
  -p 5432:5432 \
  -d postgres:latest
```

o si ya se tiene `bash docker start arsw-postgres`

```bash
docker exec -it arsw-postgres psql -U blueprints -d blueprintsdb
```

## Lab

### Familiarización con el código base

* Revisa el paquete `model` con las clases `Blueprint` y `Point`.

La clase `BluePrint` es un registro de un autor, un nombre del
propio blueprint y una lista de puntos la cual no puede ser modificada
a menos que sea mediante el metodo `.addPoint` ya que el getter
`getPoints` devuelve una lista no modificable


Por su lado `Point` es un `record` que define la informacion basica
de un punto 2D

* Entiende la capa `persistence` con `InMemoryBlueprintPersistence`

`BlueprintPersistence` es una interfaz la cual `InMemoryBlueprintPersistence`
implementa, el problema esta en que como su mismo nombre lo dice todo se implementa
en memoria (por eso hay que pasarlo a una db postgres)

* Analiza la capa services (`BlueprintsServices`) y el controlador `BlueprintsAPIController`

_TODO_

### Migración a persistencia en PostgreSQL

descargamos la ultima imagen de postgres desde docker
![docker image](./imgs/00-docker-latest.png)

Agregamos la dependencia al pom
![dependencia](./imgs/01-pom-dep.png)

Ejecutamos el postgres desde docker
`docker run --name arsw-postgres -e POSTGRES_USER=blueprints -e POSTGRES_PASSWORD=blueprints -e POSTGRES_DB=blueprintsdb -p 5432:5432 -d postgres:latest`
![running](/home/exupery/Documents/eci/arsw/L03/given/imgs/02-docker-running.png)

Cambiamos de `application.properties` a `application.yml` ya que es mas facil de ver jaja. Tambien
colocamos unas propiedades como `ddl-auto: update` y `show-sql: true`
![config](./imgs/03-yaml-conf.png)

Revisar el codigo en `main/java/edu/eci/arsw/Blueprints/persistence/postgres/`. **NOTA**: la antigua
implemetacion (inmemory) se deja de lado y ahora solo usamos la version con postgres
![code](./imgs/04-code.png)

Probamos
![running](./imgs/05-running.png)
![curl 01](./imgs/06-testing-00.png)
![curl 02](./imgs/06-testing-01.png)

### Buenas practicas

Cambiamos el path base a `/api/v1/blueprints`, agregamos el record `ApiResponse<T>(code, message, data)`
para envolver todas las respuestas, y ajustamos los codigos HTTP a los que pide el README (200, 201,
202, 400, 404 — el antiguo 403 por blueprint duplicado ahora es 400).

`GET /api/v1/blueprints`: trae todos los blueprints existentes, responde 200 porque es una consulta
exitosa (aunque este vacia).
![curl 02](./imgs/07-api-00.png)

`POST /api/v1/blueprints` con un blueprint nuevo (`jane/garden`): responde 201 porque se creo el
recurso, y `data` trae el blueprint recien guardado.
![curl 02](./imgs/07-api-01.png)

`POST /api/v1/blueprints` repitiendo el mismo `author`+`name` (`jane/garden`): responde 400 porque
`PostgresBlueprintPersistence` detecta que ya existe y lanza `BlueprintPersistenceException`.
![curl 02](./imgs/07-api-02.png)

`POST /api/v1/blueprints` con `author` vacio: responde 400 porque viola `@NotBlank`, capturado por
`GlobalExceptionHandler` con el mensaje generico "Invalid request data".
![curl 02](./imgs/07-api-03.png)

`GET /api/v1/blueprints/jane`: responde 200, trae los blueprints de ese autor.
![curl 02](./imgs/07-api-04.png)

`GET /api/v1/blueprints/nadie`: responde 404 porque no existe ningun blueprint con ese autor.
![curl 02](./imgs/07-api-05.png)

`GET /api/v1/blueprints/jane/garden`: responde 200, trae ese blueprint puntual.
![curl 02](./imgs/07-api-06.png)

`PUT /api/v1/blueprints/jane/garden/points` agregando un punto: responde 202 porque es una
actualizacion aceptada sobre un recurso existente.
![curl 02](./imgs/07-api-07.png)

`PUT /api/v1/blueprints/nadie/nada/points`: responde 404 porque el blueprint destino no existe.
![curl 02](./imgs/07-api-08.png)

`GET /blueprints` (el path viejo, sin `/api/v1`): responde 404 porque ya no existe ese mapping, todo
quedo movido a `/api/v1/blueprints`.
![curl 02](./imgs/07-api-09.png)

### OpenAPI / Swagger

Swagger UI en `/swagger-ui.html` mostrando los 5 endpoints agrupados bajo el tag "Blueprints", cada
uno con su resumen y los schemas generados (Point, ApiResponseVoid, NewBlueprintRequest).
![curl 02](./imgs/08-docs.png)

### Filtros de Blueprints

* Redundacy

Arrancamos la app con el perfil redundancy activo (`-Dspring-boot.run.profiles=redundancy`), sin error
de bean ambiguo gracias al fix de `@Profile` en IdentityFilter.
![curl 02](./imgs/09-red-00.png)

Creamos un blueprint con puntos duplicados consecutivos (POST devuelve los 5 puntos crudos), y al
consultarlo con GET el RedundancyFilter quito los duplicados, quedando solo 3 puntos.
![curl 02](./imgs/09-red-01.png)

* Undersampling

Arrancamos la app con el perfil undersampling activo, tambien sin conflicto de beans.
![curl 02](./imgs/10-und-00.png)

Creamos un blueprint con 6 puntos (POST los devuelve todos), y al consultarlo con GET el
UndersamplingFilter dejo solo los de indice par, quedando 3 puntos.
![curl 02](./imgs/10-und-01.png)

* Base de datos

Consulta directa en psql sobre la tabla points del blueprint con duplicados: siguen las 5 filas
originales sin cambios, prueba de que el filtro se aplica al leer, no al guardar.
![db](./imgs/11-db-unchanged.png)

### Pruebas

![test](./imgs/12-tests.png)

