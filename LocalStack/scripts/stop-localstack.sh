#!/bin/bash

# Cores para saída
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${YELLOW}Parando LocalStack...${NC}"

docker-compose -f ../docker-compose.yml down

if [ $? -eq 0 ]; then
    echo -e "\n${GREEN}==========================================="
    echo -e "LocalStack parado com sucesso!"
    echo -e "===========================================${NC}\n"
else
    echo -e "\n${YELLOW}==========================================="
    echo -e "Aviso: Ocorreu um erro ao parar o LocalStack."
    echo -e "Verifique se o LocalStack está em execução."
    echo -e "===========================================${NC}\n"
fi
