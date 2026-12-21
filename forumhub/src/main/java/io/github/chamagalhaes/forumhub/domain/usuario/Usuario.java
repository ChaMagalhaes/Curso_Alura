package io.github.chamagalhaes.forumhub.domain.usuario;

import io.github.chamagalhaes.forumhub.domain.perfil.Perfil;
import io.github.chamagalhaes.forumhub.domain.usuario.a2f.TipoA2f;
import io.github.chamagalhaes.forumhub.infra.exception.RegraDeNegocioException;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="usuarios")
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nomeCompleto;
    private String email;
    private String senha;
    private String nomeUsuario;
    private String biografia;
    private String miniBiografia;
    private Boolean verificado;
    private String token;
    private LocalDateTime expiracaoToken;
    private Boolean ativo;
    private String secret;
    @Enumerated(EnumType.ORDINAL)
    private TipoA2f a2fTipo;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "usuarios_perfis",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "perfil_id"))
    private List<Perfil> perfis = new ArrayList<>();

    @Deprecated
    public Usuario(){}

    public Usuario(DadosCadastroUsuario dados, String senhaCriptografada, Perfil perfil, boolean verificado) {
        this.nomeCompleto = dados.nomeCompleto();
        this.email = dados.email();
        this.senha = senhaCriptografada;
        this.nomeUsuario = dados.nomeUsuario();
        this.biografia = dados.biografia();
        this.miniBiografia = dados.miniBiografia();
        this.verificado = verificado;
        this.ativo = verificado;
        if(!verificado){
            this.token = UUID.randomUUID().toString();
            this.expiracaoToken = LocalDateTime.now().plusMinutes(30);
        }
        this.a2fTipo = TipoA2f.DESATIVADO;
        this.perfis.add(perfil);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return perfis;
    }

    @Override
    public String getPassword() {
        return senha;
    }

    @Override
    public String getUsername() {
        return email;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public String getBiografia() {
        return biografia;
    }

    public String getMiniBiografia() {
        return miniBiografia;
    }

    public Long getId() {
        return id;
    }

    public String getToken() {
        return token;
    }

    public void verificar() {
        if(expiracaoToken.isBefore(LocalDateTime.now())){
            throw new RegraDeNegocioException("Link de verificação expirou!");
        }
        this.verificado = true;
        this.ativo = true;
        this.token = null;
        this.expiracaoToken = null;
    }

    public void desativar() {
        this.ativo = false;
    }

    public Usuario alterarDados(DadosEdicaoUsuario dados) {
        if(dados.nomeUsuario() != null){
            this.nomeUsuario = dados.nomeUsuario();
        }
        if(dados.miniBiografia() != null){
            this.miniBiografia = dados.miniBiografia();
        }
        if(dados.biografia() != null){
            this.biografia = dados.biografia();
        }
        return this;
    }

    public void alterarSenha(String senhaCriptografada) {
        this.senha = senhaCriptografada;
    }

    public void adicionarPerfil(Perfil perfil) {
        this.perfis.add(perfil);
    }

    public void reativar() {
        this.ativo = true;
    }

    public void gerarSecret(String secret) {
        this.secret = secret;
        this.expiracaoToken = null;
    }

    public void gerarCodigoEmail(String codigo) {
        this.secret = codigo;
        this.expiracaoToken = LocalDateTime.now().plusMinutes(10);
    }

    public boolean codigoEmailValido(String codigo) {
        return secret != null && secret.equals(codigo)
                && expiracaoToken != null && expiracaoToken.isAfter(LocalDateTime.now());
    }

    public void invalidarCodigoEmail() {
        this.secret = null;
        this.expiracaoToken = null;
    }

    public String getSecret() {
        return this.secret;
    }

    public TipoA2f getTipoA2f() {
        return this.a2fTipo == null ? TipoA2f.DESATIVADO : this.a2fTipo;
    }

    public void ativarA2f(TipoA2f a2f) {
        this.a2fTipo = a2f;
    }
}