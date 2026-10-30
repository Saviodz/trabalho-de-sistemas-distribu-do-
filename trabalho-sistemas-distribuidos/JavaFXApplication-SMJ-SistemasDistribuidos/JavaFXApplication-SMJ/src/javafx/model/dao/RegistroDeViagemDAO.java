package javafx.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.model.domain.Motorista;
import javafx.model.domain.RegistroDeViagem;

public class RegistroDeViagemDAO {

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

    public boolean inserir(RegistroDeViagem viagem) {
        return inserirComValidacao(viagem);
    }

    public boolean inserirComValidacao(RegistroDeViagem viagem) {
        mensagemErro = null;
        boolean autoCommitAnterior = true;

        try {
            autoCommitAnterior = connection.getAutoCommit();
            connection.setAutoCommit(false);

            // transacao 1: verificar se motorista existe
            if (!motoristaExiste(viagem.getMotorista().getCodigo())) {
                mensagemErro = "O motorista selecionado não existe.";
                connection.rollback();
                return false;
            }

            // transacao 2: verificar se motorista esta ativo
            if (!motoristaEstaAtivo(viagem.getMotorista().getCodigo())) {
                mensagemErro = "O motorista selecionado não está com situação Ativo.";
                connection.rollback();
                return false;
            }

            // transacao 3: verificar se motorista tem cnh valida
            if (!motoristaCnhValida(viagem.getMotorista().getCodigo())) {
                mensagemErro = "O motorista selecionado está com a CNH vencida.";
                connection.rollback();
                return false;
            }

            // transacao 4: verificar conflito de viagem
            if (viagemConflitante(viagem, false)) {
                mensagemErro = "Já existe uma viagem registrada para este motorista na mesma data e horário.";
                connection.rollback();
                return false;
            }

            // transacao 5: inserir a viagem
            String sql = "INSERT INTO registros_viagem(motorista_codigo, rota, data_viagem, hora_saida, hora_chegada, quantidade_alunos, observacao, status) " + "VALUES(?,?,?,?,?,?,?,?)";

            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, viagem.getMotorista().getCodigo());
            stmt.setString(2, viagem.getRota());
            stmt.setDate(3, viagem.getDataViagem());
            stmt.setString(4, viagem.getHoraSaida());
            stmt.setString(5, viagem.getHoraChegada());
            stmt.setInt(6, viagem.getQuantidadeAlunos());
            stmt.setString(7, viagem.getObservacao());
            stmt.setString(8, viagem.getStatus() != null ? viagem.getStatus() : "Pendente");

            stmt.execute();

            connection.commit();
            return true;

        } catch (SQLException ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                Logger.getLogger(RegistroDeViagemDAO.class.getName()).log(Level.SEVERE, null, rollbackEx);
            }

