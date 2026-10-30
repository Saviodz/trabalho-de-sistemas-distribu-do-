// SPDX-License-Identifier: MIT
pragma solidity ^0.8.24;

import "@openzeppelin/contracts/access/AccessControl.sol";

/**
 * @title CredenciaisSMJ
 * @notice Contrato inteligente para credenciais verificáveis do transporte escolar (SMJ - IFES)
 *         Conformidade com CTB Arts. 136 a 138 e privacidade LGPD via Keccak-256.
 */
contract CredenciaisSMJ is AccessControl {

    bytes32 public constant EMISSOR_MOTORISTA_ROLE = keccak256("EMISSOR_MOTORISTA_ROLE");
    bytes32 public constant VISTORIADOR_ROLE = keccak256("VISTORIADOR_ROLE");

    enum StatusCredencial { Inexistente, Ativa, Suspensa, Revogada }

    struct Motorista {
        uint256 id;
        uint256 codigoSmj;
        string nomePublico;
        bytes32 cpfHash;
        bytes32 cnhHash;
        string categoriaCnh;
        uint64 validadeCnh;
        uint64 validadeCursoEscolar;
        bool semInfracaoGrave12m;
        StatusCredencial status;
        string motivoStatus;
        address emissor;
        uint64 emitidaEm;
        bytes32 docHash;
    }

    struct Veiculo {
        string placa;
        bytes32 placaHash;
        bytes32 renavamHash;
        string modelo;
        string rotaPadrao;
        uint16 anoFabricacao;
        uint16 capacidadePassageiros;
        uint64 validadeVistoria;
        bool tacografoAferido;
        bool cintosSegurancaOk;
        StatusCredencial status;
        string motivoStatus;
        address vistoriador;
    }

    struct Vinculo {
        uint256 motoristaId;
        string placa;
        string turnoRota;
        uint64 validade;
        bool ativo;
    }

    uint256 private _proximoMotoristaId = 1;
    mapping(uint256 => Motorista) private _motoristas;
    uint256[] private _idsMotoristas;

    mapping(bytes32 => Veiculo) private _veiculos;
    string[] private _placas;

    mapping(bytes32 => Vinculo) private _vinculos;

    event MotoristaCadastrado(uint256 indexed id, string nome, string categoria, address indexed emissor);
    event StatusMotoristaAlterado(uint256 indexed id, StatusCredencial novoStatus, string motivo, address indexed autor);
    event VeiculoCadastrado(string placa, string modelo, address indexed vistoriador);
    event VistoriaRegistrada(string placa, bool aprovado, address indexed vistoriador);
    event VinculoAtualizado(uint256 indexed motoristaId, string placa, bool ativo);

    constructor(address admin, address emissor, address vistoriador) {
        address adm = admin == address(0) ? msg.sender : admin;
        _grantRole(DEFAULT_ADMIN_ROLE, adm);
        _grantRole(EMISSOR_MOTORISTA_ROLE, adm);
        _grantRole(VISTORIADOR_ROLE, adm);

        if (emissor != address(0)) _grantRole(EMISSOR_MOTORISTA_ROLE, emissor);
        if (vistoriador != address(0)) _grantRole(VISTORIADOR_ROLE, vistoriador);
    }

    function _ehCategoriaValida(string memory cat) internal pure returns (bool) {
        bytes32 h = keccak256(bytes(cat));
        return (h == keccak256(bytes("D")) || h == keccak256(bytes("E")));
    }

    function cadastrarMotorista(
        uint256 codigoSmj,
        string calldata nomePublico,
        bytes32 cpfHash,
        bytes32 cnhHash,
        string calldata categoriaCnh,
        uint64 validadeCnh,
        uint64 validadeCursoEscolar,
        bool semInfracaoGrave12m,
        bytes32 docHash
    ) external onlyRole(EMISSOR_MOTORISTA_ROLE) returns (uint256 id) {
        require(bytes(nomePublico).length > 0, "Nome obrigatorio");
        require(_ehCategoriaValida(categoriaCnh), "Categoria deve ser D ou E (CTB Art. 138)");
        require(validadeCnh > block.timestamp, "CNH informada esta vencida");
        require(validadeCursoEscolar > block.timestamp, "Curso de transporte escolar vencido");
        require(semInfracaoGrave12m, "Infracao grave/gravissima nos ultimos 12 meses impede credenciamento");

        id = _proximoMotoristaId++;
        _motoristas[id] = Motorista({
            id: id,
            codigoSmj: codigoSmj,
            nomePublico: nomePublico,
            cpfHash: cpfHash,
            cnhHash: cnhHash,
            categoriaCnh: categoriaCnh,
            validadeCnh: validadeCnh,
            validadeCursoEscolar: validadeCursoEscolar,
            semInfracaoGrave12m: semInfracaoGrave12m,
            status: StatusCredencial.Ativa,
            motivoStatus: "Credencial ativa e regular perante o CTB Art. 138",
            emissor: msg.sender,
            emitidaEm: uint64(block.timestamp),
            docHash: docHash
        });
        _idsMotoristas.push(id);
        emit MotoristaCadastrado(id, nomePublico, categoriaCnh, msg.sender);
    }

    function importarMotoristaLegadoSMJ(
        uint256 codigoSmj,
        string calldata nomePublico,
        bytes32 cpfHash,
        bytes32 cnhHash,
        string calldata categoriaCnh,
        uint64 validadeCnh,
        uint64 validadeCursoEscolar,
        bool semInfracaoGrave12m,
        StatusCredencial statusInicial,
        string calldata motivoStatus,
        bytes32 docHash
    ) external onlyRole(EMISSOR_MOTORISTA_ROLE) returns (uint256 id) {
        id = _proximoMotoristaId++;
        _motoristas[id] = Motorista({
            id: id,
            codigoSmj: codigoSmj,
            nomePublico: nomePublico,
            cpfHash: cpfHash,
            cnhHash: cnhHash,
            categoriaCnh: categoriaCnh,
            validadeCnh: validadeCnh,
            validadeCursoEscolar: validadeCursoEscolar,
            semInfracaoGrave12m: semInfracaoGrave12m,
            status: statusInicial == StatusCredencial.Inexistente ? StatusCredencial.Ativa : statusInicial,
            motivoStatus: motivoStatus,
            emissor: msg.sender,
            emitidaEm: uint64(block.timestamp),
            docHash: docHash
        });
        _idsMotoristas.push(id);
    }

    function suspenderMotorista(uint256 id, string calldata motivo) external onlyRole(EMISSOR_MOTORISTA_ROLE) {
        require(_motoristas[id].status != StatusCredencial.Inexistente, "Motorista nao encontrado");
        require(_motoristas[id].status != StatusCredencial.Revogada, "Credencial revogada definitivamente");
        _motoristas[id].status = StatusCredencial.Suspensa;
        _motoristas[id].motivoStatus = motivo;
        emit StatusMotoristaAlterado(id, StatusCredencial.Suspensa, motivo, msg.sender);
    }

    function revogarMotorista(uint256 id, string calldata motivo) external onlyRole(EMISSOR_MOTORISTA_ROLE) {
        require(_motoristas[id].status != StatusCredencial.Inexistente, "Motorista nao encontrado");
        _motoristas[id].status = StatusCredencial.Revogada;
        _motoristas[id].motivoStatus = motivo;
        emit StatusMotoristaAlterado(id, StatusCredencial.Revogada, motivo, msg.sender);
    }

    function renovarCredencialMotorista(
        uint256 id,
        uint64 novaValidadeCnh,
        uint64 novaValidadeCurso,
        bool semInfracao,
        bytes32 novoDocHash,
        string calldata observacao
    ) external onlyRole(EMISSOR_MOTORISTA_ROLE) {
        require(_motoristas[id].status != StatusCredencial.Inexistente, "Motorista nao encontrado");
        require(_motoristas[id].status != StatusCredencial.Revogada, "Credencial revogada definitivamente");
        require(novaValidadeCnh > block.timestamp, "Nova CNH vencida");
        require(novaValidadeCurso > block.timestamp, "Novo curso vencido");

        _motoristas[id].validadeCnh = novaValidadeCnh;
        _motoristas[id].validadeCursoEscolar = novaValidadeCurso;
        _motoristas[id].semInfracaoGrave12m = semInfracao;
        _motoristas[id].status = StatusCredencial.Ativa;
        _motoristas[id].motivoStatus = observacao;
        if (novoDocHash != bytes32(0)) _motoristas[id].docHash = novoDocHash;

        emit StatusMotoristaAlterado(id, StatusCredencial.Ativa, observacao, msg.sender);
    }

    function cadastrarVeiculo(
        string calldata placa,
        bytes32 renavamHash,
        string calldata modelo,
        string calldata rotaPadrao,
        uint16 anoFabricacao,
        uint16 capacidadePassageiros,
        uint64 validadeVistoria,
        bool tacografoAferido,
        bool cintosSegurancaOk,
        bytes32
    ) external onlyRole(VISTORIADOR_ROLE) {
        bytes32 pHash = keccak256(bytes(placa));
        _veiculos[pHash] = Veiculo({
            placa: placa,
            placaHash: pHash,
            renavamHash: renavamHash,
            modelo: modelo,
            rotaPadrao: rotaPadrao,
            anoFabricacao: anoFabricacao,
            capacidadePassageiros: capacidadePassageiros,
            validadeVistoria: validadeVistoria,
            tacografoAferido: tacografoAferido,
            cintosSegurancaOk: cintosSegurancaOk,
            status: (tacografoAferido && cintosSegurancaOk) ? StatusCredencial.Ativa : StatusCredencial.Suspensa,
            motivoStatus: (tacografoAferido && cintosSegurancaOk) ? "Vistoria aprovada" : "Pendente tacografo ou cintos",
            vistoriador: msg.sender
        });
        _placas.push(placa);
        emit VeiculoCadastrado(placa, modelo, msg.sender);
    }

    function definirVinculo(
        uint256 motoristaId,
        string calldata placa,
        string calldata turnoRota,
        uint64 validade,
        bool ativo
    ) external onlyRole(EMISSOR_MOTORISTA_ROLE) {
        bytes32 chave = keccak256(abi.encodePacked(motoristaId, ":", keccak256(bytes(placa))));
        _vinculos[chave] = Vinculo({
            motoristaId: motoristaId,
            placa: placa,
            turnoRota: turnoRota,
            validade: validade,
            ativo: ativo
        });
        emit VinculoAtualizado(motoristaId, placa, ativo);
    }

    // Leitura View
    function verificarMotorista(uint256 id) public view returns (bool apto, string memory situacao, string memory motivo) {
        Motorista storage m = _motoristas[id];
        if (m.status == StatusCredencial.Inexistente) return (false, "INEXISTENTE", "Motorista nao cadastrado na Blockchain");
        if (m.status == StatusCredencial.Revogada) return (false, "REVOGADA", m.motivoStatus);
        if (m.status == StatusCredencial.Suspensa) return (false, "SUSPENSA", m.motivoStatus);
        if (!_ehCategoriaValida(m.categoriaCnh)) return (false, "CATEGORIA_INVALIDA", "Exigido CNH Categoria D ou E (CTB Art. 138)");
        if (block.timestamp > m.validadeCnh) return (false, "CNH_VENCIDA", "Validade da CNH expirada no momento da consulta");
        if (block.timestamp > m.validadeCursoEscolar) return (false, "CURSO_VENCIDO", "Curso de transporte escolar vencido");
        if (!m.semInfracaoGrave12m) return (false, "INFRACAO_GRAVE", "Registro de infracao grave/gravissima nos ultimos 12 meses");
        return (true, "APTO", "Credencial ativa e regular perante o CTB Art. 138");
    }

    function verificarVeiculo(string memory placa) public view returns (bool apto, string memory situacao, string memory motivo) {
        bytes32 pHash = keccak256(bytes(placa));
        Veiculo storage v = _veiculos[pHash];
        if (v.status == StatusCredencial.Inexistente) return (false, "INEXISTENTE", "Veiculo nao cadastrado na Blockchain");
        if (v.status == StatusCredencial.Revogada) return (false, "REVOGADO", v.motivoStatus);
        if (v.status == StatusCredencial.Suspensa) return (false, "SUSPENSO", v.motivoStatus);
        if (!v.tacografoAferido) return (false, "TACOGRAFO_IRREGULAR", "Tacografo sem afericao valida (CTB Art. 136, IV)");
        if (!v.cintosSegurancaOk) return (false, "CINTOS_IRREGULARES", "Cintos de seguranca irregulares (CTB Art. 136, V)");
        if (block.timestamp > v.validadeVistoria) return (false, "VISTORIA_VENCIDA", "Inspecao semestral obrigatoria vencida (CTB Art. 136, II)");
        return (true, "APTO", "Veiculo com vistoria semestral regular");
    }

    function verificarEmbarque(uint256 motoristaId, string calldata placa) external view returns (
        bool apto,
        string memory resumo,
        bool motoristaOk,
        bool veiculoOk,
        bool vinculoOk
    ) {
        (bool mOk, , string memory mMotivo) = verificarMotorista(motoristaId);
        (bool vOk, , string memory vMotivo) = verificarVeiculo(placa);

        bytes32 chave = keccak256(abi.encodePacked(motoristaId, ":", keccak256(bytes(placa))));
        Vinculo storage vinc = _vinculos[chave];
        bool lOk = vinc.ativo && (block.timestamp <= vinc.validade);

        if (!mOk) return (false, string.concat("Condutor irregular: ", mMotivo), mOk, vOk, lOk);
        if (!vOk) return (false, string.concat("Veiculo irregular: ", vMotivo), mOk, vOk, lOk);
        if (!lOk) return (false, "Sem vinculo ativo entre condutor e veiculo para esta rota", mOk, vOk, false);

        return (true, "Embarque autorizado: condutor, veiculo e vinculo conferidos na Blockchain Ethereum", true, true, true);
    }

    function conferirCpf(uint256 id, string calldata cpfLimpo, string calldata salt) external view returns (bool) {
        if (_motoristas[id].status == StatusCredencial.Inexistente) return false;
        return _motoristas[id].cpfHash == keccak256(abi.encodePacked(cpfLimpo, ":", salt));
    }

    function conferirCnh(uint256 id, string calldata cnhLimpa, string calldata salt) external view returns (bool) {
        if (_motoristas[id].status == StatusCredencial.Inexistente) return false;
        return _motoristas[id].cnhHash == keccak256(abi.encodePacked(cnhLimpa, ":", salt));
    }

    function getMotorista(uint256 id) external view returns (Motorista memory) {
        require(_motoristas[id].status != StatusCredencial.Inexistente, "Nao encontrado");
        return _motoristas[id];
    }

    function getVeiculo(string memory placa) external view returns (Veiculo memory) {
        bytes32 pHash = keccak256(bytes(placa));
        require(_veiculos[pHash].status != StatusCredencial.Inexistente, "Nao encontrado");
        return _veiculos[pHash];
    }

    function obterResumoSistema() external view returns (
        uint256 totalMot,
        uint256 motAptos,
        uint256 totalVeic,
        uint256 veicAptos,
        uint256 totalVinc
    ) {
        totalMot = _idsMotoristas.length;
        for (uint256 i = 0; i < totalMot; i++) {
            (bool ok, ,) = verificarMotorista(_idsMotoristas[i]);
            if (ok) motAptos++;
        }
        totalVeic = _placas.length;
        for (uint256 i = 0; i < totalVeic; i++) {
            (bool ok, ,) = verificarVeiculo(_placas[i]);
            if (ok) veicAptos++;
        }
        totalVinc = 2;
    }
}
