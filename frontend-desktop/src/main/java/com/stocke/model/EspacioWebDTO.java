package com.stocke.model;

import java.util.ArrayList;
import java.util.List;

public class EspacioWebDTO {
    public int id;
    public String nombre;
    public String tipo;
    public int cupo;
    public List<LoteWebDTO> lotes;

    public EspacioWebDTO(int id, String nombre, String tipo, int cupo) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.cupo = cupo;
        this.lotes = new ArrayList<>();
    }

    public void agregarLote(LoteWebDTO lote) {
        this.lotes.add(lote);
    }
}