            Logger.getLogger(RegistroDeViagemDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao inserir registro de viagem: " + ex.getMessage();
            return false;

        } finally {
            try {
                connection.setAutoCommit(autoCommitAnterior);
            } catch (SQLException ex) {
                Logger.getLogger(RegistroDeViagemDAO.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    public boolean alterar(RegistroDeViagem viagem) {
        mensagemErro = null;
        boolean autoCommitAnterior = true;

        try {
            autoCommitAnterior = connection.getAutoCommit();
            connection.setAutoCommit(false);

            if (!motoristaExiste(viagem.getMotorista().getCodigo())) {
                mensagemErro = "O motorista selecionado não existe.";
                connection.rollback();
                return false;
            }

            if (!motoristaEstaAtivo(viagem.getMotorista().getCodigo())) {
                mensagemErro = "O motorista selecionado não está com situação Ativo.";
                connection.rollback();
                return false;
            }

            if (viagemConflitante(viagem, true)) {
                mensagemErro = "Já existe outra viagem para este motorista na mesma data e horário.";
                connection.rollback();
                return false;
            }

            String sql = "UPDATE registros_viagem SET motorista_codigo=?, rota=?, data_viagem=?, hora_saida=?, hora_chegada=?, quantidade_alunos=?, observacao=?, status=? "
                    + "WHERE codigo=?";

            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, viagem.getMotorista().getCodigo());
            stmt.setString(2, viagem.getRota());
            stmt.setDate(3, viagem.getDataViagem());
            stmt.setString(4, viagem.getHoraSaida());
            stmt.setString(5, viagem.getHoraChegada());
            stmt.setInt(6, viagem.getQuantidadeAlunos());
            stmt.setString(7, viagem.getObservacao());
            stmt.setString(8, viagem.getStatus() != null ? viagem.getStatus() : "Pendente");
            stmt.setInt(9, viagem.getCodigo());

            stmt.execute();

            connection.commit();
            return true;

        } catch (SQLException ex) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                Logger.getLogger(RegistroDeViagemDAO.class.getName()).log(Level.SEVERE, null, rollbackEx);
            }

            Logger.getLogger(RegistroDeViagemDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao alterar registro de viagem: " + ex.getMessage();
            return false;

        } finally {
            try {
                connection.setAutoCommit(autoCommitAnterior);
            } catch (SQLException ex) {
                Logger.getLogger(RegistroDeViagemDAO.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    public boolean remover(RegistroDeViagem viagem) {
        String sql = "DELETE FROM registros_viagem WHERE codigo=?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, viagem.getCodigo());
            stmt.execute();
            return true;

        } catch (SQLException ex) {
            Logger.getLogger(RegistroDeViagemDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao remover registro de viagem: " + ex.getMessage();
            return false;
        }
    }

    public List<RegistroDeViagem> listar() {
        String sql = "SELECT rv.codigo, rv.rota, rv.data_viagem, rv.hora_saida, rv.hora_chegada, rv.quantidade_alunos, rv.observacao, rv.status, "
                + "m.codigo AS motorista_codigo, m.nome AS motorista_nome, m.situacao AS motorista_situacao "
                + "FROM registros_viagem rv "
                + "INNER JOIN motoristas m ON m.codigo = rv.motorista_codigo "
                + "ORDER BY rv.data_viagem DESC, rv.hora_saida DESC";

        List<RegistroDeViagem> retorno = new ArrayList<>();

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet resultado = stmt.executeQuery();

            while (resultado.next()) {
                RegistroDeViagem viagem = montarRegistroViagem(resultado);
                retorno.add(viagem);
            }

        } catch (SQLException ex) {
            Logger.getLogger(RegistroDeViagemDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao listar registros de viagem: " + ex.getMessage();
        }

        return retorno;
    }

    public List<RegistroDeViagem> listarIniciadas() {
        String sql = "SELECT rv.codigo, rv.rota, rv.data_viagem, rv.hora_saida, rv.hora_chegada, rv.quantidade_alunos, rv.observacao, rv.status, "
                + "m.codigo AS motorista_codigo, m.nome AS motorista_nome, m.situacao AS motorista_situacao "
                + "FROM registros_viagem rv "
                + "INNER JOIN motoristas m ON m.codigo = rv.motorista_codigo "
                + "WHERE rv.status = 'Iniciada' "
                + "ORDER BY rv.data_viagem DESC, rv.hora_saida DESC";

        List<RegistroDeViagem> retorno = new ArrayList<>();

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet resultado = stmt.executeQuery();

            while (resultado.next()) {
                RegistroDeViagem viagem = montarRegistroViagem(resultado);
                retorno.add(viagem);
            }

        } catch (SQLException ex) {
            Logger.getLogger(RegistroDeViagemDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao listar viagens iniciadas: " + ex.getMessage();
        }

        return retorno;
    }

    public boolean alterarStatus(RegistroDeViagem viagem) {
        String sql = "UPDATE registros_viagem SET status=? WHERE codigo=?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, viagem.getStatus());
            stmt.setInt(2, viagem.getCodigo());

            stmt.execute();
            return true;

        } catch (SQLException ex) {
            Logger.getLogger(RegistroDeViagemDAO.class.getName()).log(Level.SEVERE, null, ex);
            mensagemErro = "Erro ao alterar status de viagem: " + ex.getMessage();
            return false;
        }
    }

    private boolean motoristaExiste(int motoristaCodigo) throws SQLException {
        String sql = "SELECT codigo FROM motoristas WHERE codigo=?";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, motoristaCodigo);
        ResultSet resultado = stmt.executeQuery();
        return resultado.next();
    }

    private boolean motoristaEstaAtivo(int motoristaCodigo) throws SQLException {
        String sql = "SELECT codigo FROM motoristas WHERE codigo=? AND situacao='Ativo'";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, motoristaCodigo);
        ResultSet resultado = stmt.executeQuery();
        return resultado.next();
    }

    private boolean motoristaCnhValida(int motoristaCodigo) throws SQLException {
        String sql = "SELECT codigo FROM motoristas WHERE codigo=? AND validade_cnh >= CURRENT_DATE";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, motoristaCodigo);
        ResultSet resultado = stmt.executeQuery();
        return resultado.next();
    }

    private boolean viagemConflitante(RegistroDeViagem viagem, boolean ignorarCodigoAtual) throws SQLException {
        String sql = "SELECT codigo FROM registros_viagem "
                + "WHERE motorista_codigo=? AND data_viagem=? AND hora_saida=?";

        if (ignorarCodigoAtual) {
            sql += " AND codigo <> ?";
        }

        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, viagem.getMotorista().getCodigo());
        stmt.setDate(2, viagem.getDataViagem());
        stmt.setString(3, viagem.getHoraSaida());

        if (ignorarCodigoAtual) {
            stmt.setInt(4, viagem.getCodigo());
        }

        ResultSet resultado = stmt.executeQuery();
        return resultado.next();
    }

    private RegistroDeViagem montarRegistroViagem(ResultSet resultado) throws SQLException {
        Motorista motorista = new Motorista();
        motorista.setCodigo(resultado.getInt("motorista_codigo"));
        motorista.setNome(resultado.getString("motorista_nome"));
        motorista.setSituacao(resultado.getString("motorista_situacao"));

        RegistroDeViagem viagem = new RegistroDeViagem();
        viagem.setCodigo(resultado.getInt("codigo"));
        viagem.setMotorista(motorista);
        viagem.setRota(resultado.getString("rota"));
        viagem.setDataViagem(resultado.getDate("data_viagem"));
        viagem.setHoraSaida(resultado.getString("hora_saida"));
        viagem.setHoraChegada(resultado.getString("hora_chegada"));
        viagem.setQuantidadeAlunos(resultado.getInt("quantidade_alunos"));
        viagem.setObservacao(resultado.getString("observacao"));
        viagem.setStatus(resultado.getString("status"));

        return viagem;
    }
}
