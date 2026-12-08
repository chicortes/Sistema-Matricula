package br.edu.pucminas.matriculas.config;

import br.edu.pucminas.matriculas.model.Secretaria;
import br.edu.pucminas.matriculas.repository.UsuarioRepository;
import br.edu.pucminas.matriculas.service.PoliticaSenha;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Cria a primeira secretaria (login e senha vindos do ambiente) para que alguém consiga cadastrar o restante. */
@Component
public class SeedSecretaria implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedSecretaria.class);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String login;
    private final String senha;

    public SeedSecretaria(UsuarioRepository usuarios, PasswordEncoder encoder,
                          @Value("${app.seed.secretaria-login}") String login,
                          @Value("${app.seed.secretaria-senha}") String senha) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.login = login;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (senha.isBlank()) {
            log.warn("ADMIN_SENHA não definida: nenhuma secretaria inicial foi criada.");
            return;
        }
        if (usuarios.existsByLogin(login)) {
            return;
        }
        PoliticaSenha.validar(senha);
        Secretaria secretaria = new Secretaria();
        secretaria.setNome("Secretaria");
        secretaria.setLogin(login);
        secretaria.setSenhaHash(encoder.encode(senha));
        usuarios.save(secretaria);
        log.info("Secretaria inicial criada com login '{}'.", login);
    }
}
