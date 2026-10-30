#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Script Python para iniciar o Servidor Blockchain Ethereum (SMJ - IFES)
Executa o server.js dentro da pasta do servidor de forma limpa e transparente.
"""

import os
import sys
import shutil
import subprocess

def main():
    pasta_servidor = os.path.dirname(os.path.abspath(__file__))
    os.chdir(pasta_servidor)

    print("=" * 76)
    print("  INICIANDO SERVIDOR BLOCKCHAIN ETHEREUM (SMJ - IFES)")
    print("=" * 76)

    # Verifica se o Node.js está instalado
    node_bin = shutil.which("node")
    if not node_bin:
        print("\n[ERRO] Node.js não foi encontrado no PATH do sistema!")
        print("Por favor, instale o Node.js ou adicione-o às variáveis de ambiente.")
        sys.exit(1)

    server_script = os.path.join(pasta_servidor, "server.js")
    if not os.path.exists(server_script):
        print(f"\n[ERRO] Arquivo server.js não encontrado em: {server_script}")
        sys.exit(1)

    print(f"Diretório: {pasta_servidor}")
    print("Iniciando server.js com Node.js...\n")

    try:
        proc = subprocess.run([node_bin, "server.js"], cwd=pasta_servidor)
        sys.exit(proc.returncode)
    except KeyboardInterrupt:
        print("\n[INFO] Servidor interrompido pelo usuário (Ctrl+C).")
        sys.exit(0)
    except Exception as e:
        print(f"\n[ERRO] Falha na execução do servidor: {e}")
        sys.exit(1)

if __name__ == "__main__":
    main()

