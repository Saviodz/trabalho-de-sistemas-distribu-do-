package javafx.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.model.domain.Aluno;
import javafx.model.domain.RegistroDeAcesso;

public class RegistroDeAcessoDAO {

    private Connection connection;
    private String mensagemErro;

    public Connection getConnection() {
        return connection;
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }

    public String getMensagemErro() {
        return mensagemErro;
    }

    public boolean inserir(RegistroDeAcesso registro) {
        return inserirComValidacao(registro);
    }

    public boolean inserirComValidacao(RegistroDeAcesso registro) {
        mensagemErro = null;
        boolean autoCommitAnterior = true;

        try {
            autoCommitAnterior = connection.getAutoCommit();
            connection.setAutoCommit(false);

            if (!alunoExiste(registro.getAluno().getCodigo())) {
                mensagemErro = "O aluno selecionado não existe.";
                connection.rollback();
                return false;
            }

            if (!alunoEstaAtivo(registro.getAluno().getCodigo())) {
                mensagemErro = "O aluno selecionado não está com situação de acesso Ativo.";
                connection.rollback();
                return false;
            }

            if (registroJaExiste(registro, false)) {
                mensagemErro = "Este acesso já foi registrado para este aluno, rota, data e tipo.";
                connection.rollback();
                return false;
            }

            // REGRA DE NEGÓCIO - RN01: O aluno não pode registrar mais de 2 embarques no mesmo dia
            
            if (alunoExcedeuEmbarquesDia(registro.getAluno().getCodigo(), registro.getViagem().getCodigo())) {
                mensagemErro = "RN01: O aluno já possui 2 embarques registrados neste dia. Não é permitido mais de 2 embarques por dia.";
                connection.rollback();
                return false;
            }

            String sql = "INSERT INTO registros_acesso(aluno_codigo, viagem_codigo, hora_entrada, hora_saida, horario_registro, observacao) "
                    + "VALUES(?,?,?,?,?,?)";

            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, registro.getAluno().getCodigo());
            stmt.setInt(2, registro.getViagem().getCodigo());
            stmt.setString(3, registro.getHoraEntrada());
            stmt.setString(4, registro.getHoraSaida());
            stmt.setTimestamp(5, registro.getHorarioRegistro());
            stmt.setString(6, registro.getObservacao());

            stmt.execute();

            connection.commit();
            return true;

        } catch (SQLException ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                Logger.getLogger(RegistroDeAcessoDAO.class.getName()).log(Level.SEVERE, null, rollbackEx);
            }

