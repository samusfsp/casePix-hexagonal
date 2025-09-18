FROM localstack/localstack:3.0

# Instala o AWS CLI e ferramentas úteis
RUN yum update -y && \
    yum install -y aws-cli jq && \
    yum clean all && \
    rm -rf /var/cache/yum

# Copia o script de inicialização
COPY entrypoint/init-resources.sh /docker-entrypoint-initaws.d/

# Garante que o script seja executável
RUN chmod +x /docker-entrypoint-initaws.d/init-resources.sh
