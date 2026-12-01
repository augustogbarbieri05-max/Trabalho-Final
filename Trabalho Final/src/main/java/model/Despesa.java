package model;

import exception.ValorInvalidoException;
import java.time.LocalDate;

public class Despesa extends Movimentacao {
    private String formaPagamento;
    private boolean pago;

    public Despesa(int id, String descricao, double valor, LocalDate data, Categoria categoria, String formaPagamento, boolean pago) throws ValorInvalidoException {
        super(id, descricao, valor, data, categoria);
        setFormaPagamento(formaPagamento);
        this.pago = pago;
    }

    @Override
    public double calcularImpactoSaldo() {
        return pago ? -getValor() : 0.0;
    }

    @Override
    public String getTipoDescricao() {
        return "Despesa";
    }

    @Override
    public String getDetalheEspecifico() {
        return formaPagamento + (pago ? " (Pago)" : " (Pendente)");
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = (formaPagamento == null || formaPagamento.trim().isEmpty())
                ? "Não informada"
                : formaPagamento.trim();
    }

    public boolean isPago() {
        return pago;
    }

    public void setPago(boolean pago) {
        this.pago = pago;
    }
}