package javafx.model.domain;

import java.sql.Date;

public class Aluno {

    private int codigo;
    private String nome;
    private String cpf;
    private Date dataNascimento;
    private String endereco;
    private String telefone;
    private String responsavelLegal;
    private String situacaoAcesso;
    private String foto;

    public Aluno() {
    }

    public Aluno(int codigo, String nome, String cpf, Date dataNascimento, String endereco,
                 String telefone, String responsavelLegal, String situacaoAcesso, String foto) {
        this.codigo = codigo;
        this.nome = nome;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.endereco = endereco;
        this.telefone = telefone;
        this.responsavelLegal = responsavelLegal;
        this.situacaoAcesso = situacaoAcesso;
        this.foto = foto;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }


    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public Date getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(Date dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getResponsavelLegal() {
        return responsavelLegal;
    }

    public void setResponsavelLegal(String responsavelLegal) {
        this.responsavelLegal = responsavelLegal;
    }

    public String getSituacaoAcesso() {
        return situacaoAcesso;
    }

    public void setSituacaoAcesso(String situacaoAcesso) {
        this.situacaoAcesso = situacaoAcesso;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    @Override
    public String toString() {
        return this.nome;
    }
}