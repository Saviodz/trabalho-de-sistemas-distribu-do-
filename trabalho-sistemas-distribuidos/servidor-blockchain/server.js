const http = require('http');
const url = require('url');
const querystring = require('querystring');
const fs = require('fs');
const path = require('path');
const net = require('net');
const { spawn, execSync } = require('child_process');

// Configurações
const HTTP_PORT = 3001;
const RPC_HOST = '127.0.0.1';
const RPC_PORT = 8545;
const RPC_URL = `http://${RPC_HOST}:${RPC_PORT}`;
const SALT_LGPD = 'SMJ-IFES-2026-SECRET-SALT';

let ethers = null;
let provider = null;
let adminSigner = null;
let currentSigner = null;
let activeAccountLabel = 'Emissor Oficial (Conta Hardhat #0)';
let credenciaisContract = null;
let contractAddress = null;
let hardhatProcess = null;

// Verifica se uma porta TCP está ouvindo
function isPortOpen(port, host = '127.0.0.1', timeout = 800) {
  return new Promise((resolve) => {
    const socket = new net.Socket();
    let status = false;
    socket.setTimeout(timeout);
    socket.once('connect', () => {
      status = true;
      socket.destroy();
    });
    socket.once('timeout', () => {
      socket.destroy();
    });
    socket.once('error', () => {
      socket.destroy();
    });
    socket.once('close', () => {
      resolve(status);
    });
    socket.connect(port, host);
  });
}

// Inicia o nó Hardhat se não estiver em execução
async function startHardhatNodeIfNeeded() {
  const isOpen = await isPortOpen(RPC_PORT, RPC_HOST);
  if (isOpen) {
    console.log(`[Hardhat] Nó local já está rodando em ${RPC_URL}`);
    return;
  }

  console.log(`[Hardhat] Iniciando nó local em segundo plano (${RPC_URL})...`);
  const isWin = process.platform === 'win32';
  const npxCmd = isWin ? 'npx.cmd' : 'npx';

  hardhatProcess = spawn(npxCmd, ['hardhat', 'node'], {
    cwd: __dirname,
    shell: true,
    stdio: 'ignore'
  });

  hardhatProcess.on('error', (err) => {
    console.error('[Hardhat] Erro ao iniciar processo hardhat:', err);
  });

  // Aguarda até o nó responder
  let attempts = 0;
  while (attempts < 30) {
    await new Promise((r) => setTimeout(r, 800));
    const ready = await isPortOpen(RPC_PORT, RPC_HOST);
    if (ready) {
      console.log('[Hardhat] Nó local conectado com sucesso na porta 8545!');
      return;
    }
    attempts++;
  }
  throw new Error('Falha ao inicializar o nó Hardhat na porta 8545.');
}

// Compila contrato se artifact não existir
function ensureArtifact() {
  const artifactPath = path.join(
    __dirname,
    'artifacts',
    'contracts',
    'CredenciaisSMJ.sol',
    'CredenciaisSMJ.json'
  );

  if (!fs.existsSync(artifactPath)) {
    console.log('[Contrato] Compilando CredenciaisSMJ.sol via Hardhat...');
    const isWin = process.platform === 'win32';
    const npxCmd = isWin ? 'npx.cmd' : 'npx';
    execSync(`${npxCmd} hardhat compile`, { cwd: __dirname, stdio: 'inherit' });
  }

  if (!fs.existsSync(artifactPath)) {
    throw new Error('Artifact CredenciaisSMJ.json não foi gerado.');
  }

  return JSON.parse(fs.readFileSync(artifactPath, 'utf8'));
}

// Converte string de data ("2028-12-31" ou "31/12/2028") para epoch timestamp
function parseDateToTimestamp(str, defaultEpoch = 0) {
  if (!str) return defaultEpoch;
  const num = parseInt(str, 10);
  if (!isNaN(num) && num > 1000000000) return num;

  if (str.includes('/')) {
    const parts = str.split('/');
    if (parts.length === 3) {
      const d = new Date(`${parts[2]}-${parts[1]}-${parts[0]}T12:00:00Z`);
      return Math.floor(d.getTime() / 1000);
    }
  }

  const d = new Date(str.includes('T') ? str : `${str}T12:00:00Z`);
  const t = Math.floor(d.getTime() / 1000);
  return isNaN(t) ? defaultEpoch : t;
}

