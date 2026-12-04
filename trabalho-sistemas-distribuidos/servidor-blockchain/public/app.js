/**
 * Cliente Web3 compartilhado entre as 2 telas do Frontend (SMJ - Transporte Escolar)
 * Conecta diretamente ao contrato CredenciaisSMJ na Ethereum via MetaMask (window.ethereum).
 */
const SMJWeb3 = {
  config: null,
  readProvider: null,
  browserProvider: null,
  signer: null,
  account: null,
  readContract: null,
  writeContract: null,
  bridgeTimer: null,
  handlingPendingTx: false,

  async init() {
    const resp = await fetch('/api/config');
    if (!resp.ok) throw new Error('Não foi possível obter /api/config do servidor.');
    this.config = await resp.json();

    // Provider de leitura direta no nó Hardhat local
    this.readProvider = new ethers.JsonRpcProvider(this.config.rpcUrl);
    this.readContract = new ethers.Contract(
      this.config.contractAddress,
      this.config.abi,
      this.readProvider
    );

    // Atualiza contrato na barra de KPIs se existir na página
    const elContract = document.getElementById('kpiContract');
    if (elContract) elContract.textContent = this.config.contractAddress;

    // Reconecta automaticamente se o MetaMask já autorizou este site
    if (typeof window.ethereum !== 'undefined') {
      try {
        const accounts = await window.ethereum.request({ method: 'eth_accounts' });
        if (accounts && accounts.length > 0) {
          await this.connectMetaMask(true);
        }
      } catch (e) {
        // usuário ainda não conectou
      }

      window.ethereum.on('accountsChanged', () => window.location.reload());
      window.ethereum.on('chainChanged', () => window.location.reload());
    }

    await this.refreshKpis();
  },

  async connectMetaMask(silent = false) {
    if (typeof window.ethereum === 'undefined') {
      throw new Error('Extensão MetaMask não encontrada no navegador. Instale o MetaMask para assinar transações.');
    }

    // Troca ou adiciona a rede Hardhat Local (31337)
    try {
      await window.ethereum.request({
        method: 'wallet_switchEthereumChain',
        params: [{ chainId: this.config.chainIdHex }]
      });
    } catch (switchErr) {
      if (switchErr.code === 4902) {
        await window.ethereum.request({
          method: 'wallet_addEthereumChain',
          params: [{
            chainId: this.config.chainIdHex,
            chainName: 'Hardhat Localhost SMJ (31337)',
            rpcUrls: [this.config.rpcUrl],
            nativeCurrency: { name: 'Ether', symbol: 'ETH', decimals: 18 }
          }]
        });
      } else if (!silent) {
        throw switchErr;
      }
    }

    const method = silent ? 'eth_accounts' : 'eth_requestAccounts';
    const accounts = await window.ethereum.request({ method });
    if (!accounts || accounts.length === 0) {
      throw new Error('Nenhuma conta autorizada no MetaMask.');
    }

    this.account = accounts[0];

    // Garante papéis (EMISSOR/VISTORIADOR) e ETH de teste na rede local
    await fetch('/api/metamask-sync', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ address: this.account })
    });

    this.browserProvider = new ethers.BrowserProvider(window.ethereum);
    this.signer = await this.browserProvider.getSigner();
    this.writeContract = new ethers.Contract(
      this.config.contractAddress,
      this.config.abi,
      this.signer
    );
    // Leituras também passam pelo MetaMask quando conectado
    this.readContract = this.writeContract;

    await this.updateWalletUI();
    this.startJavaFxBridgePoller();
    return this.account;
  },

  startJavaFxBridgePoller() {
    if (this.bridgeTimer) return;
    this.bridgeTimer = setInterval(async () => {
      if (!this.writeContract || this.handlingPendingTx) return;
      try {
        const resp = await fetch('/api/pending-tx');
        if (!resp.ok) return;
        const data = await resp.json();
        if (!data.pending) return;

        this.handlingPendingTx = true;
        const { id, method, args, description } = data.pending;
        const alertEl = document.getElementById('globalAlert');
        if (alertEl) {
          alertEl.className = 'alert show alert-info';
          alertEl.textContent = `Solicitação recebida do JavaFX (NetBeans): ${description}. Confirme no popup do MetaMask...`;
        }

        try {
          const tx = await this.writeContract[method](...args);
          const receipt = await tx.wait();
          await fetch('/api/pending-tx/result', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
              id,
              success: true,
              txHash: receipt.hash,
              blockNumber: receipt.blockNumber,
              from: receipt.from
            })
          });
          if (alertEl) {
            alertEl.className = 'alert show alert-success';
            alertEl.textContent = `Transação do JavaFX assinada no MetaMask! Bloco #${receipt.blockNumber} (Tx: ${receipt.hash.slice(0, 18)}...)`;
          }
          await this.refreshKpis();
          await this.updateWalletUI();
        } catch (err) {
          const errMsg = this.extractError(err);
          await fetch('/api/pending-tx/result', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
              id,
              success: false,
              error: errMsg
            })
          });
          if (alertEl) {
            alertEl.className = 'alert show alert-error';
            alertEl.textContent = `Transação do JavaFX rejeitada/erro no MetaMask: ${errMsg}`;
          }
        } finally {
          this.handlingPendingTx = false;
        }
      } catch (e) {
        this.handlingPendingTx = false;
      }
    }, 1000);
  },

  async updateWalletUI() {
    const pill = document.getElementById('walletPill');
    const btn = document.getElementById('btnConnectWallet');
    if (!this.account || !this.browserProvider) return;

    const balWei = await this.browserProvider.getBalance(this.account);
    const balEth = Number(ethers.formatEther(balWei)).toFixed(4);
    const shortAddr = `${this.account.slice(0, 6)}...${this.account.slice(-4)}`;

    if (pill) {
      pill.textContent = `🦊 ${shortAddr} | ${balEth} ETH`;
      pill.classList.add('connected');
    }
    if (btn) {
      btn.textContent = 'MetaMask Conectado';
    }
  },

  async refreshKpis() {
    if (!this.readContract) return;
    try {
      const [totM, aptM, totV, aptV] = await this.readContract.obterResumoSistema();
      const elMot = document.getElementById('kpiMotoristas');
      const elVeic = document.getElementById('kpiVeiculos');
      if (elMot) elMot.textContent = `${aptM.toString()} / ${totM.toString()} aptos`;
      if (elVeic) elVeic.textContent = `${aptV.toString()} / ${totV.toString()} aptos`;
    } catch (e) {
      console.error('Erro ao atualizar KPIs:', e);
    }
  },

  ensureSigner() {
    if (!this.writeContract || !this.signer) {
      throw new Error('Conecte sua carteira MetaMask primeiro para assinar transações na Blockchain.');
    }
  },

  hashLgpd(valor) {
    return ethers.keccak256(ethers.toUtf8Bytes(`${valor.trim()}:${this.config.saltLgpd}`));
  },

  dateToEpoch(dateStr) {
    if (!dateStr) return Math.floor(Date.now() / 1000) + 365 * 24 * 3600;
    const d = new Date(`${dateStr}T12:00:00Z`);
    return Math.floor(d.getTime() / 1000);
  },

  formatEpoch(epoch) {
    const n = Number(epoch);
    if (!n) return '-';
    const d = new Date(n * 1000);
    const dd = String(d.getUTCDate()).padStart(2, '0');
    const mm = String(d.getUTCMonth() + 1).padStart(2, '0');
    const yyyy = d.getUTCFullYear();
    return `${dd}/${mm}/${yyyy}`;
  },

  extractError(err) {
    if (!err) return 'Erro desconhecido';
    if (err.reason) return err.reason;
    if (err.shortMessage) return err.shortMessage;
    if (err.info && err.info.error && err.info.error.message) return err.info.error.message;
    return err.message || String(err);
  }
};
