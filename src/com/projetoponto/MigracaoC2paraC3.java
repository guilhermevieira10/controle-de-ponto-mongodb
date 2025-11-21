package com.projetoponto;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map; 


import org.bson.Document;
import org.bson.types.ObjectId;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.MongoException; 


import com.projetoponto.connection.ConexaoMongoDB;

public class MigracaoC2paraC3 {

    
    private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/controle_de_ponto";
    private static final String MYSQL_USER = "root";
    
    private static final String MYSQL_PASSWORD = "root"; 

    
    private static List<Document> funcionariosDocs = new ArrayList<>();
    private static List<Document> registrosDocs = new ArrayList<>();
    
    private static Map<Integer, ObjectId> mapaIdsFuncionarios = new HashMap<>(); // Corrigido: Usando a interface Map

    public static void main(String[] args) {
        System.out.println("Iniciando migração de C2 (MySQL) para C3 (MongoDB)...");
        
        
        boolean mySqlLidoComSucesso = false;
        try (Connection mysqlConn = DriverManager.getConnection(MYSQL_URL, MYSQL_USER, MYSQL_PASSWORD)) {
            
            System.out.println("Conectado ao MySQL. Lendo dados...");

            
            PreparedStatement psFunc = mysqlConn.prepareStatement("SELECT * FROM funcionarios");
            ResultSet rsFunc = psFunc.executeQuery();
            System.out.println("Lendo tabela 'funcionarios'...");
            while (rsFunc.next()) {
                int idAntigo = rsFunc.getInt("id");
                String nome = rsFunc.getString("nome");
                String cargo = rsFunc.getString("cargo");
                ObjectId idNovo = new ObjectId();
                mapaIdsFuncionarios.put(idAntigo, idNovo);
                Document doc = new Document("_id", idNovo).append("nome", nome).append("cargo", cargo);
                funcionariosDocs.add(doc);
            }
            System.out.println(funcionariosDocs.size() + " funcionários lidos.");
            rsFunc.close();
            psFunc.close();

           
            PreparedStatement psReg = mysqlConn.prepareStatement("SELECT * FROM registros_ponto");
            ResultSet rsReg = psReg.executeQuery();
            System.out.println("Lendo tabela 'registros_ponto'...");
            while (rsReg.next()) {
                int idFuncionarioAntigo = rsReg.getInt("id_funcionario");
                Timestamp dataHora = rsReg.getTimestamp("data_hora");
                String tipo = rsReg.getString("tipo");
                ObjectId idFuncionarioNovo = mapaIdsFuncionarios.get(idFuncionarioAntigo);
                if (idFuncionarioNovo != null) {
                    Document doc = new Document("id_funcionario", idFuncionarioNovo)
                                       .append("data_hora", dataHora)
                                       .append("tipo", tipo);
                    registrosDocs.add(doc);
                }
            }
            System.out.println(registrosDocs.size() + " registros de ponto lidos.");
            rsReg.close();
            psReg.close();
            
            mySqlLidoComSucesso = true; 
            System.out.println("Desconectado do MySQL.");

        } catch (SQLException e) {
            System.out.println("ERRO DE SQL (MySQL): Falha ao ler o banco de dados C2.");
            System.out.println("Verifique se o MySQL está rodando e se a senha em 'MYSQL_PASSWORD' está correta.");
            e.printStackTrace();
        }

  
        if (mySqlLidoComSucesso) {
            try {
                System.out.println("Conectando ao MongoDB...");
                MongoDatabase mongoDB = ConexaoMongoDB.getConexao();

                mongoDB.getCollection("funcionarios").drop();
                mongoDB.getCollection("registros_ponto").drop();
                System.out.println("Coleções antigas do MongoDB limpas (dropadas).");

                mongoDB.createCollection("funcionarios");
                mongoDB.createCollection("registros_ponto");

                if (!funcionariosDocs.isEmpty()) {
                    mongoDB.getCollection("funcionarios").insertMany(funcionariosDocs);
                    System.out.println(funcionariosDocs.size() + " documentos inseridos em 'funcionarios'.");
                }
                if (!registrosDocs.isEmpty()) {
                    mongoDB.getCollection("registros_ponto").insertMany(registrosDocs);
                    System.out.println(registrosDocs.size() + " documentos inseridos em 'registros_ponto'.");
                }

                ConexaoMongoDB.fecharConexao();
                System.out.println("\n--- MIGRAÇÃO CONCLUÍDA COM SUCESSO! ---");

            } catch (MongoException e) {
                System.out.println("ERRO GERAL (MongoDB/Java): Falha na migração para o MongoDB.");
                System.out.println("Verifique se o MongoDB está rodando.");
                e.printStackTrace();
            }
        } else {
            System.out.println("Migração abortada devido a erro na leitura do MySQL.");
        }
    }
}