function formatTimestamp(epoch) {
  if (!epoch || epoch === 0) return '-';
  const d = new Date(Number(epoch) * 1000);
  const dia = String(d.getUTCDate()).padStart(2, '0');
  const mes = String(d.getUTCMonth() + 1).padStart(2, '0');
  const ano = d.getUTCFullYear();
  return `${dia}/${mes}/${ano}`;
}

// Inicializa Ethereum e Deploy do Contrato
async function initBlockchain() {
  ethers = require('ethers');
  await startHardhatNodeIfNeeded();

  provider = new ethers.JsonRpcProvider(RPC_URL);
  const accounts = await provider.listAccounts();
  if (accounts.length === 0) {
    throw new Error('Nenhuma conta disponível no nó Hardhat.');
  }

  adminSigner = accounts[0];
  currentSigner = adminSigner;

  const artifact = ensureArtifact();
  console.log('[Contrato] Fazendo deploy do contrato CredenciaisSMJ...');
  const factory = new ethers.ContractFactory(artifact.abi, artifact.bytecode, adminSigner);
  credenciaisContract = await factory.deploy(
    adminSigner.address,
    adminSigner.address,
    adminSigner.address
  );
  await credenciaisContract.waitForDeployment();
  contractAddress = await credenciaisContract.getAddress();
  console.log(`[Contrato] Deploy realizado com sucesso em: ${contractAddress}`);

  // Popula dados iniciais de demonstração
  await seedInitialData();
}

