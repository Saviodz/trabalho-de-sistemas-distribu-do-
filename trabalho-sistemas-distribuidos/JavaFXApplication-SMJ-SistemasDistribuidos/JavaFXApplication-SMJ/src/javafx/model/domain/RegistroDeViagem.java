package javafx.model.domain;

import java.sql.Date;

public class RegistroDeViagem {

    private int codigo;
    private Motorista motorista;
    private String rota;
    private Date dataViagem;
    private String horaSaida;
    private String horaChegada;
    private int quantidadeAlunos;
    private String observacao;
    private String status;

    public RegistroDeViagem() {
        this.status = "Pendente";
    }

    public RegistroDeViagem(int codigo, Motorista motorista, String rota, Date dataViagem, String horaSaida, String horaChegada, int quantidadeAlunos, String observacao, String status) {
        this.codigo = codigo;
        this.motorista = motorista;
        this.rota = rota;
        this.dataViagem = dataViagem;
        this.horaSaida = horaSaida;
        this.horaChegada = horaChegada;
        this.quantidadeAlunos = quantidadeAlunos;
        this.observacao = observacao;
        this.status = status;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public Motorista getMotorista() {
        return motorista;
    }

    public void setMotorista(Motorista motorista) {
        this.motorista = motorista;
    }

    public String getRota() {
        return rota;
    }

    public void setRota(String rota) {
        this.rota = rota;
    }

    public Date getDataViagem() {
        return dataViagem;
    }

    public void setDataViagem(Date dataViagem) {
        this.dataViagem = dataViagem;
    }

    public String getHoraSaida() {
        return horaSaida;
    }

    public void setHoraSaida(String horaSaida) {
        this.horaSaida = horaSaida;
    }

    public String getHoraChegada() {
        return horaChegada;
    }

    public void setHoraChegada(String horaChegada) {
        this.horaChegada = horaChegada;
    }

    public int getQuantidadeAlunos() {
        return quantidadeAlunos;
    }

    public void setQuantidadeAlunos(int quantidadeAlunos) {
        this.quantidadeAlunos = quantidadeAlunos;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNomeMotorista() {
        if (motorista != null) {
            return motorista.getNome();
        }
        return "";
    }

    public String getSituacaoMotorista() {
        if (motorista != null) {
            return motorista.getSituacao();
        }
        return "";
    }

    @Override
    public String toString() {
        if (motorista != null && rota != null) {
            return motorista.getNome() + " - " + rota;
        }
        return rota != null ? rota : "";
    }
}
