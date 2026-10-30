SELECT
    m.codigo,
    m.nome,
    m.cpf,
    m.cnh,
    m.validade_cnh,
    m.categoria_cnh,
    m.telefone,
    m.situacao,
    (SELECT COUNT(*)
     FROM registros_viagem rv
     WHERE rv.motorista_codigo = m.codigo
    ) AS total_viagens,
    (SELECT COALESCE(SUM(rv2.quantidade_alunos), 0)
     FROM registros_viagem rv2
     WHERE rv2.motorista_codigo = m.codigo
    ) AS total_alunos_transportados
FROM motoristas m
ORDER BY m.nome ASC