            Logger.getLogger(RegistroDeAcessoDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao inserir registro de acesso: " + ex.getMessage();
            return false;

        } finally {
            try {
                connection.setAutoCommit(autoCommitAnterior);
            } catch (SQLException ex) {
                Logger.getLogger(RegistroDeAcessoDAO.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    public boolean alterar(RegistroDeAcesso registro) {
        mensagemErro = null;
        boolean autoCommitAnterior = true;

        try {
            autoCommitAnterior = connection.getAutoCommit();
            connection.setAutoCommit(false);

            if (!alunoExiste(registro.getAluno().getCodigo())) {
                mensagemErro = "O aluno selecionado não existe.";
                connection.rollback();
                return false;
            }

            if (!alunoEstaAtivo(registro.getAluno().getCodigo())) {
                mensagemErro = "O aluno selecionado não está com situação de acesso Ativo.";
                connection.rollback();
                return false;
            }

            if (registroJaExiste(registro, true)) {
                mensagemErro = "Já existe outro registro igual para este aluno, rota, data e tipo.";
                connection.rollback();
                return false;
            }

            String sql = "UPDATE registros_acesso SET aluno_codigo=?, viagem_codigo=?, hora_entrada=?, hora_saida=?, horario_registro=?, observacao=? "
                    + "WHERE codigo=?";

            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, registro.getAluno().getCodigo());
            stmt.setInt(2, registro.getViagem().getCodigo());
            stmt.setString(3, registro.getHoraEntrada());
            stmt.setString(4, registro.getHoraSaida());
            stmt.setTimestamp(5, registro.getHorarioRegistro());
            stmt.setString(6, registro.getObservacao());
            stmt.setInt(7, registro.getCodigo());

            stmt.execute();

            connection.commit();
            return true;

        } catch (SQLException ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                Logger.getLogger(RegistroDeAcessoDAO.class.getName()).log(Level.SEVERE, null, rollbackEx);
            }

            Logger.getLogger(RegistroDeAcessoDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao alterar registro de acesso: " + ex.getMessage();
            return false;

        } finally {
            try {
                connection.setAutoCommit(autoCommitAnterior);
            } catch (SQLException ex) {
                Logger.getLogger(RegistroDeAcessoDAO.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    public boolean remover(RegistroDeAcesso registro) {
        String sql = "DELETE FROM registros_acesso WHERE codigo=?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, registro.getCodigo());
            stmt.execute();
            return true;

        } catch (SQLException ex) {
            Logger.getLogger(RegistroDeAcessoDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao remover registro de acesso: " + ex.getMessage();
            return false;
        }
    }

    public List<RegistroDeAcesso> listar() {
        String sql = "SELECT ra.codigo, ra.viagem_codigo, ra.hora_entrada, ra.hora_saida, ra.horario_registro, ra.observacao, "
                + "a.codigo AS aluno_codigo, a.nome AS aluno_nome, a.cpf AS aluno_cpf, a.situacao_acesso, "
                + "rv.rota AS viagem_rota "
                + "FROM registros_acesso ra "
                + "INNER JOIN alunos a ON a.codigo = ra.aluno_codigo "
                + "INNER JOIN registros_viagem rv ON rv.codigo = ra.viagem_codigo "
                + "ORDER BY ra.horario_registro DESC";

        List<RegistroDeAcesso> retorno = new ArrayList<>();

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet resultado = stmt.executeQuery();

            while (resultado.next()) {
                RegistroDeAcesso registro = montarRegistroAcesso(resultado);
                retorno.add(registro);
            }

        } catch (SQLException ex) {
            Logger.getLogger(RegistroDeAcessoDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao listar registros de acesso: " + ex.getMessage();
        }

        return retorno;
    }

    public RegistroDeAcesso buscar(RegistroDeAcesso registro) {
        String sql = "SELECT ra.codigo, ra.viagem_codigo, ra.hora_entrada, ra.hora_saida, ra.horario_registro, ra.observacao, "
                + "a.codigo AS aluno_codigo, a.nome AS aluno_nome, a.cpf AS aluno_cpf, a.situacao_acesso, "
                + "rv.rota AS viagem_rota "
                + "FROM registros_acesso ra "
                + "INNER JOIN alunos a ON a.codigo = ra.aluno_codigo "
                + "INNER JOIN registros_viagem rv ON rv.codigo = ra.viagem_codigo "
                + "WHERE ra.codigo=?";

        RegistroDeAcesso retorno = null;

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, registro.getCodigo());

            ResultSet resultado = stmt.executeQuery();

            if (resultado.next()) {
                retorno = montarRegistroAcesso(resultado);
            }

        } catch (SQLException ex) {
            Logger.getLogger(RegistroDeAcessoDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao buscar registro de acesso: " + ex.getMessage();
        }

        return retorno;
    }

    private boolean alunoExiste(int alunoCodigo) throws SQLException {
        String sql = "SELECT codigo FROM alunos WHERE codigo=?";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, alunoCodigo);

        ResultSet resultado = stmt.executeQuery();
        return resultado.next();
    }

    private boolean alunoEstaAtivo(int alunoCodigo) throws SQLException {
        String sql = "SELECT codigo FROM alunos WHERE codigo=? AND situacao_acesso='Ativo'";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, alunoCodigo);

        ResultSet resultado = stmt.executeQuery();
        return resultado.next();
    }

    private boolean registroJaExiste(RegistroDeAcesso registro, boolean ignorarCodigoAtual) throws SQLException {
        String sql = "SELECT codigo FROM registros_acesso "
                + "WHERE aluno_codigo=? AND viagem_codigo=?";

        if (ignorarCodigoAtual) {
            sql += " AND codigo <> ?";
        }

        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, registro.getAluno().getCodigo());
        stmt.setInt(2, registro.getViagem().getCodigo());

        if (ignorarCodigoAtual) {
            stmt.setInt(3, registro.getCodigo());
        }

        ResultSet resultado = stmt.executeQuery();
        return resultado.next();
    }


    // =========================================================================
    // REGRA DE NEGÓCIO - RN01: Verifica se o aluno já possui 2 ou mais embarques no mesmo dia da viagem
    // =========================================================================
    public boolean alunoExcedeuEmbarquesDia(int alunoCodigo, int viagemCodigo) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM registros_acesso ra "
                + "INNER JOIN registros_viagem rv ON rv.codigo = ra.viagem_codigo "
                + "WHERE ra.aluno_codigo = ? "
                + "AND rv.data_viagem = (SELECT data_viagem FROM registros_viagem WHERE codigo = ?) "
                + "AND ra.hora_entrada IS NOT NULL";

        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, alunoCodigo);
        stmt.setInt(2, viagemCodigo);

        ResultSet resultado = stmt.executeQuery();
        if (resultado.next()) {
            return resultado.getInt("total") >= 2;
        }
        return false;
    }

