package javafx.model.domain;

import java.sql.Date;

public class Motorista {

    private int codigo;
    private String nome;
    private String cpf;
    private String cnh;
    private Date validadeCnh;
    private String categoriaCnh;
    private String telefone;
    private String situacao;

    public Motorista() {
    }

    public Motorista(int codigo, String nome, String cpf, String cnh, Date validadeCnh, String categoriaCnh, String telefone, String situacao) {
        this.codigo = codigo;
        this.nome = nome;
        this.cpf = cpf;
        this.cnh = cnh;
        this.validadeCnh = validadeCnh;
        this.categoriaCnh = categoriaCnh;
        this.telefone = telefone;
        this.situacao = situacao;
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

    public String getCnh() {
        return cnh;
    }

    public void setCnh(String cnh) {
        this.cnh = cnh;
    }

    public Date getValidadeCnh() {
        return validadeCnh;
    }

    public void setValidadeCnh(Date validadeCnh) {
        this.validadeCnh = validadeCnh;
    }

    public String getCategoriaCnh() {
        return categoriaCnh;
    }

    public void setCategoriaCnh(String categoriaCnh) {
        this.categoriaCnh = categoriaCnh;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getSituacao() {
        return situacao;
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }

    @Override
    public String toString() {
        return this.nome;
    }
}