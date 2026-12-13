@ExtendWith(MockitoExtension.class)
class MoneyFormatterSpyTest {
    @Spy MoneyFormatter formatter = new MoneyFormatter(Locale.GERMANY);

    @Test
    void realCallThenOverriddenCall() {
        assertThat(formatter.format(Money.of("49.90"))).isEqualTo("49,90 €");

        doReturn("n/a").when(formatter).format(Money.ZERO);
        assertThat(formatter.format(Money.ZERO)).isEqualTo("n/a");

        verify(formatter, times(2)).format(any(Money.class));
    }
}