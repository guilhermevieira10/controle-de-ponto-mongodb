package com.projetoponto.model;


import org.bson.types.ObjectId;

public class Funcionario {

  
    private ObjectId id;
    private String nome;
    private String cargo;

    
    public Funcionario() {
    }

    public Funcionario(String nome, String cargo) {
        this.nome = nome;
        this.cargo = cargo;
    }

   
    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    @Override
    public String toString() {
        return "Funcionario{" +
               "id=" + id +
               ", nome='" + nome + '\'' +
               ", cargo='" + cargo + '\'' +
               '}';
    }
}