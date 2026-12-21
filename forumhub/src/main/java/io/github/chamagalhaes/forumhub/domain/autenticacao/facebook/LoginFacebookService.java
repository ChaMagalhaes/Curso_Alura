package io.github.chamagalhaes.forumhub.domain.autenticacao.facebook;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class LoginFacebookService {

    private final String clientId;
    private final String clientSecret;
    private final String redirectUri = "http://localhost:8080/login/facebook/autorizado";
    private final RestClient restClient;

    public LoginFacebookService(RestClient.Builder restClientBuilder,
                                @Value("${facebook.client-id}") String clientId,
                                @Value("${facebook.client-secret}") String clientSecret) {
        this.restClient = restClientBuilder.build();
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public String gerarUrl() {
        return "https://www.facebook.com/v26.0/dialog/oauth" +
                "?client_id=" + clientId +
                "&redirect_uri=" + redirectUri +
                "&scope=email,public_profile";
    }

    public String obterToken(String code) {
        return restClient.get()
                .uri("https://graph.facebook.com/v26.0/oauth/access_token" +
                                "?client_id={clientId}&redirect_uri={redirectUri}" +
                                "&client_secret={clientSecret}&code={code}",
                        clientId, redirectUri, clientSecret, code)
                .retrieve()
                .body(String.class);
    }
}