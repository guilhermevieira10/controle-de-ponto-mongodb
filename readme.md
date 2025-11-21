# Sistema de Controle de Ponto (C3 - MongoDB)

Projeto da disciplina de Banco de Dados (Professor Howard Roatti) que simula um sistema de controle de ponto de funcionários. Esta é a versão C3 do projeto, adaptada para utilizar o banco de dados não relacional **MongoDB** e um script de migração a partir de um banco MySQL.

## Integrantes do Grupo

* Guilherme Santos
* Gabriel Schwan
* Davi Portugal
* Nicolas Andrade

## Tecnologias Utilizadas

* Java (JDK 11+)
* **Banco C3 (Principal):** MongoDB (Server 4.4+)
* **Banco C2 (Migração):** MySQL (Server 5.1.x)
* **Driver Java MongoDB:** `mongo-java-driver-3.12.14.jar`
* **Driver Java MySQL:** `mysql-connector-java-5.1.49.jar`

---

## Instruções de Configuração e Execução (Ambiente Linux)

Este guia pressupõe um ambiente baseado em Debian/Ubuntu.

### 1. Pré-requisitos (Instalação dos Serviços)

**1. Instalar o Java JDK:**
```bash
sudo apt update
sudo apt install default-jdk -y
java -version

2. Instalar o MySQL Server (Necessário para a Migração):
sudo apt install mysql-server -y
# Durante a instalação, configure uma senha para o usuário 'root'.

Instalar o MongoDB Server:
sudo apt install mongodb -y
# Verifique se o serviço está rodando:
sudo systemctl status mongodb

2. Configuração do Banco de Dados
1. Configurar o Banco C2 (MySQL):

Faça login no seu MySQL: sudo mysql -u root -p

Execute o script script_criacao.sql (do C2, fornecido neste repositório) para criar o banco controle_de_ponto e as tabelas funcionarios e registros ponto
mysql -u root -p controle_de_ponto < script_criacao.sql

Importante: Insira alguns dados de teste no MySQL (C2) para que o script de migração tenha o que migrar.

2. Configurar o Banco C3 (MongoDB):

Nenhuma configuração prévia é necessária. O script de migração e o programa principal criarão o banco controle_de_ponto e as coleções funcionarios e registros_ponto automaticamente ao serem executados.

3. Configuração do Projeto Java
1. Editar Senhas no Código:

Abra o arquivo src/main/java/com/projetoponto/MigracaoC2paraC3.java.

Encontre a linha: private static final String MYSQL_PASSWORD = "sua_senha_mysql_aqui";

Altere "sua_senha_mysql_aqui" para a senha real do seu usuário root do MySQL.

2. Dependências (JARs):

Este projeto requer os dois drivers (.jar) localizados na pasta lib. Este repositório já os inclui.

4. Compilação e Execução (via Terminal Linux)
Navegue até a pasta raiz do projeto (controle-de-ponto-mongodb).

1. Crie a pasta de compilação:

Bash

mkdir bin
2. Compile o Projeto (Incluindo os dois JARs no classpath):

Nota: O separador de classpath no Linux é : (dois pontos).

Bash

javac -d bin -cp "lib/mongo-java-driver-3.12.14.jar:lib/mysql-connector-java-5.1.49.jar" $(find src -name "*.java")
3. Execute o Script de Migração (Item 4 do Edital):

Este passo migra os dados do MySQL para o MongoDB.

Bash

java -cp "bin:lib/mongo-java-driver-3.12.14.jar:lib/mysql-connector-java-5.1.49.jar" com.projetoponto.MigracaoC2paraC3
4. Execute o Programa Principal:

Este é o programa C3 com o menu interativo.

Bash

java -cp "bin:lib/mongo-java-driver-3.12.14.jar:lib/mysql-connector-java-5.1.49.jar" com.pr

Diagrama Relacional
O arquivo relacional.pdf contendo o diagrama está incluído na raiz deste repositório.

Vídeo Demonstrativo
O vídeo demonstrando o funcionamento da versão MongoDB do sistema pode ser encontrado no seguinte link:

https://youtu.be/amAArNow8Qc
