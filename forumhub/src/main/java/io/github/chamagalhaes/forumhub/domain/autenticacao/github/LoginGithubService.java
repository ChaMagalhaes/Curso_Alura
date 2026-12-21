package io.github.chamagalhaes.forumhub.domain.autenticacao.github;

import io.github.chamagalhaes.forumhub.domain.usuario.DadosCadastroUsuario;
import io.github.chamagalhaes.forumhub.infra.exception.RegraDeNegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.UUID;

@Service
public class LoginGithubService {

    private final String clientId;
    private final String clientSecret;
    private final String clientIdRegistro;
    private final String clientSecretRegistro;
    private final String redirectUri = "http://localhost:8080/login/github/autorizado";
    private final String redirectUriRegistro = "http://localhost:8080/login/github/registro-autorizado";
    private final RestClient restClient;

    public LoginGithubService(RestClient.Builder restClientBuilder,
                              @Value("${github.client-id}") String clientId,
                              @Value("${github.client-secret}") String clientSecret,
                              @Value("${github.registro.client-id}") String clientIdRegistro,
                              @Value("${github.registro.client-secret}") String clientSecretRegistro) {
        this.restClient = restClientBuilder.build();
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.clientIdRegistro = clientIdRegistro;
        this.clientSecretRegistro = clientSecretRegistro;
    }

    public String gerarUrl() {
        return montarUrl(clientId, redirectUri);
    }

    public String gerarUrlRegistro() {
        return montarUrl(clientIdRegistro, redirectUriRegistro);
    }

    public String obterEmail(String code) {
        var token = obterToken(code, clientId, clientSecret, redirectUri);
        return buscarEmail(criarHeaders(token));
    }

    public DadosCadastroUsuario obterDadosOAuth(String code) {
        var token = obterToken(code, clientIdRegistro, clientSecretRegistro, redirectUriRegistro);
        var headers = criarHeaders(token);
        var email = buscarEmail(headers);

        var resposta = restClient.get()
                .uri("https://api.github.com/user")
                .headers(h -> h.addAll(headers))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(Map.class);

        var nomeUsuario = resposta.get("login").toString();
        // "name" vem nulo se o perfil do GitHub não tiver nome preenchido
        var nome = resposta.get("name");
        var nomeCompleto = nome != null ? nome.toString() : nomeUsuario;
        var senha = UUID.randomUUID().toString();

        return new DadosCadastroUsuario(email, senha, nomeCompleto, nomeUsuario, null, null);
    }

    private String montarUrl(String id, String uri) {
        return "https://github.com/login/oauth/authorize" +
                "?client_id=" + id +
                "&redirect_uri=" + uri +
                "&scope=read:user,user:email";
    }

    private HttpHeaders criarHeaders(String token) {
        var headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }

    private String buscarEmail(HttpHeaders headers) {
        var resposta = restClient.get()
                .uri("https://api.github.com/user/emails")
                .headers(h -> h.addAll(headers))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(DadosEmail[].class);

        for (DadosEmail d : resposta) {
            if (d.primary() && d.verified()) {
                return d.email();
            }
        }
        throw new RegraDeNegocioException("Nenhum e-mail principal verificado no GitHub!");
    }

    private String obterToken(String code, String id, String secret, String uri) {
        var resposta = restClient.post()
                .uri("https://github.com/login/oauth/access_token")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(Map.of("code", code, "client_id", id,
                        "client_secret", secret, "redirect_uri", uri))
                .retrieve()
                .body(Map.class);

        return resposta.get("access_token").toString();
    }
}