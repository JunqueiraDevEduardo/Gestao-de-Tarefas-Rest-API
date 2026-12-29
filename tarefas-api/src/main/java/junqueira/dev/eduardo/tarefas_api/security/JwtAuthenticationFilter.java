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
        String authorization = request.getHeader("Authorization");
        System.out.println("[JWT DEBUG] uri=" + request.getRequestURI()
                + " hasAuth=" + (authorization != null)
                + " startsBearer=" + (authorization != null && authorization.startsWith("Bearer ")));

        if (authorization == null || !authorization.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7).trim();
        boolean valid = jwtService.isTokenValid(token);
        TokenAutenticacao storedToken = tokenRepository.findByToken(token).orElse(null);
        System.out.println("[JWT DEBUG] valid=" + valid
                + " authNull=" + (SecurityContextHolder.getContext().getAuthentication() == null)
                + " stored=" + (storedToken != null)
                + " usado=" + (storedToken != null ? storedToken.getUsado() : "null")
                + " expiraEm=" + (storedToken != null ? storedToken.getExpiraEm() : "null")
                + " nowUtc=" + LocalDateTime.now(ZoneOffset.UTC));

        if (valid && SecurityContextHolder.getContext().getAuthentication() == null) {
            if (storedToken != null
                    && !Boolean.TRUE.equals(storedToken.getUsado())
                    && storedToken.getExpiraEm().isAfter(LocalDateTime.now(ZoneOffset.UTC))) {
                String username = jwtService.extractUsername(token);
                String role = jwtService.extractRole(token);
                List<SimpleGrantedAuthority> authorities =
                        List.of(new SimpleGrantedAuthority("ROLE_" + role));

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(username, null, authorities);
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }
}