package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Dono dos animais e responsável pela conta. */
public class Tutor {

    private final int codigo;
    private String nome;
    private final String cpf;
    private String telefone;
    // Associação Tutor 1 --- 0..* Animal
    private final List<Animal> animais = new ArrayList<>();

    public Tutor(int codigo, String nome, String cpf, String telefone) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("Código do tutor deve ser positivo.");
        }
        if (cpf == null || !cpf.matches("\\d{11}")) {
            throw new IllegalArgumentException("CPF deve ter 11 dígitos numéricos.");
        }
        this.codigo = codigo;
        this.cpf = cpf;
        setNome(nome);
        setTelefone(telefone);
    }

    // Chamado pelo construtor de Animal (mesmo pacote), mantendo os dois lados da associação.
    void adicionarAnimal(Animal animal) {
        animais.add(animal);
    }

    void removerAnimal(Animal animal) {
        animais.remove(animal);
    }

    public int getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getCpf() { return cpf; }
    public String getTelefone() { return telefone; }

    /** Devolve uma lista somente leitura: ninguém de fora altera os animais diretamente. */
    public List<Animal> getAnimais() {
        return Collections.unmodifiableList(animais);
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do tutor é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public void setTelefone(String telefone) {
        if (telefone == null || telefone.replaceAll("\\D", "").length() < 10) {
            throw new IllegalArgumentException("Telefone deve ter DDD + número (mín. 10 dígitos).");
        }
        this.telefone = telefone.trim();
    }


    @Override
    public String toString() {
        return String.format("Tutor #%d | %s | CPF %s | Tel %s | %d animal(is)",
                codigo, nome, cpf, telefone, animais.size());
    }
}
