# Getting Started

## This is a REST API built on Spring Boot, Maven and Java 17

### Run with MySQL

With Docker running, set the database credentials in your terminal (zsh):

If the local `.env` created during setup is present, load its credentials:

```sh
set -a
source .env
set +a
docker compose up -d
./mvnw spring-boot:run
```

For a fresh clone without `.env`, choose credentials before the first startup:

```sh
export DB_USERNAME=rest_service
read -s 'DB_PASSWORD?Database password: '; echo
export DB_PASSWORD
docker compose up -d
./mvnw spring-boot:run
```

Wait for MySQL to finish initializing before starting the application. Compose
downloads MySQL 8.4, creates the `rest_service` database and a dedicated application
user, and keeps data in a named volume across restarts. The app does not use root.
Credentials are used when the volume is first initialized; changing the environment
later does not change an existing database user's password.

If you already have MySQL, create the database and an application user with access
to it, set `DB_USERNAME` and `DB_PASSWORD`, and skip Docker. Set `DB_URL` if needed;
it defaults to `jdbc:mysql://localhost:3306/rest_service`.

In another terminal:

```sh
curl -X POST http://localhost:8080/post \
  -H 'Content-Type: application/json' \
  -d '{"message":"Hello JPA"}'
curl http://localhost:8080/post
```

POST returns the saved post with a generated `id`. GET returns an array of all
saved posts (or `[]`); it no longer generates a post or uses a `name` parameter.
Restarting the application preserves posts in MySQL. Hibernate creates/updates
the table automatically with `ddl-auto=update` for local development; use schema
migrations for production.

Run `./mvnw test` to verify the HTTP create/read flow with an isolated H2 test
database. Tests do not require MySQL and do not touch your development data.

### Database credentials and Git

`application.properties` is committed, so literal passwords in it would be public
when pushed to a public repository. This project stores only `${DB_USERNAME}` and
`${DB_PASSWORD}` placeholders; Spring resolves the actual values from the runtime
environment. Do not put real passwords in source files or committed IDE settings.
`.env` files are ignored as a precaution; Spring Boot does not automatically load
them. If a password was already committed, rotate it: deleting it or adding a
Git ignore rule does not remove it from Git history.


### Reference Documentation
For further reference, please consider the following sections:

* [Official Apache Maven documentation](https://maven.apache.org/guides/index.html)
* [Spring Boot Maven Plugin Reference Guide](https://docs.spring.io/spring-boot/4.2.0/maven-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/4.2.0/maven-plugin/build-image.html)
* [Spring Web](https://docs.spring.io/spring-boot/4.2.0/reference/web/servlet.html)

### Maven Parent overrides

Due to Maven's design, elements are inherited from the parent POM to the project POM.
While most of the inheritance is fine, it also inherits unwanted elements like `<license>` and `<developers>` from the parent.
To prevent this, the project POM contains empty overrides for these elements.
If you manually switch to a different parent and actually want the inheritance, you need to remove those overrides.

