package modelo;

/** Profissional que realiza os atendimentos clínicos. */
public class Veterinario {

    private final String crmv;
    private String nome;
    private String especialidade;

    public Veterinario(String crmv, String nome, String especialidade) {
        if (crmv == null || crmv.isBlank()) {
            throw new IllegalArgumentException("CRMV é obrigatório.");
        }
        this.crmv = crmv.trim().toUpperCase();
        setNome(nome);
        setEspecialidade(especialidade);
    }

    public String getCrmv() { return crmv; }
    public String getNome() { return nome; }
    public String getEspecialidade() { return especialidade; }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do veterinário é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = (especialidade == null || especialidade.isBlank())
                ? "Clínica geral" : especialidade.trim();
    }

    @Override
    public String toString() {
        return String.format("Dr(a). %s | CRMV %s | %s", nome, crmv, especialidade);
    }
}
