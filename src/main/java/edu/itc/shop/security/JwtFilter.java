package edu.itc.shop.security;

import java.io.IOException;
import java.util.List;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.filter.OncePerRequestFilter;

import tools.jackson.databind.json.JsonMapper;

/**
 * Reads the header {@code Authorization: Bearer <token>} of every request.
 *
 * <ul>
 *   <li>No such header: the filter does nothing and does not call {@link JwtService}.
 *       The request continues without a user; if the URL needs one, the security chain answers 401.</li>
 *   <li>A valid token: the user name and the roles of the token become the authenticated user
 *       of this request.</li>
 *   <li>A token that {@link JwtService#parse(String)} rejects with a {@link JwtException}: the filter itself
 *       answers 401 with a {@link ProblemDetail} whose {@code detail} is the exception message.
 *       The request does not continue.</li>
 * </ul>
 *
 * <p>This class has no {@code @Component} annotation on purpose: {@link SecurityConfig} imports it and puts it
 * into the security chain. In a test, import both: {@code @Import({SecurityConfig.class, JwtFilter.class})}.
 */
public class JwtFilter extends OncePerRequestFilter {

    private static final String PREFIX = "Bearer ";

    private final JwtService jwt;
    private final JsonMapper json;
    private final SecurityContextRepository contexts = new RequestAttributeSecurityContextRepository();

    public JwtFilter(JwtService jwt, JsonMapper json) {
        this.jwt = jwt;
        this.json = json;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(PREFIX)) {
            chain.doFilter(request, response);
            return;
        }
        JwtClaims claims;
        try {
            claims = jwt.parse(header.substring(PREFIX.length()));
        } catch (JwtException ex) {
            reject(response, HttpStatus.UNAUTHORIZED, ex.getMessage());
            return;
        }
        List<SimpleGrantedAuthority> authorities = claims.roles().stream().map(SimpleGrantedAuthority::new).toList();
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(claims.username(), null, authorities));
        SecurityContextHolder.setContext(context);
        contexts.saveContext(context, request, response);
        chain.doFilter(request, response);
    }

    /**
     * Answers 401 or 403 with a problem detail and ends the request.
     * {@link SecurityConfig} uses it too: 401 when there is no token at all, 403 when the role is missing.
     */
    void reject(HttpServletResponse response, HttpStatus status, String detail) throws IOException {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        response.setStatus(status.value());
        if (status == HttpStatus.UNAUTHORIZED) {
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        json.writeValue(response.getOutputStream(), problem);
    }
}
