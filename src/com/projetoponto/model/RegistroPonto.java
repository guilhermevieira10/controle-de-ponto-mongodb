package com.projetoponto.model;

import java.time.LocalDateTime;

import org.bson.types.ObjectId; 

public class RegistroPonto {

    private ObjectId id; 
    private LocalDateTime dataHora;
    private String tipo;

    
    private ObjectId idFuncionario;

    
    public RegistroPonto() {
    }

    
    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public ObjectId getIdFuncionario() {
        return idFuncionario;
    }

    public void setIdFuncionario(ObjectId idFuncionario) {
        this.idFuncionario = idFuncionario;
    }

    @Override
    public String toString() {
        return "RegistroPonto{" +
               "id=" + id +
               ", dataHora=" + dataHora +
               ", tipo='" + tipo + '\'' +
               ", idFuncionario=" + idFuncionario +
               '}';
    }
}