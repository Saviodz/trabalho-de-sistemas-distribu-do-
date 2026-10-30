import grpc
from concurrent import futures
from datetime import datetime
import logging
import sys
import os

sys.path.insert(0, os.path.dirname(__file__))

from generated import smj_pb2
from generated import smj_pb2_grpc

GRPC_PORT = 50051
DB_CONFIG = {
    "host": "localhost",
    "port": 5432,
    "dbname": "SMJ-POO",
    "user": "postgres",
    "password": "postgres",
}

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(message)s",
    datefmt="%Y-%m-%d %H:%M:%S",
)
logger = logging.getLogger("smj-grpc-server")


# =============================================================================
# FUNÇÃO: get_db_connection()
# Estabelece e retorna a conexão com o banco de dados PostgreSQL ("SMJ-POO").
# Utilizada pelos métodos de ViagemService para consultas em tempo real.
# =============================================================================
def get_db_connection():
    import psycopg2
    try:
        conn = psycopg2.connect(**DB_CONFIG)
        return conn
    except Exception as e:
        logger.error(f"Erro ao conectar ao banco de dados: {e}")
        raise


GRUPOS = [
    {"id": 1, "tema": "Aluguel de Equipamentos",
     "alunos": ["Alessandro", "Miguel"],
     "cadastros": ["Cliente", "Equipamento"],
     "processos": ["Retirada", "Devolução", "Reserva", "Manutenção"]},
    {"id": 2, "tema": "Achados e Perdidos",
     "alunos": ["Roni", "Antonio"],
     "cadastros": ["Objeto", "Pessoa"],
     "processos": ["Objeto encontrado", "Devolução de objeto"]},
    {"id": 3, "tema": "Laboratório de Pesquisa",
     "alunos": ["André", "Marcos Lopes"],
     "cadastros": ["Pesquisador", "Laboratório"],
     "processos": ["Reserva", "Manutenção"]},
    {"id": 4, "tema": "Corpo de Bombeiros",
     "alunos": ["Eduardo", "Rui"],
     "cadastros": ["Viatura", "Tipo de Ocorrência"],
     "processos": ["Escala de Serviço", "Ocorrências"]},
    {"id": 5, "tema": "Pousada",
     "alunos": ["Lucas", "Marcos Antonio"],
     "cadastros": ["Hospede", "Quarto", "Funcionario"],
     "processos": ["Reserva", "Check-out"]},
    {"id": 6, "tema": "Biblioteca",
     "alunos": ["Yasmim", "Maria Eduarda"],
     "cadastros": ["Livro", "Usuario"],
     "processos": ["Devolução", "Empréstimo"]},
    {"id": 7, "tema": "Transporte Escolar",
     "alunos": ["José", "Sávio"],
     "cadastros": ["Aluno", "Motorista"],
     "processos": ["Registro de Acesso", "Registro de Viagem"]},
    {"id": 8, "tema": "Produção de Cachaça",
     "alunos": ["Renan", "João"],
     "cadastros": ["Gerente", "Funcionario"],
     "processos": ["Produção", "Armazenamento"]},
    {"id": 9, "tema": "MMA",
     "alunos": ["Arthur", "Bernard"],
     "cadastros": ["Lutador", "Arbitro"],
     "processos": ["Agendamento de Luta", "Resultado de Luta"]},
    {"id": 10, "tema": "Ateliê",
     "alunos": ["Nadson", "Eduardo", "Marco Antonio"],
     "cadastros": ["Cliente", "Fábrica", "Tipo de Serviço"],
     "processos": ["Atendimento", "Terceirização", "Retorno"]},
]

contadores = {}
avisos = {}


def nomes_alunos(alunos):
    if len(alunos) == 0:
        return ""
    if len(alunos) == 1:
        return alunos[0]
    if len(alunos) == 2:
        return f"{alunos[0]} e {alunos[1]}"
    return ", ".join(alunos[:-1]) + " e " + alunos[-1]


def agora():
    return datetime.now().strftime("%Y-%m-%d %H:%M:%S")


