
package edu.itc.shop.security;

import java.util.List;

import edu.itc.shop.service.ProductService;
import edu.itc.shop.web.ProductController;

import io.jsonwebtoken.JwtException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.security.core.context.SecurityContextHolder;


import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.*;

@WebMvcTest(ProductController.class)
@ActiveProfiles("test")
@Import({SecurityConfig.class, JwtFilter.class})
class JwtFilterTest {

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    ProductService service;

    @MockitoBean
    JwtService jwtService;

    @Test
    void requestWithoutTokenReturns401() {
        assertThat(mvc.get().uri("/api/products"))
                .hasStatus(401);

        then(jwtService).shouldHaveNoInteractions();
        then(service).shouldHaveNoInteractions();
    }

    @Test
    void validTokenAuthenticatesUser() {
        given(jwtService.parse("valid-token"))
                .willReturn(new JwtClaims("alice", List.of("ROLE_USER")));

        given(service.search(null)).willAnswer(invocation -> {
            assertThat(SecurityContextHolder.getContext()
                    .getAuthentication().getName())
                    .isEqualTo("alice");
            return List.of();
        });

        assertThat(mvc.get().uri("/api/products")
                .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token"))
                .hasStatusOk();

        then(jwtService).should().parse("valid-token");
        then(service).should().search(null);
    }

    @Test
    void expiredTokenReturns401() {
        given(jwtService.parse("expired-token"))
                .willThrow(new JwtException("expired"));

        assertThat(mvc.get().uri("/api/products")
                .header(HttpHeaders.AUTHORIZATION, "Bearer expired-token"))
                .hasStatus(401)
                .bodyJson()
                .extractingPath("$.detail")
                .isEqualTo("expired");

        then(service).shouldHaveNoInteractions();
    }
}
