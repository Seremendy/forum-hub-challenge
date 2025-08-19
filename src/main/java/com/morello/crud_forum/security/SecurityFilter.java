package com.morello.crud_forum.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.morello.crud_forum.auth.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;

    public SecurityFilter(TokenService tokenService, UsuarioRepository usuarioRepository) {
        this.tokenService = tokenService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);

            try {
                String login = tokenService.getSubject(token);

                if (login != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    var user = usuarioRepository.findByLogin(login).orElse(null);
                    if (user != null) {
                        var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }

            } catch (JWTVerificationException ex) {
                // Token inválido/expirado: segue sem autenticar.
                // O exceptionHandling() da SecurityConfigurations responderá com 401/403.
                // Se preferir encerrar aqui com 401, descomente as linhas abaixo:
                // response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido ou expirado");
                // return;
            }
        }

        chain.doFilter(request, response);
    }
}
