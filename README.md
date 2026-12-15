# 🎁 Secret Friend Prize

Aplicação web para sorteio de **amigo secreto**: você cadastra nome e e-mail dos participantes, o sistema sorteia aleatoriamente um nome para cada pessoa e envia o resultado **em segredo, por e-mail**, para cada participante.

## Regras do sorteio

- Ninguém tira a si mesmo (ex.: Nicolas nunca tira Nicolas)
- Cada pessoa é tirada exatamente uma vez — ninguém fica sem presente
- O resultado nunca aparece na tela: cada participante só recebe o nome que tirou, no próprio e-mail
- Mínimo de 3 participantes, sem nomes ou e-mails duplicados

Tecnicamente, o sorteio gera uma **permutação sem pontos fixos** (*derangement*) da lista de participantes.

## Tecnologias

- **Java 25** + **Spring Boot 3.5** (Web, Mail e Validation)
- **HTML, CSS e JavaScript** no frontend (servido pelo próprio Spring Boot)
- **JUnit 5** nos testes do sorteio

## Como rodar

Pré-requisito: Java 25. O Maven não precisa estar instalado: o projeto inclui o
**Maven Wrapper** (`mvnw` / `mvnw.cmd`), que baixa o Maven 3.9.16 sozinho na
primeira execução.

Configure as variáveis de ambiente do e-mail que vai enviar os resultados.
Para Gmail, ative a verificação em duas etapas e gere uma **senha de app** — nunca use a senha normal da conta.

No Windows (PowerShell):

```powershell
$env:MAIL_USERNAME = "seuemail@gmail.com"
$env:MAIL_PASSWORD = "sua-senha-de-app"
.\mvnw.cmd spring-boot:run
```

No Linux/macOS:

```bash
export MAIL_USERNAME="seuemail@gmail.com"
export MAIL_PASSWORD="sua-senha-de-app"
./mvnw spring-boot:run
```

Depois abra <http://localhost:8080> no navegador, cadastre os participantes e clique em **Sortear e enviar e-mails**.

Variáveis opcionais: `MAIL_HOST` (padrão `smtp.gmail.com`), `MAIL_PORT` (padrão `587`), `MAIL_FROM` e `PORT` (padrão `8080`).

## API

`POST /api/draw`

```json
{
  "participants": [
    { "name": "Nicolas", "email": "nicolas@email.com" },
    { "name": "Ana", "email": "ana@email.com" },
    { "name": "Bruno", "email": "bruno@email.com" }
  ]
}
```

Resposta:

```json
{
  "message": "Sorteio realizado! Cada participante recebeu o resultado por e-mail.",
  "participants": 3
}
```

## Estrutura do projeto

```text
secret_friend_prize/
├── mvnw / mvnw.cmd     # Maven Wrapper (dispensa instalar o Maven)
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/massudesu/secretfriend/
    │   │   ├── controller/   # endpoint do sorteio e tratamento de erros
    │   │   ├── dto/          # requisição do sorteio
    │   │   ├── model/        # participante
    │   │   └── service/      # regra do sorteio e envio de e-mail
    │   └── resources/
    │       ├── application.properties
    │       └── static/       # frontend (index.html, style.css, app.js)
    └── test/                 # testes do sorteio
```

## Autor

Nicolas Massuda — estudante de Desenvolvimento de Sistemas no SENAI.
