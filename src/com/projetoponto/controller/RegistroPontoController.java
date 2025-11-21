package com.projetoponto.controller;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.result.DeleteResult;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import com.projetoponto.connection.ConexaoMongoDB;

public class RegistroPontoController {

 
    public void registrarPonto(ObjectId idFuncionario, LocalDateTime dataHora, String tipo) {
        try {
            MongoDatabase db = ConexaoMongoDB.getConexao();
            MongoCollection<Document> colecaoRegistros = db.getCollection("registros_ponto");

           
            Document docRegistro = new Document("id_funcionario", idFuncionario)
                                       .append("data_hora", Timestamp.valueOf(dataHora))
                                       .append("tipo", tipo);

            
            colecaoRegistros.insertOne(docRegistro);

            System.out.println("SUCESSO: Ponto de '" + tipo + "' registrado para o funcionário ID " + idFuncionario + "!");

        } catch (Exception e) {
            System.out.println("ERRO: Falha ao registrar o ponto no MongoDB.");
            e.printStackTrace();
        }
    }

   
    public boolean removerRegistrosPorFuncionario(ObjectId idFuncionario) {
        try {
            MongoDatabase db = ConexaoMongoDB.getConexao();
            MongoCollection<Document> colecaoRegistros = db.getCollection("registros_ponto");

           
            Document filtro = new Document("id_funcionario", idFuncionario);

            
            DeleteResult resultado = colecaoRegistros.deleteMany(filtro);

            System.out.println("SUCESSO: " + resultado.getDeletedCount() + " registros de ponto do funcionário ID " + idFuncionario + " foram removidos.");
            return true;

        } catch (Exception e) {
            System.out.println("ERRO: Falha ao remover registros de ponto do funcionário ID " + idFuncionario + ".");
            e.printStackTrace();
            return false;
        }
    }
}