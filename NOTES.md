# Lab-06 notes

Fill this file in while you work. The grader reads it.

## Bugs found in `src/main` (Tasks 1 to 5)

Do not fix them yet: write down the class, what you expected and what happened. The challenge is where you fix bugs.

-

## Task 3: the strict-stubs failure

Paste the `UnnecessaryStubbingException` message here, then say how you fixed the test.

```text

```

## Task 4: how long do the tests take?

| Test class | Kind | Time |
|------------|------|------|
| MoneyTest | unit | |
| ProductControllerTest | web slice | |
| ProductRepositoryTest | JPA slice | |
| JwtFilterTest | web slice with security | |

## Task 5: coverage

Line coverage of the whole project: 87.8 % (237 of 270 lines, `ShopApplication` and `dto/*` excluded).
The JaCoCo gate (BUNDLE, LINE, COVEREDRATIO ≥ 0.80) passes without extra exclusions.

The three classes with the lowest coverage:

1. `web.ProductPageController`: 33.3 % (4/12 lines). No test calls the HTML page `/products/{sku}` yet;
   that is the end-to-end test of the challenge.
2. `service.ProductService`: 68.2 % (15/22 lines). `restock` (and its `InsufficientStockException` path)
   and `search` with a blank query are not covered.
3. `web.ApiExceptionHandler`: 75.0 % (9/12 lines). The 409 (insufficient stock, duplicate SKU) and the 503
   (price unavailable) handlers are never reached.

Integration tests (Failsafe, `*IT`):

- `web.ProductApiIT`: full stack on a random port with `TestRestTemplate`, H2 (profile `test`),
  `@MockitoBean PriceClient` returning 49.90. POST → 201 + `Location`, GET location → 200; GET 999 → 404 problem detail.
- `repository.ProductRepositoryPostgresIT`: `@DataJpaTest` on PostgreSQL 17 (Testcontainers + `@ServiceConnection`,
  no datasource properties). Without Docker the class is skipped, not failed.
- `service.PriceClientTest` (Surefire): `@RestClientTest` + `MockRestServiceServer`. Requesting the wrong path
  (expecting `/price/KB-01`) failed with
  `AssertionError: Request URI expected:</price/KB-01> but was:</prices/KB-01>`; the experiment was then removed.

## Other observations

-
