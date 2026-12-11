package br.unitins.lojaguitarra.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;

import jakarta.ws.rs.BadRequestException;

@JsonFormat (shape = Shape.OBJECT)
public enum Perfil {
    ADM(1, "Administrador"),
    LUTHIER(2, "Luthier"),
    CLIENTE(3, "Cliente");
   
    private final int id;
    private final String nome;

    private Perfil(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public int getId() {
        return id;
    }
    
    public String getNome() {
        return nome;
    }

    public static Perfil valueOf(int id) {
        for (Perfil perfil : Perfil.values()) {
            if (perfil.getId() == id)
                return perfil;
        }
        throw new BadRequestException("Perfil inválido." + id);
    }
}
