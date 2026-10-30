import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Paths;

public class SetupDB {
    public static void main(String[] args) {
        try {
            System.out.println("Tentando conectar no PostgreSQL...");
            Class.forName("org.postgresql.Driver");
            Connection conn = DriverManager.getConnection("jdbc:postgresql://localhost:5432/SMJ-POO", "postgres", "1234");
            
            System.out.println("Conexão estabelecida! Lendo script-banco.sql...");
            String script = new String(Files.readAllBytes(Paths.get("src/javafx/model/database/script-banco.sql")));
            
            System.out.println("Apagando tabelas antigas se existirem...");
            Statement stmt = conn.createStatement();
            stmt.execute("DROP TABLE IF EXISTS registros_acesso CASCADE;");
            stmt.execute("DROP TABLE IF EXISTS registros_viagem CASCADE;");
            stmt.execute("DROP TABLE IF EXISTS motoristas CASCADE;");
            stmt.execute("DROP TABLE IF EXISTS alunos CASCADE;");
            
            System.out.println("Criando novas tabelas e inserindo dados...");
            stmt.execute(script);
            
            stmt.close();
            conn.close();
            System.out.println("Banco de dados recriado com sucesso!");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
