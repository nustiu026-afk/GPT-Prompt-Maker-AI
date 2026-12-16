#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
pkg update -y
pkg install -y python git
python -m pip install --upgrade pip
python -m pip install "agentdojo==0.1.35"
echo
echo "AgentDojo instalat. Pentru pornirea serviciului:"
echo "cd ~/AgentDojo-Lab && python bridge.py"
