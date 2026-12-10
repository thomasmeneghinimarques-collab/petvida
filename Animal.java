package modelo;

/** Paciente da clínica. Sempre pertence a um tutor. */
public class Animal {

    private final int codigo;
    private String nome;
    private String especie;
    private String raca;
    private int idade;
    private String porte; // P, M ou G
    private final Tutor tutor;

    /** Construtor completo. */
    public Animal(int codigo, String nome, String especie, String raca, int idade, String porte, Tutor tutor) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("Código do animal deve ser positivo.");
        }
        if (tutor == null) {
            throw new IllegalArgumentException("Todo animal precisa de um tutor.");
        }
        this.codigo = codigo;
        this.tutor = tutor;
        setNome(nome);
        setEspecie(especie);
        setRaca(raca);
        setIdade(idade);
        setPorte(porte);
        tutor.adicionarAnimal(this); // mantém a associação dos dois lados
    }

    /** SOBRECARGA: animal sem raça definida recebe "SRD". */
    public Animal(int codigo, String nome, String especie, int idade, String porte, Tutor tutor) {
        this(codigo, nome, especie, "SRD", idade, porte, tutor);
    }

    /** Remove este animal da lista do tutor (usado ao excluir o animal). */
    public void desvincular() {
        tutor.removerAnimal(this);
    }

    public int getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getEspecie() { return especie; }
    public String getRaca() { return raca; }
    public int getIdade() { return idade; }
    public String getPorte() { return porte; }
    public Tutor getTutor() { return tutor; }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do animal é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public void setEspecie(String especie) {
        if (especie == null || especie.isBlank()) {
            throw new IllegalArgumentException("Espécie é obrigatória.");
        }
        this.especie = especie.trim();
    }

    public void setRaca(String raca) {
        this.raca = (raca == null || raca.isBlank()) ? "SRD" : raca.trim();
    }

    public void setIdade(int idade) {
        if (idade < 0 || idade > 40) {
            throw new IllegalArgumentException("Idade inválida: " + idade);
        }
        this.idade = idade;
    }

    public void setPorte(String porte) {
        if (porte == null || !porte.trim().toUpperCase().matches("[PMG]")) {
            throw new IllegalArgumentException("Porte deve ser P, M ou G.");
        }
        this.porte = porte.trim().toUpperCase();
    }


    @Override
    public String toString() {
        return String.format("Animal #%d | %s (%s, %s) | %d ano(s) | porte %s | tutor: %s",
                codigo, nome, especie, raca, idade, porte, tutor.getNome());
    }
}
