$content = @"
# Configurações do AWS SDK
aws.region=sa-east-1
aws.accessKeyId=test
aws.secretKey=test

# Configuração do endpoint do DynamoDB para o LocalStack
aws.dynamodb.endpoint=http://localhost:4566

# Configuração do Spring Data DynamoDB
dynamodb.endpoint=http://localhost:4566
dynamodb.region=sa-east-1
dynamodb.accessKey=test
dynamodb.secretKey=test

# Nomes das tabelas
dynamodb.tables.clientes=Clientes
dynamodb.tables.chaves-pix=ChavesPix

# Configurações do Spring
spring.application.name=case-pix
server.port=8080

# Configurações de logging
logging.level.root=INFO
logging.level.com.amazonaws=DEBUG
logging.level.org.springframework.web=DEBUG
logging.level.br.com.casePix=DEBUG
"@

# Escreve o conteúdo no arquivo com codificação UTF-8
[System.IO.File]::WriteAllText("$PSScriptRoot\src\main\resources\application.properties", $content, [System.Text.Encoding]::UTF8)

Write-Host "Arquivo application.properties atualizado com sucesso!"
