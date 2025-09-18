#!/bin/bash

# Configurações
AWS_PROFILE=localstack
AWS_REGION=us-east-1
TABLE_NAME=case-pix-table

# Configura o perfil AWS para usar o LocalStack
aws configure set aws_access_key_id test --profile $AWS_PROFILE
aws configure set aws_secret_access_key test --profile $AWS_PROFILE
aws configure set region $AWS_REGION --profile $AWS_PROFILE

echo "Verificando se a tabela $TABLE_NAME já existe..."

# Verifica se a tabela já existe
TABLE_EXISTS=$(aws dynamodb list-tables --endpoint-url http://localhost:4566 --profile $AWS_PROFILE | grep "\"$TABLE_NAME\"" | wc -l)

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
    --endpoint-url http://localhost:4566 \
    --profile $AWS_PROFILE
    
  echo "Tabela $TABLE_NAME criada com sucesso!"
  
  # Aguarda a tabela ficar ativa
  echo "Aguardando a tabela $TABLE_NAME ficar ativa..."
  aws dynamodb wait table-exists \
    --table-name $TABLE_NAME \
    --endpoint-url http://localhost:4566 \
    --profile $AWS_PROFILE
    
  echo "Tabela $TABLE_NAME está ativa e pronta para uso!"
  
  # Opcional: Inserir dados iniciais
  # echo "Inserindo dados iniciais..."
  # aws dynamodb put-item \
  #   --table-name $TABLE_NAME \
  #   --item '{
  #     "id": {"S": "1"},
  #     "nome": {"S": "Cliente Inicial"},
  #     "tipo": {"S": "PF"},
  #     "cpf": {"S": "12345678901"},
  #     "email": {"S": "cliente@exemplo.com"},
  #     "telefone": {"S": "11999999999"}
  #   }' \
  #   --endpoint-url http://localhost:4566 \
  #   --profile $AWS_PROFILE
  # 
  # echo "Dados iniciais inseridos com sucesso!"
  
else
  echo "A tabela $TABLE_NAME já existe. Nenhuma ação necessária."
fi

echo "Configuração do LocalStack concluída!"
