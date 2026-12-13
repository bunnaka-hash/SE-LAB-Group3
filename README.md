# shop-tests

The starter project of **Lab-06: Testing in Java Web Applications (JUnit, Mockito)**.

It is a small shop application that works, and it has **no tests at all**. Writing them is the lab:
`src/test` is empty on purpose.

> CI status: [![CI](https://github.com/bunnaka-hash/SE-LAB-Group3/actions/workflows/ci.yml/badge.svg?branch=task5)](https://github.com/bunnaka-hash/SE-LAB-Group3/actions/workflows/ci.yml?query=branch%3Atask5)
> Green run: <https://github.com/bunnaka-hash/SE-LAB-Group3/actions/runs/49086466124>

## What you need

| Tool   | Version | Check with |
|--------|---------|------------|
| JDK    | 25      | `java -version` |
| Maven  | 3.9     | not needed, the project brings `./mvnw` |
| Git    | any     | `git --version` |
| Docker | any     | `docker version`, needed for Task 5 only |

## First steps

```bash
unzip shop-tests.zip && cd shop-tests
chmod +x mvnw                    # macOS and Linux only: a zip file loses the "executable" flag
git init && git add . && git commit -m "starter"

./mvnw -q verify                 # BUILD SUCCESS, there are no tests yet
./mvnw spring-boot:run           # the application on http://localhost:8080
```

On Windows type `mvnw` or `.\mvnw` instead of `./mvnw`.

## Try the application

`./mvnw spring-boot:run` starts the **dev** profile. It needs no database and no other server:

- the data is in an in-memory H2 database and is gone when you stop the application;
- three demo products exist: `KB-01`, `MS-01`, `CB-01`;
- the application answers its own price requests (every new product costs 49.90);
- the log shows two demo tokens, one for the user `alice` and one for the administrator `admin`.

Every URL under `/api` needs a token. Copy one from the log:

```text
Demo token, user alice (ROLE_USER):  eyJhbGciOiJIUzI1NiJ9...
Demo token, user admin (ROLE_ADMIN): eyJhbGciOiJIUzI1NiJ9...
```

```bash
TOKEN=eyJhbGciOiJIUzI1NiJ9...        # paste the whole token

curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/products
curl -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/products?q=key"
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/products/1

# these two need the admin token
curl -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
     -d '{"sku":"HS-01","name":"Headset"}' http://localhost:8080/api/products
curl -X PATCH -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/products/1/stock?delta=-2"
```

The product page needs no token: <http://localhost:8080/products/KB-01>

## The REST API

| Request | Who | Answer |
|---------|-----|--------|
| `GET /api/products` | any user | `200`, all products |
| `GET /api/products?q=key` | any user | `200`, products whose name contains `key` |
| `GET /api/products/{id}` | any user | `200`, or `404` |
| `POST /api/products` with `{"sku": "...", "name": "..."}` | ADMIN | `201` and a `Location` header, or `400`, `409` (SKU exists), `503` (no price) |
| `PATCH /api/products/{id}/stock?delta=-2` | ADMIN | `200`, or `404`, `409` (not enough stock) |
| `GET /products/{sku}` | everybody | the HTML product page, or `404` |

A product looks like this:

```json
{"id": 1, "sku": "KB-01", "name": "Mechanical Keyboard", "priceCents": 4990, "stock": 5}
```

Every error is a problem detail (`application/problem+json`):

```json
{"status": 404, "title": "Not Found", "detail": "Product 999 not found", "instance": "/api/products/999"}
```

Without a token the answer is `401`; with a token that lacks the role ADMIN, `POST` and `PATCH` answer `403`.

## The code

Read it before you test it. Every class is small, and its Javadoc states the rules it must follow.

```text
edu.itc.shop
├── ShopApplication            starts the application; the beans Clock, TaxTable, MoneyFormatter; the dev profile
├── domain/      Money, Percent, Product (JPA entity, table "product"), OrderStatus
├── service/     PricingService, TaxTable, PriceLine      VAT and discounts
│                IdGenerator                              order numbers
│                PriceClient                              calls the external price API
│                ProductService                           create, get, search, restock
│                ProductNotFoundException, InsufficientStockException, PriceUnavailableException
├── repository/  ProductRepository                        Spring Data JPA
├── web/         ProductController (/api/products), ApiExceptionHandler, dto/ ProductDto, CreateProduct
│                ProductPageController (/products/{sku})  the HTML page of the challenge's end-to-end test
├── security/    SecurityConfig, JwtFilter, JwtService, JwtClaims
└── util/        MoneyFormatter
```

`JwtException` is the class of the JWT library: `io.jsonwebtoken.JwtException`.

## Settings

| Property | Meaning | Where the value comes from |
|----------|---------|----------------------------|
| `spring.datasource.*` | the database: PostgreSQL in production | environment `SHOP_DB_URL`, `SHOP_DB_USER`, `SHOP_DB_PASSWORD` |
| `shop.jwt.secret` | signs the tokens, at least 32 bytes | environment `SHOP_JWT_SECRET` |
| `shop.jwt.ttl` | how long a token is valid | `1h` |
| `shop.price-api.base-url` | the external price API | environment `SHOP_PRICE_API_URL` |

- `src/main/resources/application.yml` holds the real settings and no secret.
- `src/main/resources/application-dev.yml` is the dev profile of `./mvnw spring-boot:run`.
- `src/test/resources/application-test.yml` is the **test** profile. You create it in the lab's Setup step.

## Notes for the tests (Spring Boot 4)

Spring Boot 4 moved the test support into new packages. These imports are the ones that work here:

| You use | Import |
|---------|--------|
| `@WebMvcTest` | `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` |
| `@DataJpaTest` | `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest` |
| `TestEntityManager` | `org.springframework.boot.jpa.test.autoconfigure.TestEntityManager` |
| `@RestClientTest` | `org.springframework.boot.restclient.test.autoconfigure.RestClientTest` |
| `TestRestTemplate` | `org.springframework.boot.resttestclient.TestRestTemplate` |
| `@AutoConfigureTestRestTemplate` | `org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate` |
| `@MockitoBean` | `org.springframework.test.context.bean.override.mockito.MockitoBean` |
| `@ServiceConnection` | `org.springframework.boot.testcontainers.service.connection.ServiceConnection` |

Three things that are easy to miss:

- A `@SpringBootTest` only has a `TestRestTemplate` bean when the class also carries
  `@AutoConfigureTestRestTemplate`.
- `@WebMvcTest` does not load `SecurityConfig`. When a test needs the real rules (roles, no CSRF), add
  `@Import(SecurityConfig.class)` **and** a `@MockitoBean JwtService`, because the security chain needs one.
- `./mvnw test -Dtest='edu.itc.shop.regression.**'` runs every test of one package (two stars).

## Running the tests

```bash
./mvnw test                      # unit and slice tests (Surefire)
./mvnw verify                    # after Task 5: also the *IT classes (Failsafe) and the coverage gate
./mvnw test -Dtest=MoneyTest     # one class
```

Describe here how to run your end-to-end test when you do the challenge.