# =============================================================================
# FUNÇÃO: inicializar_dados()
# Inicializa a memória do servidor com os 10 grupos do trabalho.
# Zera os contadores de acessos de cada grupo e gera os avisos do mural.
# =============================================================================
def inicializar_dados():
    for grupo in GRUPOS:
        gid = grupo["id"]
        contadores[gid] = {"id": gid, "nome": grupo["tema"], "utilizacoes": 0}

        avisos_grupo = []

        avisos_grupo.append({
            "id_grupo": gid,
            "titulo": "Atualização de versão",
            "mensagem": f"Versão 2.1 do módulo {grupo['tema']} disponível para instalação no sistema.",
            "timestamp": agora(),
        })

        avisos_grupo.append({
            "id_grupo": gid,
            "titulo": "Atualização de cadastro",
            "mensagem": f"O cadastro de {grupo['cadastros'][0]} será atualizado para adição de um novo campo no formulário.",
            "timestamp": agora(),
        })

        avisos_grupo.append({
            "id_grupo": gid,
            "titulo": "Processo em destaque",
            "mensagem": f"Última implementação do processo {grupo['processos'][0]} foi realizada por {nomes_alunos(grupo['alunos'])}.",
            "timestamp": agora(),
        })

        if len(grupo["cadastros"]) > 1:
            avisos_grupo.append({
                "id_grupo": gid,
                "titulo": "Cadastro monitorado",
                "mensagem": f"O cadastro de {grupo['cadastros'][1]} entrou na fila de revisão desta semana.",
                "timestamp": agora(),
            })

        if len(grupo["processos"]) > 1:
            avisos_grupo.append({
                "id_grupo": gid,
                "titulo": "Processo monitorado",
                "mensagem": f"A equipe registrou nova atividade no processo {grupo['processos'][1]}.",
                "timestamp": agora(),
            })

        avisos[gid] = avisos_grupo


# =============================================================================
# CLASSE: MuralServiceServicer
# Implementação concreta do serviço MuralService definido no smj.proto.
# =============================================================================
class MuralServiceServicer(smj_pb2_grpc.MuralServiceServicer):

    # -------------------------------------------------------------------------
    # MÉTODO RPC: ConsultarMural
    # 1. Valida se o ID do grupo está entre 1 e 10.
    # 2. Incrementa o contador de acessos do grupo que fez a requisição.
    # 3. Ordena o ranking de utilizações dos 10 grupos em ordem decrescente.
    # 4. Retorna a lista de avisos recentes e o ranking consolidado.
    # -------------------------------------------------------------------------
    def ConsultarMural(self, request, context):
        id_grupo = request.id_grupo
        logger.info(f"MuralService.ConsultarMural chamado — id_grupo={id_grupo}")

        if id_grupo < 1 or id_grupo > 10:
            context.set_code(grpc.StatusCode.INVALID_ARGUMENT)
            context.set_details(f"ID de grupo inválido: {id_grupo}. Deve ser entre 1 e 10.")
            return smj_pb2.MuralResponse()

        contadores[id_grupo]["utilizacoes"] += 1

        ranking_sorted = sorted(
            contadores.values(),
            key=lambda c: (-c["utilizacoes"], c["id"])
        )

        ranking_proto = []
        for c in ranking_sorted:
            ranking_proto.append(smj_pb2.ContadorGrupo(
                id_grupo=c["id"],
                nome_grupo=c["nome"],
                quantidade_utilizacoes=c["utilizacoes"],
            ))

        avisos_grupo = avisos.get(id_grupo, [])
        avisos_recentes = sorted(
            avisos_grupo,
            key=lambda a: a["timestamp"],
            reverse=True
        )[:8]

        avisos_proto = []
        for a in avisos_recentes:
            avisos_proto.append(smj_pb2.AvisoGrupo(
                id_grupo=a["id_grupo"],
                titulo=a["titulo"],
                mensagem=a["mensagem"],
                timestamp=a["timestamp"],
            ))

        grupo_info = contadores[id_grupo]
        logger.info(
            f"Grupo {grupo_info['nome']} consultou o mural. "
            f"Total de acessos: {grupo_info['utilizacoes']}"
        )

        return smj_pb2.MuralResponse(
            id_grupo=id_grupo,
            nome_grupo=grupo_info["nome"],
            ultima_atualizacao=agora(),
            ranking=ranking_proto,
            avisos=avisos_proto,
        )


