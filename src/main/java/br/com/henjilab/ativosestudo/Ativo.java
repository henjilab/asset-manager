package br.com.henjilab.ativosestudo;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Ativo {
    @Id
    @GeneratedValue
    private Long id;
    private String patrimonio;
    private String categoria;
    private String marca;
    private String modelo;
    private String local;
    private String responsavel;

    public Ativo(String patrimonio, String categoria, String marca, String modelo, String local, String responsavel) {
        this.patrimonio = patrimonio;
        this.categoria = categoria;
        this.marca = marca;
        this.modelo = modelo;
        this.local = local;
        this.responsavel = responsavel;
    }

    public Ativo() {
    }
}
