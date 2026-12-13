
package edu.itc.shop.util;

import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import edu.itc.shop.domain.Money;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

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
