package com.projetoponto.controller;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.types.ObjectId;


import java.util.ArrayList;
import java.util.List;

import com.projetoponto.connection.ConexaoMongoDB;
import com.projetoponto.model.Funcionario;

import static com.mongodb.client.model.Filters.eq;


public class FuncionarioController {

    public ObjectId adicionarFuncionario(Funcionario funcionario) {
        try {
            MongoDatabase db = ConexaoMongoDB.getConexao();
            MongoCollection<Document> colecaoFuncionarios = db.getCollection("funcionarios");

            Document docFuncionario = new Document("nome", funcionario.getNome())
                                          .append("cargo", funcionario.getCargo());

            
            colecaoFuncionarios.insertOne(docFuncionario);

            ObjectId idGerado = docFuncionario.getObjectId("_id");
            
            System.out.println("SUCESSO: Funcionário '" + funcionario.getNome() + "' cadastrado com o ID: " + idGerado);
            return idGerado;

        } catch (Exception e) {
            System.out.println("ERRO: Falha ao cadastrar funcionário no MongoDB.");
            e.printStackTrace();
            return null;
        }
    }

    
    public List<Funcionario> listarFuncionarios() {
        List<Funcionario> funcionarios = new ArrayList<>();
        try {
            MongoDatabase db = ConexaoMongoDB.getConexao();
            MongoCollection<Document> colecaoFuncionarios = db.getCollection("funcionarios");

            for (Document doc : colecaoFuncionarios.find()) {
                Funcionario func = new Funcionario();
                func.setId(doc.getObjectId("_id"));
                func.setNome(doc.getString("nome"));
                func.setCargo(doc.getString("cargo"));
                funcionarios.add(func);
            }
        } catch (Exception e) {
            System.out.println("ERRO: Falha ao listar funcionários do MongoDB.");
            e.printStackTrace();
        }
        return funcionarios;
    }

   
    public void atualizarFuncionario(Funcionario funcionario) {
        try {
            MongoDatabase db = ConexaoMongoDB.getConexao();
            MongoCollection<Document> colecaoFuncionarios = db.getCollection("funcionarios");

            Document filtro = new Document("_id", funcionario.getId());
            Document dadosAtualizacao = new Document("$set", 
                                                new Document("nome", funcionario.getNome())
                                                      .append("cargo", funcionario.getCargo()));

            UpdateResult resultado = colecaoFuncionarios.updateOne(filtro, dadosAtualizacao);

            if (resultado.getModifiedCount() > 0) {
                System.out.println("SUCESSO: Funcionário atualizado!");
            } else {
                System.out.println("AVISO: Nenhum funcionário encontrado com o ID fornecido.");
            }
        } catch (Exception e) {
            System.out.println("ERRO: Falha ao atualizar funcionário no MongoDB.");
            e.printStackTrace();
        }
    }

  
     public Funcionario buscarFuncionarioPorId(ObjectId id) {
        try {
            MongoDatabase db = ConexaoMongoDB.getConexao();
            MongoCollection<Document> colecaoFuncionarios = db.getCollection("funcionarios");

            Document filtro = new Document("_id", id);
            Document doc = colecaoFuncionarios.find(filtro).first();

            if (doc != null) {
                Funcionario func = new Funcionario();
                func.setId(doc.getObjectId("_id"));
                func.setNome(doc.getString("nome"));
                func.setCargo(doc.getString("cargo"));
                return func;
            }
        } catch (Exception e) {
            System.out.println("ERRO: Falha ao buscar funcionário por ID no MongoDB.");
            e.printStackTrace();
        }
        return null;
    }

    
    public boolean tentarRemoverFuncionario(ObjectId id) {
        try {
            MongoDatabase db = ConexaoMongoDB.getConexao();
            MongoCollection<Document> colecaoRegistros = db.getCollection("registros_ponto");

            Document filtroRegistros = new Document("id_funcionario", id);
            long contagem = colecaoRegistros.countDocuments(filtroRegistros);

            if (contagem > 0) {
                System.out.println("AVISO: Este funcionário possui " + contagem + " registros de ponto associados.");
                return false; 
            }

            MongoCollection<Document> colecaoFuncionarios = db.getCollection("funcionarios");
            Document filtroFuncionario = new Document("_id", id);
            DeleteResult resultado = colecaoFuncionarios.deleteOne(filtroFuncionario);

            if (resultado.getDeletedCount() > 0) {
                System.out.println("SUCESSO: Funcionário removido!");
                return true;
            } else {
                System.out.println("AVISO: Nenhum funcionário encontrado com o ID fornecido.");
                return false;
            }
        } catch (Exception e) {
            System.out.println("ERRO: Falha ao remover funcionário no MongoDB.");
            e.printStackTrace();
            return false;
        }
    }

    
    public boolean forcarRemocaoFuncionario(ObjectId id) {
        try {
            MongoDatabase db = ConexaoMongoDB.getConexao();
            MongoCollection<Document> colecaoFuncionarios = db.getCollection("funcionarios");
            
            Document filtro = new Document("_id", id);
            DeleteResult resultado = colecaoFuncionarios.deleteOne(filtro);
            
            return resultado.getDeletedCount() > 0;
        } catch (Exception e) {
            System.out.println("ERRO: Falha ao forçar a remoção do funcionário no MongoDB.");
            e.printStackTrace();
            return false;
        }
    }
}