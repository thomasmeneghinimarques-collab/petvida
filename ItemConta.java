package modelo;

/**
 * Linha da conta do tutor. Parte de uma COMPOSIÇÃO com ContaTutor:
 * o construtor não é público, então só a ContaTutor (mesmo pacote) cria itens,
 * e o item não existe fora da conta.
 */
public class ItemConta {

    private final String descricao;
    private final double valor;

    ItemConta(String descricao, double valor) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descrição do item é obrigatória.");
        }
        if (valor < 0) {
            throw new IllegalArgumentException("Valor do item não pode ser negativo.");
        }
        this.descricao = descricao;
        this.valor = valor;
    }

    public String getDescricao() { return descricao; }
    public double getValor() { return valor; }

    @Override
    public String toString() {
        return String.format("%-45s R$ %8.2f", descricao, valor);
    }
}
