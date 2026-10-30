SELECT
    rv.codigo,
    m.nome              AS motorista_nome,
    m.cpf               AS motorista_cpf,
    m.cnh               AS motorista_cnh,
    m.categoria_cnh,
    rv.rota,
    rv.data_viagem,
    rv.hora_saida,
    rv.hora_chegada,
    rv.quantidade_alunos,
    rv.observacao,
    rv.status
FROM registros_viagem rv
INNER JOIN motoristas m ON m.codigo = rv.motorista_codigo
ORDER BY rv.data_viagem DESC, rv.hora_saida DESC
