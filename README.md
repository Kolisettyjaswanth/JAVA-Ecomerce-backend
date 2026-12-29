# Java E-commerce Product API

Spring Boot, Spring Data JPA, Jakarta Validation and file-backed H2. The first launch imports 20 products from the bundled [Fake Store API](https://fakestoreapi.com/products) snapshot in `src/main/resources/products.json`. Changes stay in your local database. The app never writes to Fake Store.

## Run

Use a JDK 17 or newer and run these PowerShell commands from this directory. The Maven wrapper downloads Maven and dependencies on the first build.

```powershell
.\mvnw.cmd clean package
java -jar target/store-0.0.1-SNAPSHOT.jar
```

On Linux or macOS use `./mvnw clean package` for the first command. Stop the server with Ctrl+C.

Open [all products](http://127.0.0.1:8081/products) or [product 1](http://127.0.0.1:8081/products/1). No database installation or credentials are required. Optional environment variables are `PORT` (default 8081) and `STORE_PATH` (default `./data/store`, without the database extension). Use the same working directory on each run. To try a fresh catalog without deleting anything, set `$env:STORE_PATH='./data/demo'` before launching.

## API

| Method | Path | Success |
| --- | --- | --- |
| GET | /products | 200, list ordered by ID |
| GET | /products/{id} | 200, one product |
| POST | /products | 201, created product with generated ID |
| PUT | /products/{id} | 200, full replacement with the same ID |
| DELETE | /products/{id} | 204, empty body |

For POST and PUT, choose raw JSON in Postman and send all fields below. Use the returned ID for later requests. The server ignores IDs in the body.

```json
{
  "title": "Canvas backpack",
  "price": 35.50,
  "description": "A lightweight everyday backpack",
  "category": "bags",
  "image": "https://example.com/backpack.png",
  "rating": { "rate": 4.5, "count": 12 }
}
```

Invalid payloads return 400. Missing products return 404. Price and rating count must be nonnegative. Rating must be between 0 and 5.

## Storage and tests

The products table stores the original IDs 1–20, title, decimal price, description, category, image URL, rating_rate and rating_count. New IDs start at 21. A separate catalog_import row records the completed import so even deleting all products persists across launches.

Run `./mvnw test` (Windows `.\mvnw.cmd test`) to exercise HTTP CRUD, validation, missing records and repeat imports in an isolated in-memory database. Local data, logs and build output are excluded from Git.
