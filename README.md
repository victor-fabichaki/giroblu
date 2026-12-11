# GiroBlu 

Sistema de aluguel de bicicletas e patinetes compartilhados, desenvolvido em **Java** como trabalho final da disciplina de **Programação Orientada a Objetos (POO)**.

A aplicação tem interface gráfica em **Swing** e salva os dados localmente em arquivo.

## Funcionalidades

- Cadastro de **estações**, **veículos** e **usuários**
- **Recarga** de saldo na carteira do usuário
- **Início e encerramento de viagens**, com cobrança automática
- Gestão da frota: manutenção, retorno à operação e recarga de bateria
- Consultas: veículos disponíveis, extrato do usuário e faturamento

### Veículos

- Bicicleta mecânica
- Bicicleta elétrica
- Patinete elétrico

### Planos

| Plano | Regra |
|---|---|
| Avulso | Taxa de desbloqueio + valor por minuto |
| Mensal | Primeiros 15 minutos grátis |
| Universitário | 50% de desconto (nos veículos elegíveis) |

## Conceitos de POO aplicados

- Herança e classes abstratas (`Veiculo` → `VeiculoEletrico` → `BicicletaEletrica`...)
- Interfaces e polimorfismo (`Plano` e suas implementações)
- Encapsulamento
- Exceções personalizadas (`SaldoInsuficienteException`, `EstacaoLotadaException`...)
- Persistência com serialização (`dados/giroblu.dat`)

## Tecnologias

- Java 21
- Maven
- Swing
- JUnit 5

## Como executar

Pré-requisitos: **JDK 21** e **Maven**.

```bash
# compilar
mvn compile

# rodar os testes
mvn test
```

Para abrir a aplicação, execute a classe `org.example.apresentacao.Main` pela sua IDE (IntelliJ, Eclipse, VS Code...).

## Estrutura

```
src/main/java/org/example/
├── apresentacao/   Interface gráfica (Swing)
└── negocio/
    ├── excecoes/   Exceções do sistema
    ├── sys/        Sistema, estações e persistência
    ├── transac/    Viagens, recargas, carteira e faturamento
    ├── user/       Usuários e planos
    └── veiculos/   Veículos e tarifas
src/test/java/      Testes unitários (JUnit 5)
```
