package br.edu.pucminas.matriculas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

/**
 * Autenticação HTTP Basic (usuário e senha) em todas as rotas /api, com autorização por papel.
 * Sem sessão no servidor: cada requisição envia as credenciais.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 401 sem cabeçalho WWW-Authenticate: evita o popup nativo do navegador no login.
            .httpBasic(b -> b.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/disciplinas/*/alunos").hasAnyRole("PROFESSOR", "SECRETARIA")
                .requestMatchers("/api/secretaria/**").hasRole("SECRETARIA")
                .requestMatchers("/api/matriculas/**").hasRole("ALUNO")
                .anyRequest().authenticated());
        return http.build();
    }
}
