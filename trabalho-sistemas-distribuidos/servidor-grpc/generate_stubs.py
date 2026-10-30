import subprocess
import sys
import os

PROTO_DIR = os.path.join(os.path.dirname(__file__), "proto")
OUTPUT_DIR = os.path.join(os.path.dirname(__file__), "generated")

def main():
    os.makedirs(OUTPUT_DIR, exist_ok=True)

    proto_file = os.path.join(PROTO_DIR, "smj.proto")

    if not os.path.exists(proto_file):
        print(f"ERRO: Arquivo proto não encontrado: {proto_file}")
        sys.exit(1)

    cmd = [
        sys.executable, "-m", "grpc_tools.protoc",
        f"--proto_path={PROTO_DIR}",
        f"--python_out={OUTPUT_DIR}",
        f"--grpc_python_out={OUTPUT_DIR}",
        proto_file,
    ]

    print(f"Gerando stubs Python...")
    print(f"  Proto: {proto_file}")
    print(f"  Saída: {OUTPUT_DIR}")
    print(f"  Comando: {' '.join(cmd)}")

    result = subprocess.run(cmd, capture_output=True, text=True)

    if result.returncode != 0:
        print(f"ERRO na geração dos stubs:")
        print(result.stderr)
        sys.exit(1)

    init_file = os.path.join(OUTPUT_DIR, "__init__.py")
    with open(init_file, "w") as f:
        f.write("")

    grpc_file = os.path.join(OUTPUT_DIR, "smj_pb2_grpc.py")
    if os.path.exists(grpc_file):
        with open(grpc_file, "r") as f:
            content = f.read()
        content = content.replace(
            "import smj_pb2 as smj__pb2",
            "try:\n    from . import smj_pb2 as smj__pb2\nexcept (ImportError, ValueError):\n    import smj_pb2 as smj__pb2"
        )
        with open(grpc_file, "w") as f:
            f.write(content)

    print("Stubs gerados com sucesso!")
    print(f"  - {OUTPUT_DIR}/smj_pb2.py")
    print(f"  - {OUTPUT_DIR}/smj_pb2_grpc.py")


if __name__ == "__main__":
    main()
