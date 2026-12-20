package br.com.raizesdonordeste.raizesbackend.application.service;

import br.com.raizesdonordeste.raizesbackend.api.dto.LoginRequest;
import br.com.raizesdonordeste.raizesbackend.api.dto.LoginResponse;
import br.com.raizesdonordeste.raizesbackend.domain.model.Usuario;
import br.com.raizesdonordeste.raizesbackend.infrastructure.persistence.UsuarioRepository;
import br.com.raizesdonordeste.raizesbackend.infrastructure.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }
    public LoginResponse autenticar(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));

        if (!Boolean.TRUE.equals(usuario.getAtivo()) || !passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        String token = jwtService.gerarToken(usuario);
        return new LoginResponse(
                token,
                "Bearer",
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil().name()
        );
    }
}
