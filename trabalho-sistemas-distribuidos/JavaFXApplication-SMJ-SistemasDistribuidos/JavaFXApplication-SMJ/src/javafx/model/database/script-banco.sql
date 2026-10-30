CREATE TABLE IF NOT EXISTS usuarios (
    codigo SERIAL PRIMARY KEY,
    usuario VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(100) NOT NULL,
    nome VARCHAR(100) NOT NULL,
    perfil VARCHAR(30) NOT NULL DEFAULT 'admin',
    ativo BOOLEAN NOT NULL DEFAULT true
);

CREATE TABLE IF NOT EXISTS alunos (
    codigo SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    data_nascimento DATE NOT NULL,
    endereco VARCHAR(150) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    responsavel_legal VARCHAR(100),
    situacao_acesso VARCHAR(20) NOT NULL DEFAULT 'Ativo',
    foto VARCHAR(255),
    data_cadastro DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE IF NOT EXISTS motoristas (
    codigo SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    cnh VARCHAR(20) NOT NULL UNIQUE,
    validade_cnh DATE NOT NULL,
    categoria_cnh VARCHAR(5) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    situacao VARCHAR(20) NOT NULL DEFAULT 'Ativo',
    data_cadastro DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE IF NOT EXISTS registros_viagem (
    codigo SERIAL PRIMARY KEY,
    motorista_codigo INTEGER NOT NULL,
    rota VARCHAR(100) NOT NULL,
    data_viagem DATE NOT NULL,
    hora_saida VARCHAR(5) NOT NULL,
    hora_chegada VARCHAR(5),
    quantidade_alunos INTEGER NOT NULL DEFAULT 0,
    observacao VARCHAR(255),
    status VARCHAR(20) DEFAULT 'Pendente',
    CONSTRAINT fk_viagem_motorista FOREIGN KEY (motorista_codigo) REFERENCES motoristas(codigo)
);

CREATE TABLE IF NOT EXISTS registros_acesso (
    codigo SERIAL PRIMARY KEY,
    aluno_codigo INTEGER NOT NULL,
    viagem_codigo INTEGER NOT NULL,
    hora_entrada VARCHAR(5) NOT NULL,
    hora_saida VARCHAR(5),
    horario_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observacao VARCHAR(255),
    CONSTRAINT fk_acesso_aluno FOREIGN KEY (aluno_codigo) REFERENCES alunos(codigo),
    CONSTRAINT fk_acesso_viagem FOREIGN KEY (viagem_codigo) REFERENCES registros_viagem(codigo)
);

INSERT INTO usuarios (usuario, senha, nome, perfil, ativo)
VALUES 
('admin', '1234', 'Administrador', 'admin', true),
('operador1', '1234', 'Marcos Operador', 'operador', true),
('diretoria', '1234', 'Diretoria Escolar', 'visualizador', true),
('inativo_usr', '1234', 'Usuário Desativado', 'operador', false);

INSERT INTO alunos (nome, cpf, data_nascimento, endereco, telefone, responsavel_legal, situacao_acesso)
VALUES
('João Pedro', '123.456.789-00', '2008-05-15', 'Rua das Flores, 123 - Cachoeiro de Itapemirim', '(28) 99999-1111', 'Maria Silva', 'Ativo'),
('Ana Julia', '987.654.321-00', '2007-03-20', 'Av. Brasil, 456 - Marataízes', '(28) 99999-2222', 'Pedro Souza', 'Ativo'),
('Lucas Moraes', '111.222.333-44', '2009-11-10', 'Rua Independência, 789 - Castelo', '(28) 99999-5555', 'Carlos Oliveira', 'Bloqueado'),
('Mariana Costa', '222.333.444-55', '2010-02-25', 'Rua do Sol, 321 - Cachoeiro de Itapemirim', '(28) 99999-6666', 'Fernanda Costa', 'Ativo'),
('Tiago Mendes', '333.444.555-66', '2008-08-08', 'Praça da Bandeira, S/N - Marataízes', '(28) 99999-7777', 'Roberto Mendes', 'Ativo'),
('Beatriz Lima', '444.555.666-77', '2007-12-01', 'Av. Beira Rio, 90 - Alegre', '(28) 99999-8888', 'Juliana Lima', 'Ativo'),
('Felipe Rocha', '555.111.222-33', '2011-04-30', 'Rua Projetada A, 15 - Cachoeiro de Itapemirim', '(28) 99999-9999', 'Sérgio Rocha', 'Ativo'),
('Clara Nunes', '666.222.333-44', '2009-09-12', 'Vila Nova, Lote 4 - Castelo', '(28) 99999-0000', 'Amanda Nunes', 'Inativo'),
('Pedro Silva', '111.999.222-33', '2010-06-12', 'Rua B, 10 - Cachoeiro', '(28) 99999-1234', 'Ana Silva', 'Suspenso'),
('Camila Dias', '222.888.333-44', '2008-09-05', 'Av Principal, 20 - Alegre', '(28) 99999-2345', 'Carlos Dias', 'Transferido'),
('Bruno Alves', '333.777.444-55', '2011-01-20', 'Rua C, 30 - Castelo', '(28) 99999-3456', 'Julia Alves', 'Em Análise');

INSERT INTO motoristas (nome, cpf, cnh, validade_cnh, categoria_cnh, telefone, situacao)
VALUES
('Ricardo Mendes', '555.666.777-88', '12345678901', '2027-12-31', 'D', '(28) 99999-3333', 'Ativo'),
('Fernando Souza', '999.888.777-66', '98765432109', '2026-06-30', 'D', '(28) 99999-4444', 'Ativo'),
('Carlos Magno', '333.222.111-00', '45612378902', '2028-05-15', 'AE', '(28) 98888-1111', 'Ativo'),
('Roberto Carlos', '111.999.888-77', '78945612303', '2025-10-20', 'D', '(28) 98888-2222', 'Afastado'),
('Paulo Freitas', '444.666.555-11', '11223344556', '2026-11-30', 'D', '(28) 98888-3333', 'Férias'),
('Sérgio Lima', '555.555.555-22', '66778899001', '2027-02-15', 'AE', '(28) 98888-4444', 'Licença Médica'),
('Marcos Antônio', '666.444.333-22', '99887766554', '2024-01-10', 'D', '(28) 98888-5555', 'Inativo');

INSERT INTO registros_viagem (motorista_codigo, rota, data_viagem, hora_saida, hora_chegada, quantidade_alunos, observacao, status)
VALUES
(1, 'Cachoeiro de Itapemirim x Marataízes', '2026-04-28', '06:30', '07:30', 25, 'Viagem matutina sem ocorrências', 'Terminada'),
(2, 'Cachoeiro de Itapemirim x Castelo', '2026-04-28', '06:45', '07:45', 18, NULL, 'Terminada'),
(3, 'Cachoeiro de Itapemirim x Alegre', '2026-05-10', '12:00', '13:15', 30, 'Trânsito intenso na saída', 'Terminada'),
(1, 'Marataízes x Cachoeiro de Itapemirim', '2026-05-10', '17:30', '18:40', 25, 'Retorno escolar', 'Terminada'),
(2, 'Castelo x Cachoeiro de Itapemirim', '2026-06-15', '18:00', NULL, 15, 'Chuva forte durante o trajeto', 'Iniciada'),
(3, 'Alegre x Cachoeiro de Itapemirim', '2026-07-01', '06:00', '07:15', 28, 'Viagem de rotina', 'Terminada'),
(1, 'Cachoeiro de Itapemirim x Marataízes', '2026-07-02', '06:30', NULL, 0, 'Ônibus quebrou antes da saída', 'Cancelada'),
(2, 'Castelo x Alegre', '2026-07-01', '12:00', '13:50', 22, 'Atraso devido a obras na pista', 'Atrasada'),
(3, 'Cachoeiro de Itapemirim x Castelo', '2026-07-05', '06:45', NULL, 0, 'Viagem agendada para a próxima semana', 'Agendada'),
(1, 'Marataízes x Cachoeiro de Itapemirim', '2026-07-01', '17:30', '18:50', 25, 'Pneu furado na rodovia, trocado em 20 min', 'Com Ocorrência');

INSERT INTO registros_acesso (aluno_codigo, viagem_codigo, hora_entrada, hora_saida, horario_registro, observacao)
VALUES
(1, 1, '06:30', '07:30', '2026-04-28 06:31:00', 'Aluno embarcou normalmente'),
(2, 1, '06:35', '07:30', '2026-04-28 06:35:15', NULL),
(5, 1, '06:40', '07:30', '2026-04-28 06:40:22', NULL),
(3, 2, '06:45', '07:45', '2026-04-28 06:45:10', 'Embarque autorizado pelo sistema'),
(8, 2, '06:50', '07:45', '2026-04-28 06:50:05', NULL),
(6, 3, '12:05', '13:15', '2026-05-10 12:05:00', NULL),
(1, 4, '17:30', '18:40', '2026-05-10 17:31:00', 'Retorno normal'),
(2, 4, '17:35', '18:40', '2026-05-10 17:35:30', NULL),
(5, 4, '17:36', '18:40', '2026-05-10 17:36:15', 'Aluno esqueceu mochila no ônibus (recuperada)'),
(3, 5, '18:05', NULL, '2026-06-15 18:05:10', NULL),
(8, 5, '18:07', NULL, '2026-06-15 18:07:00', NULL),
(4, 6, '06:05', '07:15', '2026-07-01 06:05:00', 'Embarque normal'),
(6, 6, '06:10', '07:15', '2026-07-01 06:10:20', NULL),
(7, 6, '06:15', '07:15', '2026-07-01 06:15:45', NULL),
(3, 8, '12:05', '13:50', '2026-07-01 12:05:00', 'Embarque com atraso'),
(4, 8, '12:10', '13:50', '2026-07-01 12:10:00', NULL),
(1, 10, '17:30', '18:50', '2026-07-01 17:31:00', 'Chegada atrasada devido a pneu furado'),
(2, 10, '17:35', '18:50', '2026-07-01 17:35:30', NULL);

-- ============================================================================
-- Evolução do Trabalho 2 (Blockchain Ethereum): Frota de Veículos Escolares
-- ============================================================================
CREATE TABLE IF NOT EXISTS veiculos (
    codigo SERIAL PRIMARY KEY,
    placa VARCHAR(10) NOT NULL UNIQUE,
    renavam VARCHAR(20) NOT NULL UNIQUE,
    modelo VARCHAR(100) NOT NULL,
    rota_padrao VARCHAR(100) NOT NULL,
    ano_fabricacao INTEGER NOT NULL,
    capacidade_passageiros INTEGER NOT NULL,
    validade_vistoria DATE NOT NULL,
    tacografo_aferido BOOLEAN NOT NULL DEFAULT true,
    cintos_seguranca_ok BOOLEAN NOT NULL DEFAULT true,
    situacao VARCHAR(20) NOT NULL DEFAULT 'Ativo',
    motorista_titular_codigo INTEGER REFERENCES motoristas(codigo)
);

INSERT INTO veiculos (placa, renavam, modelo, rota_padrao, ano_fabricacao, capacidade_passageiros, validade_vistoria, tacografo_aferido, cintos_seguranca_ok, situacao, motorista_titular_codigo)
VALUES
('RQE4A12', '01293847561', 'Mercedes-Benz Sprinter 416 Escolar', 'Cachoeiro de Itapemirim x Marataízes', 2024, 25, '2027-04-30', true, true, 'Ativo', 1),
('SFA8B34', '09876543211', 'Marcopolo Volare V8L Escolarbus', 'Cachoeiro de Itapemirim x Castelo', 2023, 28, '2027-05-15', true, true, 'Ativo', 2),
('OVK2C90', '05647382910', 'Renault Master Minibus Escolar', 'Cachoeiro de Itapemirim x Alegre', 2024, 30, '2027-04-20', true, true, 'Ativo', 3),
('MPX9D77', '03344556677', 'Iveco Daily City 50C17 Escolar', 'Castelo x Alegre', 2021, 22, '2027-03-10', false, true, 'Suspenso', 4);
