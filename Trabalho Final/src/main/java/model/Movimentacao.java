package model;

import exception.ValorInvalidoException;
import java.time.LocalDate;

public abstract class Movimentacao implements Calculavel {
    private int id;
    private String descricao;
    private double valor;
    private LocalDate data;
    private Categoria categoria;

    public Movimentacao(int id, String descricao, double valor, LocalDate data, Categoria categoria) throws ValorInvalidoException {
        setId(id);
        setDescricao(descricao);
        setValor(valor);
        setData(data);
        setCategoria(categoria);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) throws ValorInvalidoException {
        if (id <= 0) {
            throw new ValorInvalidoException("O ID da movimentação deve ser maior que zero.");
        }
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) throws ValorInvalidoException {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new ValorInvalidoException("A descrição não pode ser vazia.");
        }
        this.descricao = descricao.trim();
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) throws ValorInvalidoException {
        if (valor <= 0) {
            throw new ValorInvalidoException("O valor da movimentação deve ser maior que zero.");
        }
        this.valor = valor;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) throws ValorInvalidoException {
        if (data == null) {
            throw new ValorInvalidoException("A data da movimentação não pode ser nula.");
        }
        this.data = data;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) throws ValorInvalidoException {
        if (categoria == null) {
            throw new ValorInvalidoException("Selecione uma categoria válida.");
        }
        this.categoria = categoria;
    }
}