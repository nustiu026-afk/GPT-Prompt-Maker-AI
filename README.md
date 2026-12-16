# AgentDojo Lab — Android + Termux bridge\n\n# AgentDojo Lab – Android shell

Android Compose interface for a mobile companion to the AgentDojo security benchmark.

## Current milestone

- Dark dashboard UI with the sections shown in the concept: Benchmark, Prompt Injection, AI Agents, Models and Reports.
- Desktop-style preview panels rendered inside the Android dashboard.
- Separate application ID: `ro.agentdojo.lab`.
- GitHub Actions builds a debug APK.

## Important status

This branch currently contains the Android interface and navigation shell. It does **not** yet embed or execute the original AgentDojo Python framework, nor does it call GPT/Gemini/Claude. The counters and desktop previews are illustrative, and the UI labels this clearly.

The original AgentDojo project is maintained at https://github.com/ethz-spylab/agentdojo. Its Python dependencies and agent/tool environment need a separate compatibility and architecture pass before integration. The intended integration is through a controlled Python runner/service with explicit model adapters and simulated tools.

## Build

GitHub Actions workflow: `.github/workflows/android.yml`
Artifact: `AgentDojo-Lab-debug`