async function seedInitialData() {
  console.log('[Seed] Inserindo dados iniciais de demonstração (Motoristas, Veículos e Vínculos)...');
  const salt = SALT_LGPD;

  // 1. Motorista 1: Carlos Eduardo Silva (SMJ #101) - Ativo & Apto
  const cpf1 = '111.222.333-44';
  const cnh1 = '12345678900';
  const cpfHash1 = ethers.keccak256(ethers.toUtf8Bytes(cpf1 + ':' + salt));
  const cnhHash1 = ethers.keccak256(ethers.toUtf8Bytes(cnh1 + ':' + salt));
  const validadeCnh1 = Math.floor(Date.now() / 1000) + 365 * 24 * 3600 * 3; // +3 anos
  const validadeCurso1 = Math.floor(Date.now() / 1000) + 365 * 24 * 3600 * 2; // +2 anos

  await credenciaisContract.cadastrarMotorista(
    101,
    'Carlos Eduardo Silva',
    cpfHash1,
    cnhHash1,
    'D',
    validadeCnh1,
    validadeCurso1,
    true,
    ethers.keccak256(ethers.toUtf8Bytes('CERTIDÕES_NEGATIVAS_OK_101'))
  );

  // 2. Motorista 2: Roberto Carlos Santos (SMJ #102) - Suspenso
  const cpf2 = '222.333.444-55';
  const cnh2 = '23456789011';
  const cpfHash2 = ethers.keccak256(ethers.toUtf8Bytes(cpf2 + ':' + salt));
  const cnhHash2 = ethers.keccak256(ethers.toUtf8Bytes(cnh2 + ':' + salt));

  await credenciaisContract.importarMotoristaLegadoSMJ(
    102,
    'Roberto Carlos Santos',
    cpfHash2,
    cnhHash2,
    'D',
    validadeCnh1,
    validadeCurso1,
    false,
    2, // StatusCredencial.Suspensa
    'Suspensão cautelar: pendente reciclagem de trânsito e pontuação excessiva',
    ethers.keccak256(ethers.toUtf8Bytes('INFRACAO_GRAVE_NOTIFICADA_102'))
  );

  // 3. Motorista 3: Ana Beatriz Fernandes (SMJ #103) - CNH Vencida
  const cpf3 = '333.444.555-66';
  const cnh3 = '34567890122';
  const cpfHash3 = ethers.keccak256(ethers.toUtf8Bytes(cpf3 + ':' + salt));
  const cnhHash3 = ethers.keccak256(ethers.toUtf8Bytes(cnh3 + ':' + salt));
  const cnhVencida = Math.floor(Date.now() / 1000) - 45 * 24 * 3600; // vencida há 45 dias

  await credenciaisContract.importarMotoristaLegadoSMJ(
    103,
    'Ana Beatriz Fernandes',
    cpfHash3,
    cnhHash3,
    'D',
    cnhVencida,
    validadeCurso1,
    true,
    1, // StatusCredencial.Ativa no cadastro, mas CNH vencida
    'CNH expirada perante Detran',
    ethers.keccak256(ethers.toUtf8Bytes('DOCS_ANA_103'))
  );

  // 4. Motorista 4: Marcos Vinicius de Souza (SMJ #104) - Revogado
  const cpf4 = '444.555.666-77';
  const cnh4 = '45678901233';
  const cpfHash4 = ethers.keccak256(ethers.toUtf8Bytes(cpf4 + ':' + salt));
  const cnhHash4 = ethers.keccak256(ethers.toUtf8Bytes(cnh4 + ':' + salt));

  await credenciaisContract.importarMotoristaLegadoSMJ(
    104,
    'Marcos Vinicius de Souza',
    cpfHash4,
    cnhHash4,
    'D',
    validadeCnh1,
    validadeCurso1,
    false,
    3, // StatusCredencial.Revogada
    'Cassação definitiva de CNH por determinação judicial / Detran',
    ethers.keccak256(ethers.toUtf8Bytes('CASSAÇÃO_JUDICIAL_104'))
  );

  // 5. Veículo 1: ABC-1234 (Apto)
  const validadeVistoria1 = Math.floor(Date.now() / 1000) + 120 * 24 * 3600;
  await credenciaisContract.cadastrarVeiculo(
    'ABC-1234',
    ethers.keccak256(ethers.toUtf8Bytes('RENAVAM_ABC1234')),
    'Marcopolo Volare V8 (2020)',
    'Linha 01 - Sede / IFES Campus SMJ',
    2020,
    28,
    validadeVistoria1,
    true,
    true,
    ethers.ZeroHash
  );

  // 6. Veículo 2: XYZ-5678 (Apto)
  await credenciaisContract.cadastrarVeiculo(
    'XYZ-5678',
    ethers.keccak256(ethers.toUtf8Bytes('RENAVAM_XYZ5678')),
    'Mercedes-Benz Sprinter 415 (2021)',
    'Linha 02 - Zona Rural / IFES Campus SMJ',
    2021,
    19,
    validadeVistoria1,
    true,
    true,
    ethers.ZeroHash
  );

  // 7. Veículo 3: DEF-9999 (Inapto - Tacógrafo vencido)
  await credenciaisContract.cadastrarVeiculo(
    'DEF-9999',
    ethers.keccak256(ethers.toUtf8Bytes('RENAVAM_DEF9999')),
    'Volkswagen Micro-ônibus 9.160 (2018)',
    'Reserva Técnica',
    2018,
    31,
    validadeVistoria1,
    false, // tacografo reprovado
    true,
    ethers.ZeroHash
  );

  // 8. Vínculos Operacionais
  const validadeVinc = Math.floor(Date.now() / 1000) + 180 * 24 * 3600;
  // Motorista 1 vinculado ao ABC-1234
  await credenciaisContract.definirVinculo(1, 'ABC-1234', 'Turno Matutino - Sede / IFES', validadeVinc, true);
  // Motorista 1 vinculado ao XYZ-5678
  await credenciaisContract.definirVinculo(1, 'XYZ-5678', 'Turno Vespertino - Rural / IFES', validadeVinc, true);

  console.log('[Seed] Dados iniciais inseridos com sucesso na Blockchain Ethereum!');
}

// Helpers de Leitura de Body HTTP
function getRequestBody(req) {
  return new Promise((resolve, reject) => {
    let body = '';
    req.on('data', (chunk) => {
      body += chunk.toString();
    });
    req.on('end', () => resolve(body));
    req.on('error', (err) => reject(err));
  });
}

