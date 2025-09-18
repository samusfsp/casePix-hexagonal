#!/bin/bash

# Configurações
AWS_PROFILE=localstack
AWS_REGION=us-east-1
TABLE_NAME=case-pix-table

# Configura o perfil AWS para usar o LocalStack
export AWS_ACCESS_KEY_ID=test
AWS_SECRET_ACCESS_KEY=test
export AWS_DEFAULT_REGION=$AWS_REGION

echo "Verificando se a tabela $TABLE_NAME já existe..."

# Verifica se a tabela já existe
TABLE_EXISTS=$(aws dynamodb list-tables --endpoint-url http://localhost:4566 | grep "\"$TABLE_NAME\"" | wc -l)

if [ "$TABLE_EXISTS" -eq 0 ]; then
  echo "Criando tabela $TABLE_NAME..."
  
  aws dynamodb create-table \
    --table-name $TABLE_NAME \
    --attribute-definitions \
        AttributeName=id,AttributeType=S \
    --key-schema \
        AttributeName=id,KeyType=HASH \
    --provisioned-throughput \
        ReadCapacityUnits=5,WriteCapacityUnits=5 \
    --endpoint-url http://localhost:4566
    
  echo "Tabela $TABLE_NAME criada com sucesso!"
  
  # Aguarda a tabela ficar ativa
  echo "Aguardando a tabela $TABLE_NAME ficar ativa..."
  aws dynamodb wait table-exists \
    --table-name $TABLE_NAME \
    --endpoint-url http://localhost:4566
    
  echo "Tabela $TABLE_NAME está ativa e pronta para uso!"
  
else
  echo "A tabela $TABLE_NAME já existe. Nenhuma ação necessária."
fi

echo "Configuração do LocalStack concluída!"
