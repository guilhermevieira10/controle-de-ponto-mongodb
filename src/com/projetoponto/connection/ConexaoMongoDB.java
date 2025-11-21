package com.projetoponto.connection;

import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class ConexaoMongoDB {

 
    private static final String CONNECTION_STRING = "mongodb://localhost:27017";

   
    private static final String DATABASE_NAME = "controle_de_ponto";

   
    private static MongoClient mongoClient = null;

  
    public static MongoDatabase getConexao() {
        try {
            
            if (mongoClient == null) {
               
                mongoClient = MongoClients.create(CONNECTION_STRING);
            }
            
            
            return mongoClient.getDatabase(DATABASE_NAME);

        } catch (MongoException e) {
           
            System.out.println("ERRO: Falha ao tentar conectar com o MongoDB.");
            e.printStackTrace(); 
            return null; 
        }
    }

   
    public static void fecharConexao() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("Conexão com o MongoDB fechada.");
        }
    }
}