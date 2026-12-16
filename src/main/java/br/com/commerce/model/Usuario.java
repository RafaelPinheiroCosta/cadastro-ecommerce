package br.com.commerce.model;

import br.com.commerce.exception.CampoInvalidoException;
import java.util.Locale;

public class Usuario {

    private Long id;
    private String nome;
    private String email;
    private Perfil perfil;

    public Usuario(String nome, String email, Perfil perfil) {
        this(null, nome, email, perfil);
    }

    public Usuario(Long id, String nome, String email, Perfil perfil) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("ID inválido.");
        }

        this.id = id;
        alterarDados(nome, email, perfil);
    }

    public void alterarDados(String nome, String email, Perfil perfil) {
        String nomeNormalizado = nome == null ? "" : nome.strip();
        String emailNormalizado = email == null
                ? "" : email.strip().toLowerCase(Locale.ROOT);

        validarNome(nomeNormalizado);
        validarEmail(emailNormalizado);
        validarPerfil(perfil);

        this.nome = nomeNormalizado;
        this.email = emailNormalizado;
        this.perfil = perfil;
    }

    private void validarNome(String nome) {
        if (nome.length() < 3 || nome.length() > 100) {
            throw new CampoInvalidoException(
                    "nome", "Nome deve ter entre 3 e 100 caracteres.");
        }
    }

    private void validarEmail(String email) {
        if (email.length() > 150
                || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new CampoInvalidoException(
                    "email", "E-mail inválido (máx. 150 caracteres).");
        }
    }

    private void validarPerfil(Perfil perfil) {
        if (perfil == null) {
            throw new CampoInvalidoException("perfil", "Informe o perfil.");
        }
    }

    public void atribuirId(long id) {
        if (this.id != null || id <= 0) {
            throw new IllegalStateException("ID já definido ou inválido.");
        }

        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public Perfil getPerfil() {
        return perfil;
    }
}
