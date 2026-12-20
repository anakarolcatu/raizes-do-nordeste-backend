package br.com.raizesdonordeste.raizesbackend.infrastructure.security;

import br.com.raizesdonordeste.raizesbackend.domain.PerfilUsuario;
import br.com.raizesdonordeste.raizesbackend.domain.model.Unidade;
import br.com.raizesdonordeste.raizesbackend.domain.model.Usuario;
import br.com.raizesdonordeste.raizesbackend.infrastructure.persistence.UnidadeRepository;
import br.com.raizesdonordeste.raizesbackend.infrastructure.persistence.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final UnidadeRepository unidadeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           UnidadeRepository unidadeRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.unidadeRepository = unidadeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Unidade unidade1 = unidadeRepository.findById(1L).orElse(null);

        criarSeNaoExistir("Admin Matriz", "admin@raizes.com", "123456", PerfilUsuario.ADMIN, null);
        criarSeNaoExistir("Gerente Unidade 1", "gerente@raizes.com", "123456", PerfilUsuario.GERENTE_UNIDADE, unidade1);
        criarSeNaoExistir("Cliente Teste", "cliente@raizes.com", "123456", PerfilUsuario.CLIENTE, null);
    }

    private void criarSeNaoExistir(String nome, String email, String senhaPura, PerfilUsuario perfil, Unidade unidade) {
        if (usuarioRepository.findByEmail(email).isEmpty()) {
            Usuario usuario = new Usuario();
            usuario.setNome(nome);
            usuario.setEmail(email);
            usuario.setSenhaHash(passwordEncoder.encode(senhaPura));
            usuario.setPerfil(perfil);
            usuario.setUnidade(unidade);
            usuario.setAtivo(true);
            usuarioRepository.save(usuario);
        }
    }
}