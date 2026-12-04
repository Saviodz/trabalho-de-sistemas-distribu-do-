package javafx.blockchain;

import java.awt.Desktop;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Cliente de comunicação entre a interface JavaFX (NetBeans) e o servidor
 * blockchain Ethereum independente (servidor-blockchain).
 */
public class BlockchainServiceClient {

    public static final String BASE_URL = "http://localhost:3001";

    public static class StatusBlockchain {
        public boolean online = false;
        public String contractAddress = "-";
        public String network = "-";
        public String accountAddress = "-";
        public String accountLabel = "-";
        public String balanceEth = "0.00 ETH";
        public String roles = "-";
        public String totalMotoristas = "0";
        public String motoristasAptos = "0";
        public String totalVeiculos = "0";
        public String veiculosAptos = "0";
        public String vinculosAtivos = "0";
        public String relatorio = "";
    }

    public static class DadosMotoristaOnChain {
        public int id;
        public String nome = "";
        public String categoria = "";
        public String validadeCnh = "";
        public String validadeCurso = "";
        public int status;
        public boolean apto;
        public String situacao = "";
        public String motivo = "";
    }

    public static class ResultadoEmbarque {
        public boolean apto;
        public String resumo = "";
        public String motoristaNome = "";
        public boolean motoristaOk;
        public String motoristaDetalhe = "";
        public String veiculoModelo = "";
        public boolean veiculoOk;
        public String veiculoDetalhe = "";
        public boolean vinculoOk;
    }

    public static boolean isServidorOnline() {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("127.0.0.1", 3001), 600);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static StatusBlockchain obterStatus() throws Exception {
        StatusBlockchain st = new StatusBlockchain();
        if (!isServidorOnline()) {
            st.online = false;
            return st;
        }
        String raw = httpGet("/api/status");
        st.online = true;

        String[] parts = raw.split("---RELATORIO---", 2);
        String header = parts[0];
        if (parts.length > 1) {
            st.relatorio = parts[1].trim();
        }
        for (String line : header.split("\r?\n")) {
            int idx = line.indexOf('=');
            if (idx > 0) {
                String k = line.substring(0, idx).trim();
                String v = line.substring(idx + 1).trim();
                if ("CONTRACT_ADDRESS".equals(k)) st.contractAddress = v;
                else if ("NETWORK".equals(k)) st.network = v;
                else if ("ACCOUNT_ADDRESS".equals(k)) st.accountAddress = v;
                else if ("ACCOUNT_LABEL".equals(k)) st.accountLabel = v;
                else if ("BALANCE_ETH".equals(k)) st.balanceEth = v;
                else if ("ROLES".equals(k)) st.roles = v;
                else if ("TOTAL_MOTORISTAS".equals(k)) st.totalMotoristas = v;
                else if ("MOTORISTAS_APTOS".equals(k)) st.motoristasAptos = v;
                else if ("TOTAL_VEICULOS".equals(k)) st.totalVeiculos = v;
                else if ("VEICULOS_APTOS".equals(k)) st.veiculosAptos = v;
                else if ("VINCULOS_ATIVOS".equals(k)) st.vinculosAtivos = v;
            }
        }
        return st;
    }

