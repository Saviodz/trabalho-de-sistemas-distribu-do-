SELECT
    ra.codigo,
    a.nome              AS aluno_nome,
    a.cpf               AS aluno_cpf,
    a.situacao_acesso,
    rv.rota             AS viagem_rota,
    rv.data_viagem,
    ra.hora_entrada,
    ra.hora_saida,
    ra.horario_registro,
    ra.observacao,
    m.nome              AS motorista_nome
FROM registros_acesso ra
INNER JOIN alunos a            ON a.codigo  = ra.aluno_codigo
INNER JOIN registros_viagem rv ON rv.codigo = ra.viagem_codigo
INNER JOIN motoristas m        ON m.codigo  = rv.motorista_codigo
ORDER BY rv.data_viagem DESC, ra.horario_registro DESC
