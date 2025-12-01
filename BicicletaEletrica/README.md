📘 Sobre o Projeto

BikeCharge Rental é uma API REST desenvolvida em Java 17 + SparkJava + JDBC para gerenciamento de clientes, bicicletas elétricas e aluguéis com regras temporais.
O projeto faz parte da unidade curricular Desenvolvimento Back-End do curso de Análise e Desenvolvimento de Sistemas (SENAI).

O sistema permite:

Cadastro de clientes

Cadastro e controle de status de bicicletas

Registro de aluguéis

Cálculo automático de valor base

Cálculo de multa por atraso

Retorno ao status disponível após devolução

🧱 Arquitetura

O projeto segue uma arquitetura bem definida e modular:

src/main/java/br/com/bikecharge
 ├── controller/     # Rotas REST com SparkJava
 ├── dao/            # Interfaces (DAO) e Implementações (DAOImpl)
 ├── model/          # Entidades - Cliente, Bicicleta, Aluguel
 ├── service/        # Regras de negócio (AluguelService)
 └── util/           # Adaptadores Gson para datas

🧩 Componentes

Model: representa as tabelas do banco (POJOs).

DAO (Interface): descreve as operações de persistência.

DAOImpl: implementa o DAO com JDBC + SQL real.

Service: regras de negócio (cálculo de horas, multa, validações).

Controller: mapeia rotas HTTP — recebe JSON, chama o Service/DAO e retorna respostas.

GsonUtils: adapta LocalDate / LocalDateTime para JSON.

ConnectionFactory: centraliza URL, usuário, senha e cria conexões com o MySQL.

🗃 Modelo de Dados (DER)
Cliente
Campo	Tipo
id	INT PK
nome	VARCHAR
cpf	VARCHAR
data_nascimento	DATE
telefone	VARCHAR
Bicicleta
Campo	Tipo
id	INT PK
modelo	VARCHAR
autonomia_km	INT
status	ENUM('disponivel','alugada','manutencao')
Aluguel
Campo	Tipo
id	INT PK
cliente_id	INT FK
bicicleta_id	INT FK
data_inicio	DATETIME
data_fim_previsto	DATETIME
data_fim_real	DATETIME (nullable)
valor_base	DECIMAL
valor_multa	DECIMAL
valor_total	DECIMAL
🔢 Regras de Negócio
✔ Valor base

R$ 15,00 por hora

Duration dur = Duration.between(inicio, fimPrevisto);
long horas = Math.max(1, dur.toHours());
valorBase = horas * 15.0;

✔ Multa por atraso

R$ 20,00 por hora

Duration atraso = Duration.between(fimPrevisto, fimReal);
valorMulta = atraso.toHours() * 20.0;

✔ Disponibilidade da bicicleta

Ao alugar → alugada

Ao devolver → disponivel

🌐 Endpoints da API
🟦 Clientes
POST /api/clientes
GET  /api/clientes
GET  /api/clientes/:id

🟨 Bicicletas
POST /api/bicicletas
GET  /api/bicicletas
PUT  /api/bicicletas/:id/status

🟩 Aluguéis
POST /api/alugueis
GET  /api/alugueis
PUT  /api/alugueis/:id/devolucao

🚀 Como Executar o Projeto (Sem Maven)
1) Compilar
dir /s /b BicicletaEletrica\src\main\java\*.java > sources.txt
javac -d out -cp "BicicletaEletrica\lib\*" @sources.txt

2) Executar
java -cp "out;BicicletaEletrica\lib\*" br.com.bikecharge.controller.ApiController


Teste básico:

http://localhost:4567/health

🧪 Testes via Insomnia

Fluxo sugerido:

Criar um cliente

Criar uma bicicleta

Registrar um aluguel

Registrar devolução

Testar atraso (multa)

Testar conflito de aluguel

Exemplos de JSON para todos esses cenários foram fornecidos no projeto.

🧠 Por que DAO + DAOImpl?

Para seguir boas práticas de arquitetura:

DAO (interface) → define o contrato

DAOImpl (implementação) → contém SQL/JDBC real

Facilita testes (pode mockar a interface)

Mantém baixo acoplamento

Segue SOLID — Dependency Inversion Principle

Fala isso na apresentação — é ponto a favor!

🛠 Stack Técnica

Java 17

Spark Java

JDBC

MySQL

Gson

Jetty Server

SLF4J

VS Code

Git / GitHub

👨‍💻 Autor

Luiz Gustavo Cardoso do Egito
Curso: Análise e Desenvolvimento de Sistemas
Unidade Curricular: Desenvolvimento Back-End
Instituição: Faculdade de Tecnologia SENAI – Antonio Adolpho Lobbe

📄 Licença

Projeto acadêmico — uso educativo e demonstrativo permitido.