#!/bin/bash
# Run this in your terminal to install Python backend dependencies

cd /Users/deblin/Documents/New\ Project/backend-python
source venv/bin/activate
export PATH="/usr/local/opt/postgresql@15/bin:$PATH"
pip install -r requirements.txt