    public static void abrirPonteMetaMask() throws Exception {
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(new URI(BASE_URL + "/"));
        }
    }

    public static String selecionarCarteira(String modo) throws Exception {
        Map<String, String> params = new HashMap<String, String>();
        params.put("modo", modo);
        return httpPost("/api/carteira", params);
    }

    public static String cadastrarMotorista(
            int codigoSmj,
            String nome,
            String cpf,
            String cnh,
            String categoria,
            String validadeCnh,
            String validadeCurso,
            boolean semInfracao
    ) throws Exception {
        Map<String, String> p = new HashMap<String, String>();
        p.put("codigoSmj", String.valueOf(codigoSmj));
        p.put("nome", nome);
        p.put("cpf", cpf);
        p.put("cnh", cnh);
        p.put("categoria", categoria);
        p.put("validadeCnh", validadeCnh);
        p.put("validadeCurso", validadeCurso);
        p.put("semInfracao", String.valueOf(semInfracao));
        return httpPost("/api/motorista/cadastrar", p);
    }

    public static String alterarStatusMotorista(int motoristaId, String acao, String motivo) throws Exception {
        Map<String, String> p = new HashMap<String, String>();
        p.put("motoristaId", String.valueOf(motoristaId));
        p.put("acao", acao);
        p.put("motivo", motivo);
        return httpPost("/api/motorista/status", p);
    }

    public static DadosMotoristaOnChain consultarMotorista(int id) throws Exception {
        String raw = httpGet("/api/motorista/consultar?id=" + id);
        if (raw.startsWith("ERRO")) {
            return null;
        }
        DadosMotoristaOnChain d = new DadosMotoristaOnChain();
        for (String line : raw.split("\r?\n")) {
            int idx = line.indexOf('=');
            if (idx > 0) {
                String k = line.substring(0, idx).trim();
                String v = line.substring(idx + 1).trim();
                if ("ID".equals(k)) d.id = Integer.parseInt(v);
                else if ("NOME".equals(k)) d.nome = v;
                else if ("CATEGORIA".equals(k)) d.categoria = v;
                else if ("VALIDADE_CNH".equals(k)) d.validadeCnh = v;
                else if ("VALIDADE_CURSO".equals(k)) d.validadeCurso = v;
                else if ("STATUS".equals(k)) d.status = Integer.parseInt(v);
                else if ("APTO".equals(k)) d.apto = Boolean.parseBoolean(v);
                else if ("SITUACAO".equals(k)) d.situacao = v;
                else if ("MOTIVO".equals(k)) d.motivo = v;
            }
        }
        return d;
    }

    public static ResultadoEmbarque verificarEmbarque(int motoristaId, String placa) throws Exception {
        String raw = httpGet("/api/verificar/embarque?motoristaId=" + motoristaId + "&placa=" + encode(placa));
        ResultadoEmbarque res = new ResultadoEmbarque();
        for (String line : raw.split("\r?\n")) {
            int idx = line.indexOf('=');
            if (idx > 0) {
                String k = line.substring(0, idx).trim();
                String v = line.substring(idx + 1).trim();
                if ("APTO".equals(k)) res.apto = Boolean.parseBoolean(v);
                else if ("RESUMO".equals(k)) res.resumo = v;
                else if ("MOTORISTA_NOME".equals(k)) res.motoristaNome = v;
                else if ("MOTORISTA_OK".equals(k)) res.motoristaOk = Boolean.parseBoolean(v);
                else if ("MOTORISTA_DETALHE".equals(k)) res.motoristaDetalhe = v;
                else if ("VEICULO_MODELO".equals(k)) res.veiculoModelo = v;
                else if ("VEICULO_OK".equals(k)) res.veiculoOk = Boolean.parseBoolean(v);
                else if ("VEICULO_DETALHE".equals(k)) res.veiculoDetalhe = v;
                else if ("VINCULO_OK".equals(k)) res.vinculoOk = Boolean.parseBoolean(v);
            }
        }
        return res;
    }

    public static boolean[] verificarLgpd(int motoristaId, String cpf, String cnh) throws Exception {
        String raw = httpGet("/api/verificar/lgpd?motoristaId=" + motoristaId + "&cpf=" + encode(cpf) + "&cnh=" + encode(cnh));
        boolean cpfOk = false;
        boolean cnhOk = false;
        for (String line : raw.split("\r?\n")) {
            int idx = line.indexOf('=');
            if (idx > 0) {
                String k = line.substring(0, idx).trim();
                String v = line.substring(idx + 1).trim();
                if ("CPF_VALIDO".equals(k)) cpfOk = Boolean.parseBoolean(v);
                else if ("CNH_VALIDA".equals(k)) cnhOk = Boolean.parseBoolean(v);
            }
        }
        return new boolean[]{cpfOk, cnhOk};
    }

    private static String encode(String s) throws Exception {
        return URLEncoder.encode(s == null ? "" : s, "UTF-8");
    }

    private static String httpGet(String endpoint) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(1500);
        conn.setReadTimeout(6000);

        StringBuilder sb = new StringBuilder();
        int status = conn.getResponseCode();
        java.io.InputStream stream = (status >= 200 && status < 400)
                ? conn.getInputStream()
                : conn.getErrorStream();
        if (stream != null) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    private static String httpPost(String endpoint, Map<String, String> params) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setConnectTimeout(1500);
        conn.setReadTimeout(95000);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");

        StringBuilder form = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (!first) form.append("&");
            first = false;
            form.append(encode(entry.getKey())).append("=").append(encode(entry.getValue()));
        }

        byte[] bytes = form.toString().getBytes(StandardCharsets.UTF_8);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(bytes);
        }

        StringBuilder sb = new StringBuilder();
        int status = conn.getResponseCode();
        java.io.InputStream stream = (status >= 200 && status < 400)
                ? conn.getInputStream()
                : conn.getErrorStream();
        if (stream != null) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }
}
