package projetos;

// Compra.java
import java.util.ArrayList;
import java.util.List;

public class Compra {
    private List<Produto> produtos = new ArrayList<>();

    public void adicionarProduto(Produto produto) {
        produtos.add(produto);
    }

    public List<Produto> getProdutos() {
        return produtos;
    }

    public double calcularTotal() {
        double total = 0;
        for (Produto p : produtos) {
            total += p.getPreco();
        }
        return total;
    }

    public boolean isVazia() {
        return produtos.isEmpty();
    }
}
