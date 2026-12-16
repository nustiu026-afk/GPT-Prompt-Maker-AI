# AgentDojo Lab — Android + Termux bridge

This branch keeps the Android Compose dashboard and adds a real local bridge to the upstream Python AgentDojo package.

## Architecture

- Android app: dashboard and benchmark controls.
- Termux: runs the upstream `agentdojo` Python package.
- Bridge: `bridge.py`, bound only to `127.0.0.1:8765`.
- Android communicates with the bridge over localhost.
- The bridge starts the official CLI using an argument array (no shell execution), stores run status, and returns real stdout/stderr and exit status.

## One-time setup on the Android phone

1. Install Termux from F-Droid or its official GitHub releases.
2. In Termux, run `pkg install -y git` and clone this branch:
   ```sh
   git clone -b agentdojo-android https://github.com/nustiu026-afk/GPT-Prompt-Maker-AI.git ~/AgentDojo-Lab
   ```
3. Run:
   ```sh
   cd ~/AgentDojo-Lab
   chmod +x setup_termux.sh
   ./setup_termux.sh
   ```
4. Configure the environment variable required by the selected model provider in Termux. Example for OpenAI:
   ```sh
   export OPENAI_API_KEY="your-key"
   ```
   Gemini and Anthropic use their respective provider environment variables. Do not put keys in source code or commit them.
5. Start the bridge and leave Termux running:
   ```sh
   python bridge.py
   ```
6. Open AgentDojo Lab and use the Benchmark screen. The default local address is `127.0.0.1:8765`.

## API

- `GET /health`: verifies whether the upstream package is installed.
- `POST /benchmark`: starts an actual AgentDojo CLI run; JSON fields: `suite`, `model`, `attack`, `defense`, optional `tasks`.
- `GET /runs/{id}`: polls status and captures actual process output.

The bridge listens on loopback only. It does not expose the runner to the LAN or internet. The benchmark requires valid credentials for the selected hosted model, or a supported local model endpoint. A successful Android build does not itself mean a benchmark has run.

## Current implementation status

- Dashboard and navigation: present.
- Benchmark screen: connected to the local bridge and official AgentDojo CLI.
- Prompt injection catalog, agent catalog, model configuration UI and full report visualization: not yet fully connected to the engine.
- No benchmark result is fabricated; actual results require installing the package, starting the bridge, configuring a model provider and running a benchmark.

## Upstream

AgentDojo is developed by ETH Zurich: https://github.com/ethz-spylab/agentdojo
License: MIT. This app uses the published package rather than claiming a Kotlin rewrite of the framework.
