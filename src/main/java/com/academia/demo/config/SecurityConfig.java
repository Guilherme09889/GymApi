package com.academia.demo.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.spec.SecretKeySpec;

// Liga o processamento de @PreAuthorize/@PostAuthorize (e @Secured/@PreFilter/@PostFilter)
// em métodos de qualquer bean do Spring (services, por exemplo). Sem essa anotação,
// o Spring ignora essas anotações silenciosamente - nenhum erro de compilação, só
// não aplica nenhuma verificação.
@EnableMethodSecurity
@Configuration
public class SecurityConfig {

    // Lido da variável de ambiente JWT_SECRET (ver application.yaml). É a mesma
    // chave usada tanto pra assinar (jwtEncoder) quanto pra validar (jwtDecoder)
    // o token, por isso HS256 é simétrico: quem assina e quem confere usam o mesmo segredo.
    @Value("${api.security.token.secret}")
    private String tokenSecret;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        // Ninguém tem token antes de logar, então o login tem que ser público.
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/funcionarios").permitAll()
                        // Essas duas exigem a authority ROLE_ADMIN, que só existe se o
                        // JwtAuthenticationConverter (lá embaixo) conseguir ler o claim "role"
                        // do token e transformar em "ROLE_ADMIN".
                        .requestMatchers(HttpMethod.PATCH, "/funcionarios/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/funcionarios/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/funcionarios").permitAll()
                        .anyRequest().authenticated()
                )
                // Sem sessão em memória - cada requisição se prova sozinha com o JWT,
                // nada fica guardado no servidor entre uma chamada e outra.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Ativa a validação de Bearer token em toda rota que não é permitAll();
                // usa o jwtDecoder (confere assinatura/expiração) e o conversor customizado
                // (mapeia o claim "role" pra authority ROLE_X).
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .csrf(csrf -> csrf.disable())
                .build();
    }

    // Usado em dois lugares: FuncionarioService ao criar/atualizar senha, e
    // internamente pelo AuthenticationManager pra comparar a senha do login com o hash salvo.
    @Bean
    public PasswordEncoder passwordEncoder(){
        return  new BCryptPasswordEncoder();
    }

    // Gera o JWT no momento do login (usado pelo TokenService).
    @Bean
    public JwtEncoder jwtEncoder() {
        JWKSource<SecurityContext> jwkSource = new ImmutableSecret<>(secretKey());
        return new NimbusJwtEncoder(jwkSource);
    }

    // Valida o JWT que volta em cada requisição protegida: confere assinatura e
    // expiração usando a mesma chave do jwtEncoder. É obrigatório existir pra
    // oauth2ResourceServer(...).jwt(...) funcionar.
    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(secretKey())
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    // Ponto de entrada que o AuthController chama pra conferir cpf+senha contra o
    // banco (via CustomUserDetailService + passwordEncoder), antes de emitir o token.
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // Por padrão o Spring só sabe ler authorities de um claim "scope"/"scp".
    // Como o TokenService grava a role num claim customizado chamado "role",
    // precisa desse conversor pra traduzir "role": "ADMIN" -> authority "ROLE_ADMIN",
    // que é o que .hasRole("ADMIN") procura.
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthorityPrefix("ROLE_");
        authoritiesConverter.setAuthoritiesClaimName("role");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return converter;
    }

    // SecretKeySpec empacota os bytes do segredo + o nome do algoritmo (JCA) que
    // eles servem, porque é esse o tipo que Mac/NimbusJwtEncoder/Decoder esperam
    // receber, não um byte[] solto.
    private SecretKeySpec secretKey() {
        return new SecretKeySpec(tokenSecret.getBytes(), "HmacSHA256");
    }

}