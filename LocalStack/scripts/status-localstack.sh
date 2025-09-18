#!/bin/bash

# Cores para saída
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}Verificando status do LocalStack...${NC}"
docker ps -f name=localstack --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo -e "\n${GREEN}Comandos úteis:${NC}"
echo -e "Ver logs em tempo real: ${GREEN}docker logs -f localstack${NC}"
echo -e "Abrir shell no container: ${GREEN}docker exec -it localstack bash${NC}"
echo -e "Ver serviços disponíveis: ${GREEN}curl http://localhost:4566/health${NC}\n"
