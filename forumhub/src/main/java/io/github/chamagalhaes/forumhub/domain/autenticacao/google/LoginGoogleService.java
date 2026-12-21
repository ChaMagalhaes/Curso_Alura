package io.github.chamagalhaes.forumhub.domain.autenticacao.google;

import com.auth0.jwt.JWT;
import io.github.chamagalhaes.forumhub.domain.usuario.DadosCadastroUsuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.UUID;

@Service
public class LoginGoogleService {

    private final String clientId;
    private final String clientSecret;
    private final String redirectUri = "http://localhost:8080/login/google/autorizado";
    private final String redirectUriRegistro = "http://localhost:8080/login/google/registro-autorizado";
    private final RestClient restClient;

    public LoginGoogleService(RestClient.Builder restClientBuilder,
                              @Value("${google.client-id}") String clientId,
                              @Value("${google.client-secret}") String clientSecret) {
        this.restClient = restClientBuilder.build();
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public String gerarUrl() {
        return "https://accounts.google.com/o/oauth2/v2/auth" +
                "?client_id=" + clientId +
                "&redirect_uri=" + redirectUri +
                "&scope=https://www.googleapis.com/auth/userinfo.email" +
                "&response_type=code" +
                "&access_type=offline" +   // pede o refresh token
                "&prompt=consent";         // força o Google a mandar de novo (bom para testar)
    }

    public String gerarUrlRegistro() {
        return "https://accounts.google.com/o/oauth2/v2/auth" +
                "?client_id=" + clientId +
                "&redirect_uri=" + redirectUriRegistro +
                "&scope=https://www.googleapis.com/auth/userinfo.email" +
                "%20https://www.googleapis.com/auth/userinfo.profile" +
                "&response_type=code";
    }

    private Map<String, Object> obterTokens(String code, String uri) {
        return restClient.post()
                .uri("https://oauth2.googleapis.com/token")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(Map.of("code", code, "client_id", clientId,
                        "client_secret", clientSecret, "redirect_uri", uri,
                        "grant_type", "authorization_code"))
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
    }


    public String obterEmail(String code) {
        var tokens = obterTokens(code, redirectUri);
        var idToken = tokens.get("id_token").toString();
        var refreshToken = tokens.get("refresh_token");

        if (refreshToken != null) {
            // aqui você salvaria no banco
            System.out.println("Refresh token recebido");
        }

        return JWT.decode(idToken).getClaim("email").asString();
    }

    public DadosCadastroUsuario obterDadosOAuth(String code) {
        var idToken = obterTokens(code, redirectUriRegistro).get("id_token").toString();
        var jwt = JWT.decode(idToken);

        var email = jwt.getClaim("email").asString();
        var nomeCompleto = jwt.getClaim("name").asString();
        var nomeUsuario = email.split("@")[0];
        var senha = UUID.randomUUID().toString();

        return new DadosCadastroUsuario(email, senha, nomeCompleto, nomeUsuario, null, null);
    }

    public String renovarAccessToken(String refreshToken) {
        var resposta = restClient.post()
                .uri("https://oauth2.googleapis.com/token")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(Map.of("client_id", clientId,
                        "client_secret", clientSecret,
                        "refresh_token", refreshToken,
                        "grant_type", "refresh_token"))
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});

        return resposta.get("access_token").toString();
    }
}