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
let allAccounts = [];
let adminSigner = null;
let currentSigner = null;
let activeAccountLabel = 'Emissor Oficial (Conta Hardhat #0)';
let walletMode = 'LOCAL';
let metamaskConnectedAddress = null;
let pendingTx = null;
let pendingTxSeq = 1;
let credenciaisContract = null;
let contractAddress = null;
let contractAbi = null;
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

  allAccounts = accounts;
  adminSigner = accounts[0];
  currentSigner = adminSigner;

  const emissorAddr = accounts[1] ? accounts[1].address : adminSigner.address;
  const vistoriadorAddr = accounts[2] ? accounts[2].address : adminSigner.address;

  const artifact = ensureArtifact();
  contractAbi = artifact.abi;
  console.log('[Contrato] Fazendo deploy do contrato CredenciaisSMJ...');
  const factory = new ethers.ContractFactory(artifact.abi, artifact.bytecode, adminSigner);
  credenciaisContract = await factory.deploy(
    adminSigner.address,
    emissorAddr,
    vistoriadorAddr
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

// Helper: Envia transação para assinatura real no MetaMask (ponte navegador <-> JavaFX)
function requestMetaMaskSignature(method, args, description) {
  return new Promise((resolve, reject) => {
    if (!metamaskConnectedAddress) {
      reject(new Error('Carteira MetaMask não conectada. Clique em "🦊 Conectar MetaMask" e conecte no navegador.'));
      return;
    }
    if (pendingTx) {
      reject(new Error('Já existe uma transação aguardando assinatura no MetaMask.'));
      return;
    }

    const id = pendingTxSeq++;
    const timeout = setTimeout(() => {
      if (pendingTx && pendingTx.id === id) {
        pendingTx = null;
        reject(new Error('Tempo esgotado (90s) aguardando confirmação no popup do MetaMask.'));
      }
    }, 90000);

    pendingTx = {
      id,
      method,
      args,
      description,
      claimed: false,
      resolve: (data) => {
        clearTimeout(timeout);
        pendingTx = null;
        resolve(data);
      },
      reject: (err) => {
        clearTimeout(timeout);
        pendingTx = null;
        reject(err);
      }
    };
  });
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

      if (modo === 'local' || modo === 'admin' || modo === 'CONTA_0_ADMIN') {
        walletMode = 'LOCAL';
        currentSigner = allAccounts[0] || adminSigner;
        credenciaisContract = credenciaisContract.connect(currentSigner);
        activeAccountLabel = 'Emissor Oficial (Conta Hardhat #0)';
        res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('OK: Conta alterada para Admin (Hardhat #0).');
      } else if (modo === 'CONTA_1_DETRAN' && allAccounts[1]) {
        walletMode = 'LOCAL';
        currentSigner = allAccounts[1];
        credenciaisContract = credenciaisContract.connect(currentSigner);
        activeAccountLabel = 'DETRAN Emissor (Conta Hardhat #1)';
        res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('OK: Conta alterada para DETRAN (Hardhat #1).');
      } else if (modo === 'CONTA_2_VISTORIADOR' && allAccounts[2]) {
        walletMode = 'LOCAL';
        currentSigner = allAccounts[2];
        credenciaisContract = credenciaisContract.connect(currentSigner);
        activeAccountLabel = 'Vistoriador INMETRO (Conta Hardhat #2)';
        res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('OK: Conta alterada para Vistoriador (Hardhat #2).');
      } else if (modo === 'CONTA_3_CIDADAO' && allAccounts[3]) {
        walletMode = 'LOCAL';
        currentSigner = allAccounts[3];
        credenciaisContract = credenciaisContract.connect(currentSigner);
        activeAccountLabel = 'Cidadão Sem Papel (Conta Hardhat #3)';
        res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('OK: Conta alterada para Cidadão sem permissão (Hardhat #3).');
      } else if (modo === 'METAMASK') {
        walletMode = 'METAMASK';
        activeAccountLabel = metamaskConnectedAddress
          ? `MetaMask (${metamaskConnectedAddress.substring(0, 6)}...${metamaskConnectedAddress.substring(38)})`
          : 'MetaMask (Aguardando conexão no navegador)';
        res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('OK: Modo MetaMask ativado. Transações do JavaFX serão assinadas na extensão MetaMask.');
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

      if (walletMode === 'METAMASK') {
        try {
          const mmRes = await requestMetaMaskSignature(
            'cadastrarMotorista',
            [codigoSmj, nome, cpfHash, cnhHash, categoria, validadeCnhEpoch, validadeCursoEpoch, semInfracao, docHash],
            `Cadastrar Motorista "${nome}" (Cat. ${categoria})`
          );
          res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
          res.end(`SUCESSO: Assinado via MetaMask (${mmRes.from.substring(0, 10)}...) no bloco #${mmRes.blockNumber} (Tx: ${mmRes.txHash.substring(0, 18)}...)`);
        } catch (mmErr) {
          res.writeHead(400, { 'Content-Type': 'text/plain; charset=utf-8' });
          res.end('ERRO MetaMask: ' + (mmErr.message || mmErr));
        }
        return;
      }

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

      if (walletMode === 'METAMASK') {
        try {
          let mmRes;
          if (acao === 'suspender') {
            mmRes = await requestMetaMaskSignature('suspenderMotorista', [id, motivo], `Suspender Motorista #${id}`);
          } else if (acao === 'revogar') {
            mmRes = await requestMetaMaskSignature('revogarMotorista', [id, motivo], `Revogar Motorista #${id}`);
          } else if (acao === 'renovar' || acao === 'reativar') {
            const novaCnh = Math.floor(Date.now() / 1000) + 365 * 24 * 3600 * 3;
            const novoCurso = Math.floor(Date.now() / 1000) + 365 * 24 * 3600 * 2;
            mmRes = await requestMetaMaskSignature(
              'renovarCredencialMotorista',
              [id, novaCnh, novoCurso, true, ethers.ZeroHash, motivo],
              `Renovar Credencial Motorista #${id}`
            );
          } else {
            res.writeHead(400, { 'Content-Type': 'text/plain; charset=utf-8' });
            res.end('ERRO: Ação desconhecida: ' + acao);
            return;
          }
          res.writeHead(200, { 'Content-Type': 'text/plain; charset=utf-8' });
          res.end(`SUCESSO: Status #${id} assinado via MetaMask no bloco #${mmRes.blockNumber} (Tx: ${mmRes.txHash.substring(0, 18)}...)`);
        } catch (mmErr) {
          res.writeHead(400, { 'Content-Type': 'text/plain; charset=utf-8' });
          res.end('ERRO MetaMask: ' + (mmErr.message || mmErr));
        }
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
    // GET /api/config - Configuração do contrato para Frontend Web3
    // -------------------------------------------------------------
    if (req.method === 'GET' && pathname === '/api/config') {
      res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
      res.end(JSON.stringify({
        contractAddress,
        abi: contractAbi,
        rpcUrl: RPC_URL,
        chainId: 31337,
        chainIdHex: '0x7a69',
        saltLgpd: SALT_LGPD
      }));
      return;
    }

    // -------------------------------------------------------------
    // POST /api/metamask-sync - Concede papéis e ETH de teste à conta MetaMask
    // -------------------------------------------------------------
    if (req.method === 'POST' && pathname === '/api/metamask-sync') {
      const body = await getRequestBody(req);
      let address = '';
      try {
        const json = JSON.parse(body);
        address = json.address || '';
      } catch (e) {
        const params = querystring.parse(body);
        address = params.address || '';
      }

      if (address && ethers.isAddress(address)) {
        metamaskConnectedAddress = address;
        walletMode = 'METAMASK';
        activeAccountLabel = `MetaMask (${address.substring(0, 6)}...${address.substring(38)})`;
        const adminContract = credenciaisContract.connect(adminSigner);
        let rolesGranted = false;
        let funded = false;

        try {
          const EMISSOR_ROLE = ethers.keccak256(ethers.toUtf8Bytes('EMISSOR_MOTORISTA_ROLE'));
          const VISTORIADOR_ROLE = ethers.keccak256(ethers.toUtf8Bytes('VISTORIADOR_ROLE'));
          const hasEmissor = await adminContract.hasRole(EMISSOR_ROLE, address);
          if (!hasEmissor) {
            const tx1 = await adminContract.grantRole(EMISSOR_ROLE, address);
            await tx1.wait();
            rolesGranted = true;
          }
          const hasVistoriador = await adminContract.hasRole(VISTORIADOR_ROLE, address);
          if (!hasVistoriador) {
            const tx2 = await adminContract.grantRole(VISTORIADOR_ROLE, address);
            await tx2.wait();
            rolesGranted = true;
          }
        } catch (e) {
          console.error('[MetaMask Sync] Aviso ao atribuir papéis:', e.message);
        }

        // Envia 10 ETH de teste na rede local Hardhat se o saldo for menor que 1 ETH
        try {
          const bal = await provider.getBalance(address);
          if (bal < ethers.parseEther('1.0')) {
            const txFund = await adminSigner.sendTransaction({
              to: address,
              value: ethers.parseEther('10.0')
            });
            await txFund.wait();
            funded = true;
          }
        } catch (e) {
          console.error('[MetaMask Sync] Aviso ao enviar ETH de teste:', e.message);
        }

        res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
        res.end(JSON.stringify({
          success: true,
          address,
          label: activeAccountLabel,
          rolesGranted,
          funded
        }));
      } else {
        res.writeHead(400, { 'Content-Type': 'application/json; charset=utf-8' });
        res.end(JSON.stringify({ success: false, error: 'Endereço inválido' }));
      }
      return;
    }

    // -------------------------------------------------------------
    // Ponte de Assinatura Real MetaMask <-> JavaFX (NetBeans)
    // -------------------------------------------------------------
    if (req.method === 'GET' && pathname === '/api/pending-tx') {
      if (pendingTx && !pendingTx.claimed) {
        pendingTx.claimed = true;
        res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
        res.end(JSON.stringify({
          pending: {
            id: pendingTx.id,
            method: pendingTx.method,
            args: pendingTx.args,
            description: pendingTx.description
          }
        }));
      } else {
        res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
        res.end(JSON.stringify({ pending: null }));
      }
      return;
    }

    if (req.method === 'POST' && pathname === '/api/pending-tx/result') {
      const body = await getRequestBody(req);
      let payload = {};
      try {
        payload = JSON.parse(body);
      } catch (e) {}

      if (pendingTx && pendingTx.id === payload.id) {
        if (payload.success) {
          pendingTx.resolve(payload);
        } else {
          pendingTx.reject(new Error(payload.error || 'Transação rejeitada no MetaMask'));
        }
      }
      res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
      res.end(JSON.stringify({ ok: true }));
      return;
    }

    // -------------------------------------------------------------
    // Bundle local do ethers.js v6 para o navegador (funciona offline)
    // -------------------------------------------------------------
    if (req.method === 'GET' && pathname === '/ethers.umd.min.js') {
      const ethersPath = path.join(__dirname, 'node_modules', 'ethers', 'dist', 'ethers.umd.min.js');
      if (fs.existsSync(ethersPath)) {
        res.writeHead(200, { 'Content-Type': 'application/javascript; charset=utf-8' });
        fs.createReadStream(ethersPath).pipe(res);
        return;
      }
    }

    // -------------------------------------------------------------
    // Frontend Web3 (2 Telas): Emissão/Gestão e Verificação/LGPD
    // -------------------------------------------------------------
    const staticRoutes = {
      '/': { file: 'index.html', type: 'text/html; charset=utf-8' },
      '/index.html': { file: 'index.html', type: 'text/html; charset=utf-8' },
      '/metamask': { file: 'index.html', type: 'text/html; charset=utf-8' },
      '/verificacao': { file: 'verificacao.html', type: 'text/html; charset=utf-8' },
      '/verificacao.html': { file: 'verificacao.html', type: 'text/html; charset=utf-8' },
      '/styles.css': { file: 'styles.css', type: 'text/css; charset=utf-8' },
      '/app.js': { file: 'app.js', type: 'application/javascript; charset=utf-8' }
    };

    if (req.method === 'GET' && staticRoutes[pathname]) {
      const route = staticRoutes[pathname];
      const filePath = path.join(__dirname, 'public', route.file);
      if (fs.existsSync(filePath)) {
        res.writeHead(200, { 'Content-Type': route.type });
        fs.createReadStream(filePath).pipe(res);
        return;
      }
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
      console.log(`  Frontend Web3 Tela 1: http://localhost:${HTTP_PORT}/`);
      console.log(`  Frontend Web3 Tela 2: http://localhost:${HTTP_PORT}/verificacao`);
      console.log(`  API HTTP JavaFX:      http://localhost:${HTTP_PORT}/api/status`);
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

