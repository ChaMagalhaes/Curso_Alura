package io.github.chamagalhaes.forumhub.domain.autenticacao.microsoft;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

@Service
public class LoginMicrosoftService {

    private final String clientId;
    private final String clientSecret;
    private final String redirectUri = "http://localhost:8080/login/microsoft/autorizado";
    private final RestClient restClient;

    public LoginMicrosoftService(RestClient.Builder restClientBuilder,
                                 @Value("${microsoft.client-id}") String clientId,
                                 @Value("${microsoft.client-secret}") String clientSecret) {
        this.restClient = restClientBuilder.build();
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public String gerarUrl() {
        return "https://login.microsoftonline.com/consumers/oauth2/v2.0/authorize" +
                "?client_id=" + clientId +
                "&redirect_uri=" + redirectUri +
                "&response_type=code" +
                "&scope=openid%20email%20profile";
    }

    public String obterToken(String code) {
        var dados = new LinkedMultiValueMap<String, String>();
        dados.add("client_id", clientId);
        dados.add("client_secret", clientSecret);
        dados.add("code", code);
        dados.add("redirect_uri", redirectUri);
        dados.add("grant_type", "authorization_code");

        return restClient.post()
                .uri("https://login.microsoftonline.com/consumers/oauth2/v2.0/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(dados)
                .retrieve()
                .body(String.class);
    }
}