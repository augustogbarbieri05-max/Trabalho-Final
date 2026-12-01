package model;

import exception.ValorInvalidoException;
import java.time.LocalDate;

public final class Receita extends Movimentacao {
    private String fontePagadora;

    public Receita(int id, String descricao, double valor, LocalDate data, Categoria categoria, String fontePagadora) throws ValorInvalidoException {
        super(id, descricao, valor, data, categoria);
        setFontePagadora(fontePagadora);
    }

    @Override
    public double calcularImpactoSaldo() {
        return getValor();
    }

    @Override
    public String getTipoDescricao() {
        return "Receita";
    }

    @Override
    public String getDetalheEspecifico() {
        return "Fonte: " + fontePagadora;
    }

    public String getFontePagadora() {
        return fontePagadora;
    }

    public void setFontePagadora(String fontePagadora) {
        this.fontePagadora = (fontePagadora == null || fontePagadora.trim().isEmpty())
                ? "Não informada"
                : fontePagadora.trim();
    }
}