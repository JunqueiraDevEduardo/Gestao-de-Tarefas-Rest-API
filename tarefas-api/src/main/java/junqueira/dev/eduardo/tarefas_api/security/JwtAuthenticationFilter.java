package junqueira.dev.eduardo.tarefas_api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import junqueira.dev.eduardo.tarefas_api.model.TokenAutenticacao;
import junqueira.dev.eduardo.tarefas_api.repository.TokenAutenticacaoRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final TokenAutenticacaoRepository tokenRepository;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   TokenAutenticacaoRepository tokenRepository) {
        // The filter needs JWT parsing and the token-revocation table.
        this.jwtService = jwtService;
        this.tokenRepository = tokenRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // Read the Bearer token only when Authorization has the expected prefix.
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7);
        if (jwtService.isTokenValid(token)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            // The database record must exist and must be neither revoked nor expired.
            TokenAutenticacao storedToken = tokenRepository.findByToken(token).orElse(null);
            if (storedToken != null
                    && !Boolean.TRUE.equals(storedToken.getUsado())
                    && storedToken.getExpiraEm().isAfter(LocalDateTime.now(ZoneOffset.UTC))) {
                String username = jwtService.extractUsername(token);
                String role = jwtService.extractRole(token);
                List<SimpleGrantedAuthority> authorities =
                        List.of(new SimpleGrantedAuthority("ROLE_" + role));

                // Set an authenticated principal for Spring Security method/route authorization.
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                username, null, authorities);
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }
}
