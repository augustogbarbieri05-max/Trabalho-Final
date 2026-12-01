package model;

import exception.ValorInvalidoException;

public class Categoria {
    private int id;
    private String nome;
    private String tipoPermitido; // "RECEITA", "DESPESA" ou "AMBOS"

    public Categoria(int id, String nome, String tipoPermitido) throws ValorInvalidoException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValorInvalidoException("O nome da categoria não pode ser vazio.");
        }
        this.id = id;
        this.nome = nome.trim();
        this.tipoPermitido = (tipoPermitido == null || tipoPermitido.trim().isEmpty()) ? "AMBOS" : tipoPermitido.trim().toUpperCase();
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) throws ValorInvalidoException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValorInvalidoException("O nome da categoria não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public String getTipoPermitido() {
        return tipoPermitido;
    }

    public void setTipoPermitido(String tipoPermitido) {
        this.tipoPermitido = tipoPermitido;
    }

    @Override
    public String toString() {
        return this.nome;
    }
}
