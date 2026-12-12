@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock ProductRepository repo;
    @Mock PriceClient prices;
    @Captor ArgumentCaptor<Product> savedProduct;
    final Clock clock = Clock.fixed(Instant.parse("2026-09-25T10:00:00Z"), ZoneOffset.UTC);
    ProductService service;

    @BeforeEach
    void setUp() { service = new ProductService(repo, prices, clock); }

    @Test
    void createFetchesThePriceThenSavesTheProduct() {
        when(prices.currentPrice("KB-01")).thenReturn(Money.of("49.90"));
        when(repo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductDto dto = service.create(new CreateProduct("KB-01", "Mechanical Keyboard"));

        verify(repo).save(savedProduct.capture());
        Product saved = savedProduct.getValue();
        assertThat(saved.getSku()).isEqualTo("KB-01");
        assertThat(saved.getPriceCents()).isEqualTo(4990);
        assertThat(saved.getCreatedAt()).isEqualTo(clock.instant());

        InOrder inOrder = inOrder(prices, repo);
        inOrder.verify(prices).currentPrice("KB-01");
        inOrder.verify(repo).save(any(Product.class));

        assertThat(dto.priceCents()).isEqualTo(4990);
    }

    @Test
    void createDoesNotSaveWhenThePriceApiIsDown() {
        when(prices.currentPrice("KB-01")).thenThrow(new PriceUnavailableException("503"));

        assertThatThrownBy(() -> service.create(new CreateProduct("KB-01", "Mechanical Keyboard")))
                .isInstanceOf(PriceUnavailableException.class)
                .hasMessageContaining("503");

        verify(repo, never()).save(any());
    }

    @Test
    void getThrowsWhenProductIsMissing() {
        when(repo.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(42L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product 42 not found");
    }

    @Test
    void getReturnsExistingProduct() {
        Product kb = Products.keyboard();
        when(repo.findById(1L)).thenReturn(Optional.of(kb));

        assertThat(service.get(1L).priceCents()).isEqualTo(4990);
    }

    @Test
    void restockRejectsNegativeAmountBeyondStock() {
        when(repo.findById(7L)).thenReturn(Optional.of(Products.keyboard())); // stock 5

        assertThatThrownBy(() -> service.restock(7L, -10))
                .isInstanceOf(InsufficientStockException.class);

        verifyNoInteractions(prices);
    }
}