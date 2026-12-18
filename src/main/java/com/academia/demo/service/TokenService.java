package com.academia.demo.service;

import com.academia.demo.data.PessoasEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

// Responsável por emitir (assinar) o JWT depois que o AuthController já confirmou
// que o cpf/senha batem com o banco. Não faz nenhuma validação de credenciais aqui.
@Service
public class TokenService {

    // JwtEncoder é o bean definido em SecurityConfig, construído com a chave
    // simétrica lida de JWT_SECRET. É ele quem sabe transformar claims + header em
    // uma string JWT assinada.
    private final JwtEncoder jwtEncoder;

    // Nome da aplicação (application.yaml -> spring.application.name) usado como
    // "issuer" do token, pra identificar qual API emitiu aquele JWT.
    @Value("${spring.application.name}")
    private String issuer;

    public TokenService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    public String gerarToken(PessoasEntity pessoa) {
        Instant agora = Instant.now();

        // subject = dono do token (id da pessoa no banco)
        // expiresAt = validade fixa de 4 horas a partir da emissão
        // claim "role" = perfil/permissão, usado depois pelo JwtAuthenticationConverter
        // em SecurityConfig pra decidir quem pode acessar rota de ADMIN
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(pessoa.getId().toString())
                .issuedAt(agora)
                .expiresAt(agora.plus(4, ChronoUnit.HOURS))
                .claim("role", pessoa.getRole().name())
                .build();

        // HS256: mesma chave simétrica assina aqui e valida depois no JwtDecoder
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}