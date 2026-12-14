import os
from pathlib import Path
import time
import signal
import subprocess
import sys
import traceback
import urllib.request

IS_WINDOWS = os.name == "nt"
TARGET_DIR = os.path.abspath("target")
CLIENT_DIR = os.path.join(TARGET_DIR, "aalpy-client")
VENV_DIR = os.path.join(TARGET_DIR, "aalpy-venv")
VENV_PYTHON = os.path.join(VENV_DIR, "Scripts" if IS_WINDOWS else "bin", "python")


def setup_venv(sys_python):
    if not os.path.exists(VENV_PYTHON):
        print(f"Creating virtual environment in {VENV_DIR}...")
        subprocess.check_call([sys_python, "-m", "venv", VENV_DIR])

    # Install AALpy without heavy visualization deps (graphviz/pydot) + OpenAPI client deps
    subprocess.check_call([
        VENV_PYTHON, "-m", "pip", "install", "--quiet", "--disable-pip-version-check",
        "--no-deps", "aalpy==2.0.0", "pydot"
    ])
    subprocess.check_call([
        VENV_PYTHON, "-m", "pip", "install", "--quiet", "--disable-pip-version-check",
        "openapi-python-client"
    ])


def start_server(bin_path, port):
    log_path = os.path.join(TARGET_DIR, "server.log")
    pid_path = os.path.join(TARGET_DIR, "server.pid")

    env = os.environ.copy()
    env["JAVA_TOOL_OPTIONS"] = f"-Dlearnlib.benchmarking.port={port}"

    with open(log_path, "w") as log_file:
        proc = subprocess.Popen(
            [bin_path],
            env=env,
            stdout=log_file,
            stderr=subprocess.STDOUT
        )
    with open(pid_path, "w") as f:
        f.write(str(proc.pid))

    timeout = 10
    for _ in range(timeout):
        try:
            with urllib.request.urlopen("http://localhost:" + port, timeout=1) as resp:
                if resp.status == 200:
                    print(f"Server started with port {port} and PID {proc.pid}")
                    return
        except Exception:
            time.sleep(1)

    stop_server(pid_path)
    sys.exit(f"server failed to respond within {timeout}s.")


def generate(port):
    openapi_client_bin = os.path.join(VENV_DIR, "Scripts" if IS_WINDOWS else "bin", "openapi-python-client")
    subprocess.check_call([
        openapi_client_bin, "generate",
        "--url", f"http://localhost:{port}/openapi.json",
        "--output-path", CLIENT_DIR,
        "--overwrite"
    ])


def stop_server(pid_file):
    if os.path.exists(pid_file):
        with open(pid_file, "r") as f:
            pid = int(f.read().strip())
        try:
            os.kill(pid, signal.SIGTERM)
            print(f"Stopped server with pid {pid}")
        except ProcessLookupError:
            pass
        os.remove(pid_file)


def verify(testResources, aalpyOutputDir):
    expected = Path(f"{testResources}/aalpy_result.dot").read_text(encoding="utf-8").strip()
    actual = Path(f"{aalpyOutputDir}/learned_model.dot").read_text(encoding="utf-8").strip()

    assert actual == expected, f"DOT file mismatch:\nExpected:\n{expected}\n\nActual:\n{actual}"


if __name__ == "__main__":
    cmd = sys.argv[1]

    if cmd == "setup":
        setup_venv(sys.executable)
    elif cmd == "start":
        start_server(sys.argv[2], sys.argv[3])

    # once the server started, don't fail on errors, otherwise we won't shut down the server anymore
    try:
        if cmd == "generate":
            generate(sys.argv[2])
        elif cmd == "test":
            subprocess.check_call([VENV_PYTHON, sys.argv[2], CLIENT_DIR, sys.argv[3], TARGET_DIR])
    except Exception as e:
        traceback.print_exc()
        sys.exit(0)

    if cmd == "stop":
        stop_server(sys.argv[2])
    elif cmd == "verify":
        verify(sys.argv[2], sys.argv[3])
