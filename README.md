# Blog API - Spring Boot

A simple RESTful Blog API using Java + Spring Boot + MySQL.

## Run

1. Create a MySQL database named `blogdb` and update `src/main/resources/application.properties` with your DB credentials.
2. Build and run:
```
mvn clean package
java -jar target/blog-api-0.0.1-SNAPSHOT.jar
```

## Endpoints

- `POST /auth/register` - register (body: username,password,email)
- `POST /auth/login` - login (body: username,password) -> returns JWT
- `GET /posts` - public
- `GET /posts/{id}` - public
- `POST /posts` - auth required (Authorization: Bearer <token>)
- `PUT /posts/{id}` - auth required (only author)
- `DELETE /posts/{id}` - auth required (only author)

- `GET /comments` - public (optional ?post_id=)
- `POST /comments?postId={id}` - auth required
