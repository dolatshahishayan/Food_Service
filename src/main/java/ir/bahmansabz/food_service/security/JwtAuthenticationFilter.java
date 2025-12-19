package ir.bahmansabz.food_service.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import ir.bahmansabz.food_service.dto.LoginDTO;
import ir.bahmansabz.food_service.model.UserDetailsImpl;
import ir.bahmansabz.food_service.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.stereotype.Component;

import java.io.IOException;
@Component
public class JwtAuthenticationFilter extends AbstractAuthenticationProcessingFilter {
    public static final PathPatternRequestMatcher loginPath = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/api/login");
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JwtUtil jwtUtil;

    protected JwtAuthenticationFilter(JwtUtil jwtUtil, AuthenticationManager authenticationManager) {
        super(loginPath, authenticationManager);
        this.jwtUtil = jwtUtil;
    }

    public Authentication authenticationMapper(HttpServletRequest httpServletRequest) throws IOException {
        LoginDTO loginDTO = objectMapper.readValue(httpServletRequest.getInputStream(), LoginDTO.class);
        return new UsernamePasswordAuthenticationToken(loginDTO.getEmail(), loginDTO.getPassword());
    }

    @Override
    public Authentication attemptAuthentication(@NonNull HttpServletRequest request,@NonNull HttpServletResponse response) throws AuthenticationException,IOException {
        Authentication authentication = authenticationMapper(request);
        if (authentication == null) {
            return null;
        }
        return getAuthenticationManager().authenticate(authentication);
    }

    @Override
    public void successfulAuthentication(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain chain, Authentication authResult) throws IOException {
        Object principalObj = authResult.getPrincipal();
        if (!(principalObj instanceof UserDetailsImpl principal)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid authentication principal");
            return;
        }
        String token = jwtUtil.generateToken(principal);
        response.setHeader("Authorization", "Bearer " + token);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"token\": \"" + token + "\"}");
    }


    @Override
    public void unsuccessfulAuthentication(@NonNull HttpServletRequest request, HttpServletResponse response,@NonNull AuthenticationException failed) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\": \"Invalid username or password\"}");
    }
}