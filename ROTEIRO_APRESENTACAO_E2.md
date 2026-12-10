# Roteiro do checkpoint E2 – PetVida (~5 minutos)

**Antes de começar:** deixe o projeto aberto na IDE e rode `app.Principal` uma vez para conferir.

## Pessoa 1 – Thomás: visão geral e execução (~1 min 30 s)

1. Mostrar a estrutura de pacotes: `modelo`, `servico`, `excecao`, `app`.
2. Rodar `Principal` e explicar a saída de cima para baixo: cadastro de tutores, animais, agendamentos, relatório ordenado por data e fechamento da conta da Ana.
3. Fala: *"O teste pelo console passa por todos os requisitos da E2. No final, tentamos quebrar as regras de negócio de propósito, e o programa mostra a mensagem sem parar com stack trace."*

## Pessoa 2: herança, interface e polimorfismo (~1 min 30 s)

1. Abrir `Atendimento.java`: classe abstrata, atributos `protected`, métodos abstratos `calcularValor()` e `getDuracaoMinutos()`.
2. Abrir `Cirurgia.java`: `super(...)` no construtor e `@Override` no cálculo (500 + 200 por hora + anestesia).
3. Abrir `Agendavel.java` e `BanhoTosa.java`: a interface é implementada por duas classes de hierarquias diferentes.
4. Abrir `Agenda.calcularTotalDoTutor()`: *"Aqui está o polimorfismo. A lista é de `Agendavel`, e cada objeto executa o seu `calcularValor()`. Não tem `instanceof` nem cast. Se criarmos um `Exame`, a Agenda não muda."*

## Pessoa 3: serviços, coleções e exceções (~1 min 30 s)

1. Abrir `CadastroTutores.java`: CRUD com `ArrayList`, busca sem diferenciar maiúsculas (`toLowerCase().contains`) e relatório com `Comparator`.
2. Mostrar a sobrecarga: `buscar(int)`, `buscar(String)` e, na Agenda, `buscar(LocalDate)`.
3. Abrir `RegraNegocioException.java`: exceção checked, lançada com `throw` em `Agenda.agendar()` e declarada com `throws`.
4. Mostrar na saída o bloco 9 (regras violadas): conflito de horário, data passada, CPF repetido, conta fechada.
5. Fechar: *"Na E3 vamos salvar e carregar os dados em CSV e revisar o UML com os ajustes que fizemos no código."*

## Perguntas prováveis

**Onde acontece a ligação dinâmica?** No `for (Agendavel a : agendamentos)` da Agenda, na chamada `a.calcularValor()`. O Java escolhe em tempo de execução a versão da classe real do objeto.

**Por que `RegraNegocioException` é checked?** Porque herda de `Exception`, e o compilador obriga a tratar ou declarar. Assim ninguém esquece de mostrar o erro ao usuário.

**Por que vocês também usam `IllegalArgumentException`?** Ela é para dado inválido na criação do objeto (nome vazio, porte "XL"). A `RegraNegocioException` é para regras do negócio (conflito de horário, CPF repetido).

**Como funciona a verificação de conflito?** Pelo método `default conflitaCom()` da interface: dois agendamentos conflitam se um começa antes do outro terminar. Só vale para o mesmo animal.

**Como a composição aparece no código?** O construtor de `ItemConta` não é público. Só a `ContaTutor` cria itens, dentro de `adicionarItem()`, e a lista de itens é privada.

**Por que `getAnimais()` devolve `unmodifiableList`?** Encapsulamento: quem está fora não consegue adicionar ou remover animais da lista diretamente.

**Por que vocês não usaram `equals` para comparar animais?** Comparamos pelo código (`getCodigo() == ...`), que é a identidade do animal. Assim evitamos `instanceof` e cast no projeto.

**O que mudou em relação ao diagrama da E1?** Alguns métodos novos (`getCodigo()`, `conflitaCom()`, `getTipo()`, buscas extras). O UML será revisado na E3 junto com a persistência.
