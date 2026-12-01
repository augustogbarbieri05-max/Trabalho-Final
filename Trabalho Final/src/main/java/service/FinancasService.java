package service;

import exception.ValorInvalidoException;
import java.util.ArrayList;
import java.util.List;
import model.Categoria;
import model.Despesa;
import model.Movimentacao;
import model.Receita;

public class FinancasService {
    private final List<Movimentacao> movimentacoes;
    private final List<Categoria> categorias;
    private int proximoIdMovimentacao = 1;
    private int proximoIdCategoria = 1;

    public FinancasService() {
        this.movimentacoes = new ArrayList<>();
        this.categorias = new ArrayList<>();
        inicializarCategoriasPadrao();
    }

    private void inicializarCategoriasPadrao() {
        try {
            cadastrarCategoria("Salário", "RECEITA");
            cadastrarCategoria("Renda Extra", "RECEITA");
            cadastrarCategoria("Alimentação", "DESPESA");
            cadastrarCategoria("Transporte", "DESPESA");
            cadastrarCategoria("Moradia", "DESPESA");
            cadastrarCategoria("Lazer", "DESPESA");
        } catch (ValorInvalidoException ignored) {
            // Valores padrão válidos
        }
    }

    public void cadastrarCategoria(String nome, String tipo) throws ValorInvalidoException {
        categorias.add(new Categoria(proximoIdCategoria++, nome, tipo));
    }

    public List<Categoria> listarCategorias() {
        return categorias;
    }

    public int gerarProximoId() {
        return proximoIdMovimentacao++;
    }

    public void adicionarMovimentacao(Movimentacao m) throws ValorInvalidoException {
        if (m == null) {
            throw new ValorInvalidoException("Movimentação inválida.");
        }
        movimentacoes.add(m);
    }

    public List<Movimentacao> listarTodas() {
        return movimentacoes;
    }

    public List<Movimentacao> filtrarPorTipo(String filtro) {
        List<Movimentacao> resultado = new ArrayList<>();
        for (Movimentacao m : movimentacoes) {
            if ("Todas".equalsIgnoreCase(filtro) || m.getTipoDescricao().equalsIgnoreCase(filtro)) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    public Movimentacao buscarPorId(int id) {
        for (Movimentacao m : movimentacoes) {
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
    }

    public boolean atualizarMovimentacao(int id, Movimentacao novaMovimentacao) {
        for (int i = 0; i < movimentacoes.size(); i++) {
            if (movimentacoes.get(i).getId() == id) {
                movimentacoes.set(i, novaMovimentacao);
                return true;
            }
        }
        return false;
    }

    public boolean removerMovimentacao(int id) {
        return movimentacoes.removeIf(m -> m.getId() == id);
    }

    public double calcularSaldoAtual() {
        double saldo = 0.0;
        for (Movimentacao m : movimentacoes) {
            saldo += m.calcularImpactoSaldo();
        }
        return saldo;
    }

    public double calcularTotalReceitas() {
        double total = 0.0;
        for (Movimentacao m : movimentacoes) {
            if (m instanceof Receita) {
                total += m.getValor();
            }
        }
        return total;
    }

    public double calcularTotalDespesasPagas() {
        double total = 0.0;
        for (Movimentacao m : movimentacoes) {
            if (m instanceof Despesa && ((Despesa) m).isPago()) {
                total += m.getValor();
            }
        }
        return total;
    }
}