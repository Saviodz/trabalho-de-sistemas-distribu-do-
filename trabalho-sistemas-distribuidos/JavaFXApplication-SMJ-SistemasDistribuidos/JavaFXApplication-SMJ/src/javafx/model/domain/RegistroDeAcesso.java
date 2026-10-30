package javafx.model.domain;

import java.sql.Date;
import java.sql.Timestamp;

public class RegistroDeAcesso {

    private int codigo;
    private Aluno aluno;
    private RegistroDeViagem viagem;
    private String horaEntrada;
    private String horaSaida;
    private Timestamp horarioRegistro;
    private String observacao;

    public RegistroDeAcesso() {
    }

    public RegistroDeAcesso(int codigo, Aluno aluno, RegistroDeViagem viagem, String horaEntrada, String horaSaida, Timestamp horarioRegistro, String observacao) {
        this.codigo = codigo;
        this.aluno = aluno;
        this.viagem = viagem;
        this.horaEntrada = horaEntrada;
        this.horaSaida = horaSaida;
        this.horarioRegistro = horarioRegistro;
        this.observacao = observacao;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public void setAluno(Aluno aluno) {
        this.aluno = aluno;
    }

    public RegistroDeViagem getViagem() {
        return viagem;
    }

    public void setViagem(RegistroDeViagem viagem) {
        this.viagem = viagem;
    }

    public String getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(String horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public String getHoraSaida() {
        return horaSaida;
    }

    public void setHoraSaida(String horaSaida) {
        this.horaSaida = horaSaida;
    }

    public Timestamp getHorarioRegistro() {
        return horarioRegistro;
    }

    public void setHorarioRegistro(Timestamp horarioRegistro) {
        this.horarioRegistro = horarioRegistro;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public String getNomeAluno() {
        if (aluno != null) {
            return aluno.getNome();
        }
        return "";
    }

    public String getCpfAluno() {
        if (aluno != null) {
            return aluno.getCpf();
        }
        return "";
    }

    public String getSituacaoAluno() {
        if (aluno != null) {
            return aluno.getSituacaoAcesso();
        }
        return "";
    }

    public String getRotaViagem() {
        if (viagem != null) {
            return viagem.getRota();
        }
        return "";
    }
}