SELECT
    a.codigo,
    a.nome,
    a.cpf,
    a.data_nascimento,
    a.endereco,
    a.telefone,
    a.responsavel_legal,
    a.situacao_acesso,
    (SELECT COUNT(*) FROM registros_acesso ra WHERE ra.aluno_codigo = a.codigo) AS total_acessos
FROM alunos a
ORDER BY a.nome ASC