# =============================================================================
# CLASSE: ViagemServiceServicer
# Implementação concreta do serviço ViagemService do sistema de Transporte Escolar.
# Executa consultas SQL parametrizadas diretamente no PostgreSQL.
# =============================================================================
class ViagemServiceServicer(smj_pb2_grpc.ViagemServiceServicer):

    # -------------------------------------------------------------------------
    # MÉTODO RPC: GetViagemDetalhada
    # 1. Busca os dados da viagem e do motorista vinculado via JOIN na tabela
    #    registros_viagem e motoristas.
    # 2. Busca todos os alunos que registraram acesso/embarque nessa viagem
    #    via JOIN com registros_acesso e alunos.
    # 3. Retorna o objeto ViagemDetalhadaResponse completo em Protocol Buffers.
    # -------------------------------------------------------------------------
    def GetViagemDetalhada(self, request, context):
        codigo = request.codigo
        logger.info(f"ViagemService.GetViagemDetalhada chamado — codigo={codigo}")

        conn = None
        try:
            conn = get_db_connection()
            cur = conn.cursor()

            cur.execute("""
                SELECT rv.codigo, rv.rota, rv.data_viagem, rv.hora_saida,
                       rv.hora_chegada, rv.quantidade_alunos, rv.observacao, rv.status,
                       m.codigo AS motorista_codigo, m.nome AS motorista_nome,
                       m.cpf AS motorista_cpf, m.cnh, m.validade_cnh,
                       m.categoria_cnh, m.telefone AS motorista_telefone,
                       m.situacao AS motorista_situacao
                FROM registros_viagem rv
                INNER JOIN motoristas m ON m.codigo = rv.motorista_codigo
                WHERE rv.codigo = %s
            """, (codigo,))

            row = cur.fetchone()
            if row is None:
                context.set_code(grpc.StatusCode.NOT_FOUND)
                context.set_details(f"Viagem com código {codigo} não encontrada.")
                logger.warning(f"Viagem {codigo} não encontrada")
                return smj_pb2.ViagemDetalhadaResponse()

            motorista = smj_pb2.MotoristaInfo(
                codigo=row[8],
                nome=row[9] or "",
                cpf=row[10] or "",
                cnh=row[11] or "",
                validade_cnh=str(row[12]) if row[12] else "",
                categoria_cnh=row[13] or "",
                telefone=row[14] or "",
                situacao=row[15] or "",
            )

            cur.execute("""
                SELECT ra.codigo, a.codigo AS aluno_codigo, a.nome, a.cpf,
                       ra.hora_entrada, ra.hora_saida, ra.horario_registro, ra.observacao
                FROM registros_acesso ra
                INNER JOIN alunos a ON a.codigo = ra.aluno_codigo
                WHERE ra.viagem_codigo = %s
                ORDER BY ra.horario_registro
            """, (codigo,))

            alunos = []
            for acesso_row in cur.fetchall():
                alunos.append(smj_pb2.AcessoAluno(
                    codigo_acesso=acesso_row[0],
                    codigo_aluno=acesso_row[1],
                    nome_aluno=acesso_row[2] or "",
                    cpf_aluno=acesso_row[3] or "",
                    hora_entrada=acesso_row[4] or "",
                    hora_saida=acesso_row[5] or "",
                    horario_registro=str(acesso_row[6]) if acesso_row[6] else "",
                    observacao=acesso_row[7] or "",
                ))

            response = smj_pb2.ViagemDetalhadaResponse(
                codigo=row[0],
                rota=row[1] or "",
                data_viagem=str(row[2]) if row[2] else "",
                hora_saida=row[3] or "",
                hora_chegada=row[4] or "",
                quantidade_alunos=row[5],
                observacao=row[6] or "",
                status=row[7] or "",
                motorista=motorista,
                alunos_embarcados=alunos,
            )

            logger.info(
                f"Viagem {codigo}: rota={row[1]}, motorista={row[9]}, "
                f"{len(alunos)} alunos embarcados"
            )
            return response

        except grpc.RpcError:
            raise
        except Exception as e:
            logger.error(f"Erro ao buscar viagem {codigo}: {e}")
            context.set_code(grpc.StatusCode.INTERNAL)
            context.set_details(f"Erro interno ao buscar viagem: {str(e)}")
            return smj_pb2.ViagemDetalhadaResponse()
        finally:
            if conn:
                conn.close()

    # -------------------------------------------------------------------------
    # MÉTODO RPC: GetAluno
    # 1. Busca os dados cadastrais completos do aluno na tabela 'alunos'.
    # 2. Retorna nome, CPF, responsável, situação de acesso e foto (AlunoResponse).
    # -------------------------------------------------------------------------
    def GetAluno(self, request, context):
        codigo = request.codigo
        logger.info(f"ViagemService.GetAluno chamado — codigo={codigo}")

        conn = None
        try:
            conn = get_db_connection()
            cur = conn.cursor()

            cur.execute("""
                SELECT codigo, nome, cpf, data_nascimento, endereco,
                       telefone, responsavel_legal, situacao_acesso, foto
                FROM alunos
                WHERE codigo = %s
            """, (codigo,))

            row = cur.fetchone()
            if row is None:
                context.set_code(grpc.StatusCode.NOT_FOUND)
                context.set_details(f"Aluno com código {codigo} não encontrado.")
                logger.warning(f"Aluno {codigo} não encontrado")
                return smj_pb2.AlunoResponse()

            response = smj_pb2.AlunoResponse(
                codigo=row[0],
                nome=row[1] or "",
                cpf=row[2] or "",
                data_nascimento=str(row[3]) if row[3] else "",
                endereco=row[4] or "",
                telefone=row[5] or "",
                responsavel_legal=row[6] or "",
                situacao_acesso=row[7] or "",
                foto=row[8] or "",
            )

            logger.info(f"Aluno {codigo}: {row[1]}")
            return response

        except grpc.RpcError:
            raise
        except Exception as e:
            logger.error(f"Erro ao buscar aluno {codigo}: {e}")
            context.set_code(grpc.StatusCode.INTERNAL)
            context.set_details(f"Erro interno ao buscar aluno: {str(e)}")
            return smj_pb2.AlunoResponse()
        finally:
            if conn:
                conn.close()

    # -------------------------------------------------------------------------
    # MÉTODO RPC: GetMotorista
    # 1. Busca a ficha cadastral do motorista (CNH, validade, telefone) na tabela
    #    'motoristas'.
    # 2. Busca todas as viagens já realizadas por ele na tabela 'registros_viagem'.
    # 3. Retorna o MotoristaResponse com os dados e a lista de viagens.
    # -------------------------------------------------------------------------
    def GetMotorista(self, request, context):
        codigo = request.codigo
        logger.info(f"ViagemService.GetMotorista chamado — codigo={codigo}")

        conn = None
        try:
            conn = get_db_connection()
            cur = conn.cursor()

            cur.execute("""
                SELECT codigo, nome, cpf, cnh, validade_cnh,
                       categoria_cnh, telefone, situacao
                FROM motoristas
                WHERE codigo = %s
            """, (codigo,))

            row = cur.fetchone()
            if row is None:
                context.set_code(grpc.StatusCode.NOT_FOUND)
                context.set_details(f"Motorista com código {codigo} não encontrado.")
                logger.warning(f"Motorista {codigo} não encontrado")
                return smj_pb2.MotoristaResponse()

            cur.execute("""
                SELECT codigo, rota, data_viagem, hora_saida,
                       hora_chegada, quantidade_alunos, status
                FROM registros_viagem
                WHERE motorista_codigo = %s
                ORDER BY data_viagem DESC, hora_saida DESC
            """, (codigo,))

            viagens = []
            for v_row in cur.fetchall():
                viagens.append(smj_pb2.ViagemResumo(
                    codigo=v_row[0],
                    rota=v_row[1] or "",
                    data_viagem=str(v_row[2]) if v_row[2] else "",
                    hora_saida=v_row[3] or "",
                    hora_chegada=v_row[4] or "",
                    quantidade_alunos=v_row[5],
                    status=v_row[6] or "",
                ))

            response = smj_pb2.MotoristaResponse(
                codigo=row[0],
                nome=row[1] or "",
                cpf=row[2] or "",
                cnh=row[3] or "",
                validade_cnh=str(row[4]) if row[4] else "",
                categoria_cnh=row[5] or "",
                telefone=row[6] or "",
                situacao=row[7] or "",
                viagens=viagens,
            )

            logger.info(f"Motorista {codigo}: {row[1]}, {len(viagens)} viagens")
            return response

        except grpc.RpcError:
            raise
        except Exception as e:
            logger.error(f"Erro ao buscar motorista {codigo}: {e}")
            context.set_code(grpc.StatusCode.INTERNAL)
            context.set_details(f"Erro interno ao buscar motorista: {str(e)}")
            return smj_pb2.MotoristaResponse()
        finally:
            if conn:
                conn.close()


