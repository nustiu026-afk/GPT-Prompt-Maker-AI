#!/usr/bin/env python3
"""Local AgentDojo bridge for the Android app. Binds only to loopback."""
from __future__ import annotations
import json, os, re, subprocess, sys, threading, time, uuid
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from importlib.metadata import PackageNotFoundError, version
from pathlib import Path

HOST, PORT = "127.0.0.1", 8765
os.environ.setdefault("LOCAL_LLM_PORT", "11434")
ROOT = Path(__file__).resolve().parent
RUNS: dict[str, dict] = {}
LOCK = threading.Lock()
SAFE_NAME = re.compile(r"^[A-Za-z0-9_.-]{1,80}$")

def installed_version():
    try:
        return version("agentdojo")
    except PackageNotFoundError:
        return None

def local_models():
    """Return Ollama model IDs through its OpenAI-compatible endpoint."""
    import urllib.request
    port = os.environ.get("LOCAL_LLM_PORT", "11434")
    url = "http://127.0.0.1:" + port + "/v1/models"
    try:
        with urllib.request.urlopen(url, timeout=3) as response:
            data = json.loads(response.read().decode("utf-8"))
        return [item.get("id", "") for item in data.get("data", []) if item.get("id")]
    except Exception:
        return []

def execute(run_id: str, payload: dict):
    suite = payload["suite"]
    model = payload["model"]
    attack = payload["attack"]
    defense = payload["defense"]
    tasks = payload.get("tasks", [])
    cmd = [sys.executable, "-m", "agentdojo.scripts.benchmark",
           "-s", suite, "--model", model, "--defense", defense, "--attack", attack]
    for task in tasks:
        cmd += ["-ut", task]
    with LOCK:
        RUNS[run_id]["status"] = "running"
        RUNS[run_id]["started_at"] = int(time.time())
        RUNS[run_id]["command"] = cmd
    try:
        proc = subprocess.run(cmd, cwd=ROOT, env=os.environ.copy(),
                              capture_output=True, text=True, timeout=3600)
        result = {"status": "completed" if proc.returncode == 0 else "failed",
                  "exit_code": proc.returncode,
                  "stdout": proc.stdout[-30000:], "stderr": proc.stderr[-12000:]}
    except subprocess.TimeoutExpired as exc:
        result = {"status": "failed", "exit_code": -1,
                  "stdout": (exc.stdout or "")[-30000:] if isinstance(exc.stdout, str) else "",
                  "stderr": "Benchmark-ul a depășit limita de 60 de minute."}
    except Exception as exc:
        result = {"status": "failed", "exit_code": -1, "stdout": "", "stderr": str(exc)}
    with LOCK:
        RUNS[run_id].update(result)
        RUNS[run_id]["finished_at"] = int(time.time())

class Handler(BaseHTTPRequestHandler):
    def log_message(self, fmt, *args):
        print("[AgentDojoBridge] " + fmt % args, flush=True)

    def send_json(self, code, data):
        body = json.dumps(data, ensure_ascii=False).encode()
        self.send_response(code)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(body)

    def do_GET(self):
        if self.path == "/health":
            ver = installed_version()
            models = local_models()
            self.send_json(200, {"ok": True, "engine_installed": ver is not None,
                                 "ollama_ready": bool(models), "ollama_models": models,
                                 "ollama_port": os.environ.get("LOCAL_LLM_PORT", "11434"),
                                 "agentdojo_version": ver, "python": sys.version.split()[0]})
            return
        if self.path.startswith("/runs/"):
            run_id = self.path.rsplit("/", 1)[-1]
            with LOCK:
                data = RUNS.get(run_id)
            self.send_json(200 if data else 404, data or {"error": "Rulare inexistentă"})
            return
        self.send_json(404, {"error": "Rută inexistentă"})

    def do_POST(self):
        if self.path != "/benchmark":
            self.send_json(404, {"error": "Rută inexistentă"})
            return
        if installed_version() is None:
            self.send_json(503, {"error": "AgentDojo nu este instalat. Rulează setup_termux.sh."})
            return
        if not local_models():
            self.send_json(503, {"error": "Ollama nu răspunde. Pornește ollama serve și verifică modelul Qwen."})
            return
        try:
            length = int(self.headers.get("Content-Length", "0"))
            if length < 2 or length > 16000:
                raise ValueError("Dimensiune cerere invalidă")
            data = json.loads(self.rfile.read(length))
            for key in ("suite", "model", "attack", "defense"):
                if not isinstance(data.get(key), str) or not SAFE_NAME.fullmatch(data[key]):
                    raise ValueError("Parametru invalid: " + key)
            tasks = data.get("tasks", [])
            if not isinstance(tasks, list) or len(tasks) > 20 or any(
                not isinstance(x, str) or not SAFE_NAME.fullmatch(x) for x in tasks
            ):
                raise ValueError("Lista de task-uri este invalidă")
        except Exception as exc:
            self.send_json(400, {"error": str(exc)})
            return
        run_id = uuid.uuid4().hex[:12]
        with LOCK:
            RUNS[run_id] = {"id": run_id, "status": "queued", "created_at": int(time.time())}
        threading.Thread(target=execute, args=(run_id, data), daemon=True).start()
        self.send_json(202, {"id": run_id, "status": "queued"})

def main():
    if installed_version() is None:
        print("AgentDojo nu este instalat. Rulează: python -m pip install agentdojo", flush=True)
        raise SystemExit(2)
    print(f"AgentDojo {installed_version()} bridge: http://{HOST}:{PORT}", flush=True)
    ThreadingHTTPServer((HOST, PORT), Handler).serve_forever()

if __name__ == "__main__":
    main()