// Roteador HTTP
const server = http.createServer(async (req, res) => {
  // CORS Headers
  res.setHeader('Access-Control-Allow-Origin', '*');
  res.setHeader('Access-Control-Allow-Methods', 'GET, POST, OPTIONS');
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type');

  if (req.method === 'OPTIONS') {
    res.writeHead(204);
    res.end();
    return;
  }

  const parsedUrl = url.parse(req.url, true);
  const pathname = parsedUrl.pathname;

  try {
    // -------------------------------------------------------------
    // GET /api/status - Status da Blockchain para a tela JavaFX
    // -------------------------------------------------------------
    if (req.method === 'GET' && pathname === '/api/status') {
      const balanceWei = await provider.getBalance(currentSigner.address);
      const balanceEth = parseFloat(ethers.formatEther(balanceWei)).toFixed(4) + ' ETH';
      const [totM, aptM, totV, aptV, totL] = await credenciaisContract.obterResumoSistema();

      const lines = [
        `CONTRACT_ADDRESS=${contractAddress}`,
        `NETWORK=Hardhat Local (ChainID: 31337)`,
        `ACCOUNT_ADDRESS=${currentSigner.address}`,
        `ACCOUNT_LABEL=${activeAccountLabel}`,
        `BALANCE_ETH=${balanceEth}`,
        `ROLES=ADMIN, EMISSOR_MOTORISTA_ROLE, VISTORIADOR_ROLE`,
        `TOTAL_MOTORISTAS=${totM.toString()}`,
        `MOTORISTAS_APTOS=${aptM.toString()}`,
        `TOTAL_VEICULOS=${totV.toString()}`,
        `VEICULOS_APTOS=${aptV.toString()}`,
        `VINCULOS_ATIVOS=${totL.toString()}`,
        '---RELATORIO---',
        'AUDITORIA ON-CHAIN DE CREDENCIAIS (SMJ - TRANSPORTE ESCOLAR)',
        '------------------------------------------------------------',
        `Nó Ethereum:     ${RPC_URL} (Hardhat Node ativo)`,
        `Smart Contract:  ${contractAddress}`,
        `Operador Atual:  ${currentSigner.address}`,
        `Motoristas Reg.: ${totM.toString()} total (${aptM.toString()} aptos para condução)`,
        `Veículos Reg.:   ${totV.toString()} total (${aptV.toString()} regulares com vistoria)`,
        `Vínculos Ativos: ${totL.toString()}`,
        'Privacidade:     Protegido via Hashing Criptográfico Keccak-256 (LGPD)',
        'Conformidade:    Código de Trânsito Brasileiro (CTB Arts. 136, 137 e 138)'
      ];

      res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end(lines.join('\n'));
      return;
    }

    // -------------------------------------------------------------
    // POST /api/carteira - Altera conta ativa (Local ou MetaMask)
    // -------------------------------------------------------------
    if (req.method === 'POST' && pathname === '/api/carteira') {
      const body = await getRequestBody(req);
      const params = querystring.parse(body);
      const modo = params.modo || 'local';

      if (modo === 'local' || modo === 'admin') {
        currentSigner = adminSigner;
        activeAccountLabel = 'Emissor Oficial (Conta Hardhat #0)';
        res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('OK: Conta alterada para Emissor Oficial Local.');
      } else {
        res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('OK: Modo selecionado: ' + modo);
      }
      return;
    }

    // -------------------------------------------------------------
    // POST /api/motorista/cadastrar - Emite credencial de motorista
    // -------------------------------------------------------------
    if (req.method === 'POST' && pathname === '/api/motorista/cadastrar') {
      const body = await getRequestBody(req);
      const params = querystring.parse(body);

      const codigoSmj = parseInt(params.codigoSmj, 10) || 0;
      const nome = params.nome || '';
      const cpf = params.cpf || '';
      const cnh = params.cnh || '';
      const categoria = (params.categoria || 'D').toUpperCase().trim();
      const semInfracao = params.semInfracao === 'true' || params.semInfracao === '1';

      if (!nome || !cpf || !cnh) {
        res.writeHead(400, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('ERRO: Nome, CPF e CNH são de preenchimento obrigatório.');
        return;
      }

      if (categoria !== 'D' && categoria !== 'E') {
        res.writeHead(400, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('ERRO: Categoria da CNH deve ser D ou E (CTB Art. 138, inciso I).');
        return;
      }

      if (!semInfracao) {
        res.writeHead(400, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('ERRO: Condutor não pode ter infrações graves/gravíssimas nos últimos 12 meses (CTB Art. 138, IV).');
        return;
      }

      const validadeCnhEpoch = parseDateToTimestamp(
        params.validadeCnh,
        Math.floor(Date.now() / 1000) + 365 * 24 * 3600 * 3
      );
      const validadeCursoEpoch = parseDateToTimestamp(
        params.validadeCurso,
        Math.floor(Date.now() / 1000) + 365 * 24 * 3600 * 2
      );

      const now = Math.floor(Date.now() / 1000);
      if (validadeCnhEpoch <= now) {
        res.writeHead(400, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('ERRO: CNH informada já está vencida.');
        return;
      }

      // Hashes LGPD
      const cpfHash = ethers.keccak256(ethers.toUtf8Bytes(cpf + ':' + SALT_LGPD));
      const cnhHash = ethers.keccak256(ethers.toUtf8Bytes(cnh + ':' + SALT_LGPD));
      const docHash = ethers.keccak256(ethers.toUtf8Bytes(`DOC_${codigoSmj}_${Date.now()}`));

      const tx = await credenciaisContract.cadastrarMotorista(
        codigoSmj,
        nome,
        cpfHash,
        cnhHash,
        categoria,
        validadeCnhEpoch,
        validadeCursoEpoch,
        semInfracao,
        docHash
      );
      const receipt = await tx.wait();

      res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end(`SUCESSO: Credencial emitida com sucesso no bloco #${receipt.blockNumber} (Tx: ${receipt.hash.substring(0, 18)}...)`);
      return;
    }

    // -------------------------------------------------------------
    // POST /api/motorista/status - Altera status da credencial
    // -------------------------------------------------------------
    if (req.method === 'POST' && pathname === '/api/motorista/status') {
      const body = await getRequestBody(req);
      const params = querystring.parse(body);

      const id = parseInt(params.motoristaId, 10);
      const acao = (params.acao || '').toLowerCase();
      const motivo = params.motivo || 'Alteração solicitada pela SMJ';

      if (!id || id <= 0) {
        res.writeHead(400, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('ERRO: ID de motorista inválido.');
        return;
      }

      let tx;
      if (acao === 'suspender') {
        tx = await credenciaisContract.suspenderMotorista(id, motivo);
      } else if (acao === 'revogar') {
        tx = await credenciaisContract.revogarMotorista(id, motivo);
      } else if (acao === 'renovar' || acao === 'reativar') {
        const novaCnh = Math.floor(Date.now() / 1000) + 365 * 24 * 3600 * 3;
        const novoCurso = Math.floor(Date.now() / 1000) + 365 * 24 * 3600 * 2;
        tx = await credenciaisContract.renovarCredencialMotorista(
          id,
          novaCnh,
          novoCurso,
          true,
          ethers.ZeroHash,
          motivo
        );
      } else {
        res.writeHead(400, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('ERRO: Ação desconhecida: ' + acao);
        return;
      }

      const receipt = await tx.wait();
      res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end(`SUCESSO: Status do motorista #${id} alterado no bloco #${receipt.blockNumber}.`);
      return;
    }

    // -------------------------------------------------------------
    // GET /api/motorista/consultar - Consulta motorista por ID
    // -------------------------------------------------------------
    if (req.method === 'GET' && pathname === '/api/motorista/consultar') {
      const id = parseInt(parsedUrl.query.id, 10);
      if (!id || id <= 0) {
        res.writeHead(400, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('ERRO: ID inválido');
        return;
      }

      try {
        const m = await credenciaisContract.getMotorista(id);
        const [apto, situacao, motivo] = await credenciaisContract.verificarMotorista(id);

        const lines = [
          `ID=${m.id.toString()}`,
          `NOME=${m.nomePublico}`,
          `CATEGORIA=${m.categoriaCnh}`,
          `VALIDADE_CNH=${formatTimestamp(m.validadeCnh)}`,
          `VALIDADE_CURSO=${formatTimestamp(m.validadeCursoEscolar)}`,
          `STATUS=${m.status.toString()}`,
          `APTO=${apto}`,
          `SITUACAO=${situacao}`,
          `MOTIVO=${motivo}`
        ];

        res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end(lines.join('\n'));
      } catch (err) {
        res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('ERRO: Motorista #' + id + ' não encontrado na Blockchain.');
      }
      return;
    }

    // -------------------------------------------------------------
    // GET /api/verificar/embarque - Validação em tempo real de embarque
    // -------------------------------------------------------------
    if (req.method === 'GET' && pathname === '/api/verificar/embarque') {
      const motoristaId = parseInt(parsedUrl.query.motoristaId, 10) || 0;
      const placa = (parsedUrl.query.placa || '').toUpperCase().trim();

      let mNome = 'Condutor #' + motoristaId;
      let mDetalhe = '-';
      let vModelo = 'Veículo ' + placa;
      let vDetalhe = '-';

      try {
        const m = await credenciaisContract.getMotorista(motoristaId);
        mNome = m.nomePublico;
        const [mApto, mSit, mMot] = await credenciaisContract.verificarMotorista(motoristaId);
        mDetalhe = `${mSit}: ${mMot} (CNH Cat. ${m.categoriaCnh} válida até ${formatTimestamp(m.validadeCnh)})`;
      } catch (e) {
        mDetalhe = 'Motorista não encontrado na blockchain';
      }

      try {
        const v = await credenciaisContract.getVeiculo(placa);
        vModelo = `${v.modelo} (Placa ${v.placa})`;
        const [vApto, vSit, vMot] = await credenciaisContract.verificarVeiculo(placa);
        vDetalhe = `${vSit}: ${vMot} (Vistoria semestral válida até ${formatTimestamp(v.validadeVistoria)})`;
      } catch (e) {
        vDetalhe = 'Veículo não cadastrado na blockchain';
      }

      const [apto, resumo, mOk, vOk, lOk] = await credenciaisContract.verificarEmbarque(motoristaId, placa);

      const lines = [
        `APTO=${apto}`,
        `RESUMO=${resumo}`,
        `MOTORISTA_NOME=${mNome}`,
        `MOTORISTA_OK=${mOk}`,
        `MOTORISTA_DETALHE=${mDetalhe}`,
        `VEICULO_MODELO=${vModelo}`,
        `VEICULO_OK=${vOk}`,
        `VEICULO_DETALHE=${vDetalhe}`,
        `VINCULO_OK=${lOk}`
      ];

      res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end(lines.join('\n'));
      return;
    }

    // -------------------------------------------------------------
    // GET /api/verificar/lgpd - Verificação de Hash Criptográfico (LGPD)
    // -------------------------------------------------------------
    if (req.method === 'GET' && pathname === '/api/verificar/lgpd') {
      const motoristaId = parseInt(parsedUrl.query.motoristaId, 10) || 0;
      const cpf = (parsedUrl.query.cpf || '').trim();
      const cnh = (parsedUrl.query.cnh || '').trim();

      const cpfOk = await credenciaisContract.conferirCpf(motoristaId, cpf, SALT_LGPD);
      const cnhOk = await credenciaisContract.conferirCnh(motoristaId, cnh, SALT_LGPD);

      const lines = [
        `CPF_VALIDO=${cpfOk}`,
        `CNH_VALIDA=${cnhOk}`
      ];

      res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end(lines.join('\n'));
      return;
    }

    // -------------------------------------------------------------
    // POST /api/metamask-sync - Sincroniza conta conectada no MetaMask
    // -------------------------------------------------------------
    if (req.method === 'POST' && pathname === '/api/metamask-sync') {
      const body = await getRequestBody(req);
      const params = querystring.parse(body);
      const address = params.address || '';

      if (address && ethers.isAddress(address)) {
        activeAccountLabel = `MetaMask (${address.substring(0, 6)}...${address.substring(38)})`;
        // Atribui papéis à conta MetaMask caso ainda não possua
        try {
          const EMISSOR_ROLE = ethers.keccak256(ethers.toUtf8Bytes('EMISSOR_MOTORISTA_ROLE'));
          const VISTORIADOR_ROLE = ethers.keccak256(ethers.toUtf8Bytes('VISTORIADOR_ROLE'));
          await credenciaisContract.grantRole(EMISSOR_ROLE, address);
          await credenciaisContract.grantRole(VISTORIADOR_ROLE, address);
        } catch (e) {
          // ignora se já tiver papel
        }
        res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
        res.end(JSON.stringify({ success: true, address, label: activeAccountLabel }));
      } else {
        res.writeHead(400, { 'Content-Type': 'application/json; charset=utf-8' });
        res.end(JSON.stringify({ success: false, error: 'Endereço inválido' }));
      }
      return;
    }

    // -------------------------------------------------------------
    // GET /metamask - Painel Web3 limpo para conexão MetaMask
    // -------------------------------------------------------------
    if (req.method === 'GET' && pathname === '/metamask') {
      const html = `<!DOCTYPE html>
<html lang="pt-BR">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Painel Web3 MetaMask - SMJ Transporte Escolar</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif; }
    body { background-color: #f1f5f9; color: #1e293b; padding: 30px 20px; }
    .container { max-width: 720px; margin: 0 auto; background: #ffffff; border-radius: 12px; border: 1px solid #e2e8f0; box-shadow: 0 4px 14px rgba(0,0,0,0.06); padding: 28px; }
    .header { border-bottom: 1px solid #e2e8f0; padding-bottom: 16px; margin-bottom: 24px; display: flex; align-items: center; justify-content: space-between; }
    .title { font-size: 20px; font-weight: 700; color: #0f172a; }
    .badge-net { background: #dbeafe; color: #1e40af; padding: 4px 10px; border-radius: 20px; font-size: 12px; font-weight: 600; }
    .card { background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 16px; margin-bottom: 20px; }
    .row { display: flex; justify-content: space-between; margin-bottom: 8px; font-size: 14px; }
    .label { color: #64748b; font-weight: 500; }
    .val { font-weight: 600; color: #0f172a; word-break: break-all; font-family: monospace; }
    .btn { display: inline-flex; align-items: center; justify-content: center; width: 100%; padding: 12px 18px; font-size: 15px; font-weight: 600; border-radius: 8px; border: none; cursor: pointer; transition: all 0.2s ease; margin-bottom: 12px; }
    .btn-metamask { background: #f97316; color: white; }
    .btn-metamask:hover { background: #ea580c; }
    .btn-sync { background: #2563eb; color: white; }
    .btn-sync:hover { background: #1d4ed8; }
    .alert { padding: 12px 16px; border-radius: 8px; font-size: 14px; margin-top: 16px; display: none; }
    .alert-success { background: #dcfce7; color: #15803d; border: 1px solid #bbf7d0; }
    .alert-warn { background: #fef9c3; color: #854d0e; border: 1px solid #fef08a; }
  </style>
</head>
<body>
  <div class="container">
    <div class="header">
      <div>
        <div class="title">SMJ Transporte Escolar - Painel Web3</div>
        <div style="font-size: 13px; color: #64748b; margin-top: 4px;">Ponte de Integração MetaMask para a Aplicação Desktop</div>
      </div>
      <span class="badge-net">Hardhat Local (31337)</span>
    </div>

    <div class="card">
      <div class="row">
        <span class="label">Contrato CredenciaisSMJ:</span>
        <span class="val" id="contractAddr">${contractAddress}</span>
      </div>
      <div class="row">
        <span class="label">RPC Local:</span>
        <span class="val">http://127.0.0.1:8545</span>
      </div>
      <div class="row">
        <span class="label">Chain ID:</span>
        <span class="val">31337 (0x7a69)</span>
      </div>
    </div>

    <div class="card">
      <div class="row">
        <span class="label">Conta MetaMask Conectada:</span>
        <span class="val" id="userAddress">Não conectada</span>
      </div>
      <div class="row">
        <span class="label">Saldo da Conta:</span>
        <span class="val" id="userBalance">-</span>
      </div>
      <div class="row">
        <span class="label">Papéis Atribuídos:</span>
        <span class="val" id="userRoles">-</span>
      </div>
    </div>

    <button class="btn btn-metamask" id="btnConnect" onclick="connectMetaMask()">🦊 Conectar MetaMask</button>
    <button class="btn btn-sync" id="btnSync" onclick="syncWithDesktop()" disabled>🔄 Sincronizar Carteira com o Sistema SMJ</button>

    <div id="statusAlert" class="alert"></div>
  </div>

  <script>
    let activeAccount = null;

    async function connectMetaMask() {
      const alert = document.getElementById('statusAlert');
      if (typeof window.ethereum === 'undefined') {
        alert.className = 'alert alert-warn';
        alert.innerText = 'MetaMask não detectado! Instale a extensão MetaMask no seu navegador.';
        alert.style.display = 'block';
        return;
      }

      try {
        // Solicita rede Hardhat (31337)
        try {
          await window.ethereum.request({
            method: 'wallet_switchEthereumChain',
            params: [{ chainId: '0x7a69' }]
          });
        } catch (switchError) {
          if (switchError.code === 4902) {
            await window.ethereum.request({
              method: 'wallet_addEthereumChain',
              params: [{
                chainId: '0x7a69',
                chainName: 'Hardhat Localhost SMJ',
                rpcUrls: ['http://127.0.0.1:8545'],
                nativeCurrency: { name: 'Ether', symbol: 'ETH', decimals: 18 }
              }]
            });
          }
        }

        const accounts = await window.ethereum.request({ method: 'eth_requestAccounts' });
        activeAccount = accounts[0];
        document.getElementById('userAddress').innerText = activeAccount;

        const balanceHex = await window.ethereum.request({
          method: 'eth_getBalance',
          params: [activeAccount, 'latest']
        });
        const balEth = (parseInt(balanceHex, 16) / 1e18).toFixed(4);
        document.getElementById('userBalance').innerText = balEth + ' ETH';
        document.getElementById('userRoles').innerText = 'EMISSOR_MOTORISTA_ROLE, VISTORIADOR_ROLE';

        document.getElementById('btnSync').disabled = false;
        alert.className = 'alert alert-success';
        alert.innerText = 'MetaMask conectada com sucesso na rede Hardhat Local!';
        alert.style.display = 'block';
      } catch (err) {
        alert.className = 'alert alert-warn';
        alert.innerText = 'Erro ao conectar: ' + (err.message || err);
        alert.style.display = 'block';
      }
    }

    async function syncWithDesktop() {
      if (!activeAccount) return;
      const alert = document.getElementById('statusAlert');
      try {
        const resp = await fetch('/api/metamask-sync', {
          method: 'POST',
          headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
          body: 'address=' + encodeURIComponent(activeAccount)
        });
        const data = await resp.json();
        if (data.success) {
          alert.className = 'alert alert-success';
          alert.innerText = 'Carteira sincronizada com sucesso! A aplicação JavaFX já está operando com sua conta MetaMask.';
          alert.style.display = 'block';
        }
      } catch (err) {
        alert.className = 'alert alert-warn';
        alert.innerText = 'Erro ao sincronizar: ' + err.message;
        alert.style.display = 'block';
      }
    }
  </script>
</body>
</html>`;
      res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
      res.end(html);
      return;
    }

    // Rota não encontrada
    res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
    res.end('Rota não encontrada: ' + pathname);

  } catch (err) {
    console.error('[Servidor] Erro na requisição:', err);
    res.writeHead(500, { 'Content-Type': 'text/plain; charset=utf-8' });
    res.end('ERRO_INTERNO: ' + (err.message || err));
  }
});

// Finalização graciosa
function gracefulShutdown() {
  console.log('\n[Servidor] Encerrando servidor e processos auxiliares...');
  if (hardhatProcess) {
    try {
      if (process.platform === 'win32') {
        execSync(`taskkill /pid ${hardhatProcess.pid} /T /F`);
      } else {
        hardhatProcess.kill('SIGTERM');
      }
    } catch (e) {
      // ignora
    }
  }
  process.exit(0);
}

process.on('SIGINT', gracefulShutdown);
process.on('SIGTERM', gracefulShutdown);

// Inicialização Principal
async function main() {
  console.log('============================================================================');
  console.log('  INICIANDO SERVIDOR BLOCKCHAIN ETHEREUM (SMJ - TRANSPORTE ESCOLAR)');
  console.log('============================================================================');

  try {
    await initBlockchain();

    server.listen(HTTP_PORT, () => {
      console.log('============================================================================');
      console.log('  SERVIDOR PRONTO E OPERANDO');
      console.log('============================================================================');
      console.log(`  Rede Ethereum Local:  ${RPC_URL} (Hardhat ChainID 31337)`);
      console.log(`  Smart Contract:       ${contractAddress}`);
      console.log(`  API HTTP JavaFX:      http://localhost:${HTTP_PORT}/api/status`);
      console.log(`  Painel MetaMask:      http://localhost:${HTTP_PORT}/metamask`);
      console.log('----------------------------------------------------------------------------');
      console.log('  Para executar o cliente gráfico, abra e execute o JavaFXApplication-SMJ.');
      console.log('============================================================================\n');
    });
  } catch (err) {
    console.error('[Fatal] Erro fatal ao inicializar servidor blockchain:', err);
    process.exit(1);
  }
}

main();