    // =========================================================================
    // REGRA DE NEGÓCIO - RN02: Verifica se o aluno pode registrar desembarque.
    // Só pode se tiver mais embarques do que desembarques no mesmo dia.
    // =========================================================================
    public boolean alunoPodeDesembarcar(int alunoCodigo, int viagemCodigo) throws SQLException {
        String sqlDataViagem = "SELECT data_viagem FROM registros_viagem WHERE codigo = ?";
        PreparedStatement stmtData = connection.prepareStatement(sqlDataViagem);
        stmtData.setInt(1, viagemCodigo);
        ResultSet rsData = stmtData.executeQuery();
        if (!rsData.next()) return false;
        java.sql.Date dataViagem = rsData.getDate("data_viagem");

        String sql = "SELECT "
                + "COUNT(CASE WHEN ra.hora_entrada IS NOT NULL THEN 1 END) AS embarques, "
                + "COUNT(CASE WHEN ra.hora_saida IS NOT NULL THEN 1 END) AS desembarques "
                + "FROM registros_acesso ra "
                + "INNER JOIN registros_viagem rv ON rv.codigo = ra.viagem_codigo "
                + "WHERE ra.aluno_codigo = ? AND rv.data_viagem = ?";

        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, alunoCodigo);
        stmt.setDate(2, dataViagem);

        ResultSet resultado = stmt.executeQuery();
        if (resultado.next()) {
            int embarques = resultado.getInt("embarques");
            int desembarques = resultado.getInt("desembarques");
            return embarques > desembarques;
        }
        return false;
    }

    private RegistroDeAcesso montarRegistroAcesso(ResultSet resultado) throws SQLException {
        Aluno aluno = new Aluno();
        aluno.setCodigo(resultado.getInt("aluno_codigo"));
        aluno.setNome(resultado.getString("aluno_nome"));
        aluno.setCpf(resultado.getString("aluno_cpf"));
        aluno.setSituacaoAcesso(resultado.getString("situacao_acesso"));

        RegistroDeAcesso registro = new RegistroDeAcesso();
        registro.setCodigo(resultado.getInt("codigo"));
        registro.setAluno(aluno);

        javafx.model.domain.RegistroDeViagem viagem = new javafx.model.domain.RegistroDeViagem();
        viagem.setCodigo(resultado.getInt("viagem_codigo"));
        viagem.setRota(resultado.getString("viagem_rota"));
        registro.setViagem(viagem);

        registro.setHoraEntrada(resultado.getString("hora_entrada"));
        registro.setHoraSaida(resultado.getString("hora_saida"));
        registro.setHorarioRegistro(resultado.getTimestamp("horario_registro"));
        registro.setObservacao(resultado.getString("observacao"));

        return registro;
    }
}