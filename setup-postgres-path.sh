#!/bin/bash

# Add PostgreSQL to PATH for convenience
export PATH="/usr/local/opt/postgresql@15/bin:$PATH"

echo "PostgreSQL 15 commands are now available in this terminal session!"
echo ""
echo "Quick commands:"
echo "  psql authdb          - Connect to authdb database"
echo "  psql postgres        - Connect to postgres database"
echo ""
echo "To make this permanent, add this to your ~/.zshrc:"
echo '  export PATH="/usr/local/opt/postgresql@15/bin:$PATH"'