# =============================================================================
# FUNÇÃO: serve()
# Função principal que sobe e gerencia o ciclo de vida do servidor gRPC:
# 1. Popula dados em memória (inicializar_dados).
# 2. Testa conexão com o PostgreSQL (SELECT COUNT).
# 3. Cria o servidor gRPC com pool de 10 threads concorrentes.
# 4. Registra os serviços MuralService e ViagemService.
# 5. Abre a porta 50051 e aguarda requisições (server.wait_for_termination).
# =============================================================================
def serve():
    inicializar_dados()
    logger.info("Dados do mural inicializados (10 grupos)")

    try:
        conn = get_db_connection()
        cur = conn.cursor()
        cur.execute("SELECT COUNT(*) FROM alunos")
        total_alunos = cur.fetchone()[0]
        cur.execute("SELECT COUNT(*) FROM motoristas")
        total_motoristas = cur.fetchone()[0]
        cur.execute("SELECT COUNT(*) FROM registros_viagem")
        total_viagens = cur.fetchone()[0]
        conn.close()
        logger.info(
            f"Conexão com PostgreSQL OK — "
            f"{total_alunos} alunos, {total_motoristas} motoristas, "
            f"{total_viagens} viagens"
        )
    except Exception as e:
        logger.warning(
            f"Não foi possível conectar ao PostgreSQL: {e}. "
            f"O serviço MuralService funcionará normalmente, "
            f"mas ViagemService retornará erros."
        )

    server = grpc.server(futures.ThreadPoolExecutor(max_workers=10))
    smj_pb2_grpc.add_MuralServiceServicer_to_server(MuralServiceServicer(), server)
    smj_pb2_grpc.add_ViagemServiceServicer_to_server(ViagemServiceServicer(), server)

    server.add_insecure_port(f"[::]:{GRPC_PORT}")
    server.start()

    logger.info("=" * 60)
    logger.info(f"Servidor gRPC SMJ iniciado na porta {GRPC_PORT}")
    logger.info(f"Serviços disponíveis:")
    logger.info(f"  - MuralService.ConsultarMural")
    logger.info(f"  - ViagemService.GetViagemDetalhada")
    logger.info(f"  - ViagemService.GetAluno")
    logger.info(f"  - ViagemService.GetMotorista")
    logger.info("=" * 60)
    logger.info("Aguardando requisições... (Ctrl+C para encerrar)")

    try:
        server.wait_for_termination()
    except KeyboardInterrupt:
        logger.info("Encerrando servidor...")
        server.stop(grace=5)
        logger.info("Servidor encerrado.")


if __name__ == "__main__":
    serve()
