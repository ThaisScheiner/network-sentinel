# 📡 Network Sentinel - Monitoramento Inteligente de Redes 5G

O **Network Sentinel** é uma plataforma de **monitoramento e automação de infraestrutura (Self-Healing)** projetada para o contexto de redes 5G e IoT. O sistema simula a ingestão massiva de dados de telemetria de antenas, armazena logs brutos para análise de IA e executa ações automáticas de recuperação em caso de falhas críticas.

Este projeto demonstra a aplicação prática de **Engenharia de Dados**, **Cloud Computing** e **Automação** em um cenário de missão crítica.

---

## 🏗️ Arquitetura da Solução

O sistema utiliza uma arquitetura desacoplada e orientada a eventos para garantir alta disponibilidade e escalabilidade.

```mermaid
graph LR
    Antena[Antena 5G] -->|POST /telemetry| API[Telemetry API :8080]
    API -->|1. Enfileira| SQS[AWS SQS Queue]
    
    SQS -->|2. Consome| Worker[Network Analyzer Worker :8081]
    
    subgraph AWS_Cloud ["AWS Cloud (Simulado com LocalStack)"]
        S3[AWS S3 (Data Lake)]
        SNS[AWS SNS (Alertas)]
        EC2[AWS EC2 (Infraestrutura)]
    end
    
    Worker -->|3. Salva Log| S3
    Worker -->|4. Detecta Falha| Worker
    Worker -->|5. Notifica| SNS
    Worker -->|6. Reinicia (Self-Healing)| EC2
    
 ```

🧩 Componentes
telemetry-api (Ingestão): API de alta performance que recebe dados de sensores. Sua única responsabilidade é validar e enfileirar, garantindo baixo tempo de resposta.

network-analyzer-worker (Processamento): O "cérebro" do sistema. Consome a fila, armazena os dados históricos e aplica regras de negócio em tempo real.

AWS S3 (Data Lake): Armazenamento de objetos para logs brutos, servindo como base para futuros modelos de Inteligência Artificial.

Automação (SNS + EC2): Em caso de anomalia (ex: superaquecimento), o sistema notifica a equipe de operações e envia comandos para reiniciar o hardware afetado automaticamente.

🛠️ Tecnologias Utilizadas
Linguagem: Java 21 (LTS)

Framework: Spring Boot 3.3.5

Cloud (AWS):

SQS (Simple Queue Service): Para desacoplamento e buffer de entrada.

SNS (Simple Notification Service): Para alertas críticos em tempo real.

S3 (Simple Storage Service): Para armazenamento de logs (Data Lake).

EC2 (Elastic Compute Cloud): Para gestão de infraestrutura via código.

Infraestrutura: Docker & Docker Compose (com LocalStack para simulação de nuvem).

Bibliotecas: AWS SDK v2 para Java, Spring Cloud AWS, Lombok.

Por que essas tecnologias?
Java 21: Escolhido pela robustez e suporte a longo prazo, essencial para sistemas de telecomunicações.

LocalStack: Permite desenvolver e testar funcionalidades complexas de nuvem (S3, EC2) localmente, sem custos e com total fidelidade às APIs da AWS.

Arquitetura Assíncrona (SQS): Garante que picos de tráfego (comuns em redes 5G) não derrubem a API de ingestão, processando os dados conforme a capacidade do sistema.

🚀 Como Rodar o Projeto
Pré-requisitos
Java 21 JDK

Docker & Docker Compose

AWS CLI (Configurado com credenciais de teste)

1. Subir a Infraestrutura (Docker)
   Na raiz do projeto, inicie o LocalStack, Redis e Postgres:

```bash

docker-compose up -d
```

2. Inicializar os Recursos AWS
   Execute os comandos abaixo para criar a "nuvem" simulada:

```bash
# Criar Fila SQS
aws --endpoint-url=http://localhost:4566 sqs create-queue --queue-name telemetry-queue

# Criar Tópico SNS
aws --endpoint-url=http://localhost:4566 sns create-topic --name network-alerts-topic

# Criar Bucket S3
aws --endpoint-url=http://localhost:4566 s3 mb s3://telemetry-data-lake

# Criar uma instância EC2 (Simulando uma Antena)
aws --endpoint-url=http://localhost:4566 ec2 run-instances --image-id ami-df5de72ade3b --count 1 --instance-type t2.micro --tag-specifications "ResourceType=instance,Tags=[{Key=Name,Value=Antenna-001}]"
```

3. Iniciar os Microsserviços
   Abra dois terminais separados e execute:

Terminal 1 (API):

```Bash
cd telemetry-api && .\mvnw spring-boot:run
Terminal 2 (Worker):
```

```Bash
cd network-analyzer-worker && .\mvnw spring-boot:run
```
🧪 Testes (Postman)
Envie requisições POST para http://localhost:8080/telemetry.

Cenário 1: Telemetria Normal (Apenas Log)
Simula uma antena operando normalmente. O dado é salvo no S3.

JSON:

JSON
```Bash
{
"antennaId": "ANT-RJ-ZONA-SUL-001",
"region": "RIO-CAPITAL",
"temperature": 42.5,
"trafficLoad": 65.0,
"errorStatus": false
}
```

Resultado no Worker: 📡 Recebida telemetria... 💾 Log salvo no S3: logs/ANT-RJ-ZONA-SUL-001-...

Cenário 2: Falha Crítica (Automação / Self-Healing)
Simula um superaquecimento. O sistema deve detectar, alertar e reiniciar a antena.

JSON:

JSON
```Bash
{
"antennaId": "ANT-SP-ZONA-NORTE-05",
"region": "SP-NORTE",
"temperature": 92.5,
"trafficLoad": 99.0,
"errorStatus": true
}
```

Resultado no Worker: 🔥 ALERTA CRÍTICO: Antena... superaquecendo! 📢 Notificação SNS enviada. 🤖 Iniciando protocolo de Self-Healing (Reboot)... ✅ Comando REBOOT enviado com sucesso.

🔮 Expansões Futuras
Análise Preditiva (IA): Utilizar os logs históricos do S3 para treinar um modelo de Machine Learning que preveja falhas antes que elas ocorram.

Dashboard em Tempo Real: Conectar o CloudWatch ou Grafana para visualizar a temperatura média das antenas por região.

Desenvolvido por Thais Scheiner - Foco em Java, Cloud e Engenharia de Software.