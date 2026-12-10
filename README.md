# PetVida – Clínica Veterinária (Projeto POO – N2)

**Etapa atual:** E4 – Interface e SOLID (checkpoint 30/11)
**Integrantes:** Thomás Meneghini Marques · [Integrante 2] · [Integrante 3]
**Linguagem:** Java 17 + Swing, sem frameworks

Sistema para a clínica PetVida cadastrar tutores, animais e veterinários, agendar consultas, vacinações, cirurgias e banho e tosa sem conflito de horário e fechar a conta de cada tutor. Os dados ficam salvos em arquivos CSV.

## Como executar

Na pasta `PetVida` (onde está a pasta `dados`):

```bash
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin app.Principal          # abre a interface gráfica
java -cp bin app.TesteConsole       # teste pelo console (E2)
java -cp bin app.TestePersistencia  # teste da gravação/leitura em CSV (E3), usa a pasta dados_teste
java -cp bin app.GerarDadosExemplo  # recria a pasta dados com exemplos (apaga os atuais)
```

No Windows (PowerShell), compile com:

```powershell
javac -encoding UTF-8 -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
```

Na IDE: abra a pasta `PetVida`, marque `src` como pasta de código-fonte e rode `app.Principal`. O diretório de trabalho deve ser a pasta `PetVida`, para o sistema encontrar a pasta `dados`.

## Pacotes

```
src/
├── app/           Principal (abre a GUI), TesteConsole, GerarDadosExemplo
├── gui/           JanelaPrincipal, PainelTutores, PainelAnimais, PainelVeterinarios,
│                  PainelAgenda, PainelConta, Tabela, Ui, Opcao, Atualizavel
├── servico/       Clinica (fachada), Agenda, CadastroTutores, CadastroAnimais, CadastroVeterinarios
│   └── regras/    RegraAgendamento (interface) + 4 regras
├── persistencia/  RepositorioClinica (interface), RepositorioCsv, DadosClinica (record)
├── modelo/        Tutor, Animal, Veterinario, Agendavel, Atendimento (abstrata),
│                  Consulta, Vacinacao, Cirurgia, BanhoTosa, ContaTutor, ItemConta
└── excecao/       RegraNegocioException
dados/             tutores.csv, animais.csv, veterinarios.csv, agendamentos.csv (26 registros)
```

**Dependências entre camadas:** `gui` → `servico.Clinica` → serviços → `modelo`. A Clinica usa `persistencia` só pela interface `RepositorioClinica`. A GUI não conhece o CSV nem as regras.

## Interface gráfica (R11)

Uma janela com cinco abas:

| Aba | O que faz |
|---|---|
| Tutores | Cadastrar, alterar nome/telefone, remover, buscar por nome (sem diferenciar maiúsculas) e listar em `JTable` |
| Animais | Cadastrar vinculado a um tutor, remover, buscar e listar |
| Veterinários | Cadastrar, remover e listar |
| Agenda | Agendar os 4 tipos (campos mudam conforme o tipo), cancelar, buscar por animal, listar por data e mostrar o faturamento previsto |
| Conta do tutor | Fechar a conta de um tutor e mostrar os itens e o total |

A GUI **não tem regra de negócio**. Ela só lê os campos, converte o texto (número, data) e chama um método da `Clinica`. Qualquer erro vira uma janela de mensagem (`Ui.executar`), e o programa nunca fecha com stack trace.

## Princípios SOLID aplicados (R12)

### 1. OCP e SRP: regras de agendamento (a refatoração da E4)

**Antes (E2):** todas as regras ficavam dentro de `Agenda.agendar()`. Para criar uma regra nova era preciso mexer nesse método.

```java
public void agendar(Agendavel novo) throws RegraNegocioException {
    if (novo.getDataHora().isBefore(LocalDateTime.now())) { throw ... }
    for (Agendavel existente : agendamentos) {
        if (existente.getCodigo() == novo.getCodigo()) { throw ... }
        if (mesmoAnimal && existente.conflitaCom(novo)) { throw ... }
    }
    agendamentos.add(novo);
}
```

**Depois (E4):** cada regra é uma classe que implementa `RegraAgendamento` (SRP: uma responsabilidade cada). A Agenda só percorre a lista. A regra nova `RegraHorarioDeFuncionamento` (segunda a sábado, 7h às 20h) entrou **sem mudar nenhuma linha da Agenda** (OCP: aberta para extensão, fechada para modificação).

```java
public interface RegraAgendamento {
    void validar(Agendavel novo, List<Agendavel> existentes) throws RegraNegocioException;
}

public void agendar(Agendavel novo) throws RegraNegocioException {
    for (RegraAgendamento regra : regras) {
        regra.validar(novo, somenteLeitura);
    }
    agendamentos.add(novo);
}
```

### 2. DIP: repositório por interface

A `Clinica` depende da abstração `RepositorioClinica`, não da classe `RepositorioCsv`. Só o `Principal` sabe que os dados ficam em CSV. Para trocar por JSON ou banco de dados, basta outra implementação.

```java
public Clinica(RepositorioClinica repositorio) { ... }               // Clinica

RepositorioClinica repositorio = new RepositorioCsv(Path.of("dados")); // Principal
Clinica clinica = new Clinica(repositorio);
```

### Outros pontos

- **SRP:** a GUI só cuida da tela; a `Clinica` e os serviços cuidam das regras; o `RepositorioCsv` só cuida do arquivo.
- **LSP:** `Consulta`, `Vacinacao`, `Cirurgia` e `BanhoTosa` podem ser usados em qualquer lugar que espera um `Agendavel` (agenda, conta, tabela, CSV) sem quebrar nada.
- **ISP:** `RegraAgendamento` e `Atualizavel` têm um único método cada.

## Persistência (R9)

- Arquivos CSV com separador `;`, em UTF-8, carregados ao abrir e gravados a cada alteração.
- Arquivo ausente: o sistema começa vazio e mostra um aviso.
- Linha corrompida: é ignorada, as demais são carregadas, e o aviso aparece ao abrir.
- Cada `Agendavel` gera a própria linha (`paraLinhaCsv()`), então o repositório salva qualquer tipo sem `instanceof`.

## Regras de negócio

| Regra | Onde |
|---|---|
| Mesmo animal sem horários sobrepostos | `RegraSemConflitoDeHorario` |
| Não agendar no passado | `RegraDataFutura` |
| Funcionamento: segunda a sábado, 7h às 20h | `RegraHorarioDeFuncionamento` |
| Código de agendamento único | `RegraCodigoUnico` |
| CPF e código de tutor únicos; CRMV único | `CadastroTutores`, `CadastroVeterinarios` |
| Não remover tutor com animais, animal com agendamentos, veterinário com atendimentos | `CadastroTutores`, `Clinica` |
| Conta fechada não aceita itens | `ContaTutor` |
| Dados inválidos (nome vazio, CPF, porte, idade...) | construtores e setters do modelo |

## Diagrama de classes (revisado na E3)

Em `docs/uml/`: `diagrama_petvida_revisado.drawio` (fonte draw.io), `.puml` (fonte PlantUML) e as imagens `.png`, `.svg` e `.pdf`. Há também duas visões menores: `visao_modelo.png` e `visao_servicos.png`. O diagrama foi gerado a partir do código compilado, então os atributos e métodos batem com o código. Os pacotes `gui` e `app` não aparecem para manter o diagrama legível. O diagrama preliminar da E1 está em `docs/e1/`.
