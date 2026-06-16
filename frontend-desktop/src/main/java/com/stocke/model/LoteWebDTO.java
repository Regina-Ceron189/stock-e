package com.stocke.model;

public class LoteWebDTO {
    public String categoria;
    public int funcionales;
    public int danados;

    public LoteWebDTO(String categoria, int funcionales, int danados) {
        this.categoria = categoria;
        this.funcionales = funcionales;
        this.danados = danados;
    }
}