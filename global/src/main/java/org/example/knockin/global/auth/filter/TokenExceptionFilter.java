package org.example.knockin.global.auth.filter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.auth.handler.SecurityErrorResponseWriter;
import org.example.knockin.global.exception.AuthErrorCode;
import org.example.knockin.global.exception.AuthException;
import org.springframework.web.filter.OncePerRequestFilter;

@RequiredArgsConstructor
public class TokenExceptionFilter extends OncePerRequestFilter {
    private final SecurityErrorResponseWriter securityErrorResponseWriter;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            filterChain.doFilter(request, response);
        } catch (AuthException e) {
            securityErrorResponseWriter.write(response, e.getErrorCode());
        } catch (JwtException e) {
            securityErrorResponseWriter.write(response, AuthErrorCode.TOKEN_INVALID);
        }
    }
}
