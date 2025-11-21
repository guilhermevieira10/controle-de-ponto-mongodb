package com.projetoponto.reports;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.AggregateIterable;
import org.bson.Document;
import org.bson.types.ObjectId;


import java.sql.Timestamp; 
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;


import com.projetoponto.connection.ConexaoMongoDB;
import com.projetoponto.model.Funcionario;

public class RelatoriosController {

    
    private static class ParDeHoras {
        String entrada = "---";
        String saida = "---";
    }

   
    public void gerarRelatorioDetalhadoDePontos() {
        System.out.println("\n--- RELATÓRIO: DETALHES DE TODOS OS REGISTROS DE PONTO (MongoDB) ---");
        System.out.println("+----+---------------------+---------+--------------------------------+");
        System.out.println("| ID | DATA/HORA           | TIPO    | FUNCIONÁRIO                    |");
        System.out.println("+----+---------------------+---------+--------------------------------+");

        try {
            MongoDatabase db = ConexaoMongoDB.getConexao();
            MongoCollection<Document> colecaoRegistros = db.getCollection("registros_ponto");

            
            AggregateIterable<Document> resultado = colecaoRegistros.aggregate(Arrays.asList(
                
                new Document("$lookup",
                    new Document("from", "funcionarios")       
                    .append("localField", "id_funcionario")  
                    .append("foreignField", "_id")           
                    .append("as", "dados_funcionario")),  
                
              
                new Document("$unwind", "$dados_funcionario"),
                
             
                new Document("$sort", new Document("data_hora", -1)) 
            ));

            DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

            for (Document doc : resultado) {
                ObjectId id = doc.getObjectId("_id");
              
                Date dataHoraDate = doc.getDate("data_hora");
                LocalDateTime dataHora = new Timestamp(dataHoraDate.getTime()).toLocalDateTime();
                String tipo = doc.getString("tipo");
                
               
                Document funcDoc = (Document) doc.get("dados_funcionario");
                String nomeFuncionario = funcDoc.getString("nome");

                System.out.printf("| %-2s | %-19s | %-7s | %-30s |\n", 
                                  id.toString().substring(0, 2), 
                                  dataHora.format(formatador), 
                                  tipo, 
                                  nomeFuncionario);
            }

        } catch (Exception e) {
            System.out.println("ERRO: Falha ao gerar relatório detalhado (MongoDB).");
            e.printStackTrace();
        }
        System.out.println("+----+---------------------+---------+--------------------------------+\n");
    }

    
    public void gerarRelatorioDeContagemPorFuncionario() {
        System.out.println("\n--- RELATÓRIO: TOTAL DE REGISTROS POR FUNCIONÁRIO (MongoDB) ---");
        System.out.println("+--------------------------------+-----------------+");
        System.out.println("| NOME DO FUNCIONÁRIO            | TOTAL REGISTROS |");
        System.out.println("+--------------------------------+-----------------+");

        try {
            MongoDatabase db = ConexaoMongoDB.getConexao();
            MongoCollection<Document> colecaoFuncionarios = db.getCollection("funcionarios");

            
            AggregateIterable<Document> resultado = colecaoFuncionarios.aggregate(Arrays.asList(
               
                new Document("$lookup",
                    new Document("from", "registros_ponto")
                    .append("localField", "_id")
                    .append("foreignField", "id_funcionario")
                    .append("as", "registros")),
                
             
                new Document("$project",
                    new Document("nome", 1) 
                    .append("total_registros", new Document("$size", "$registros"))), // $size conta os itens no array 'registros'
                
              
                new Document("$sort", new Document("nome", 1)) 
            ));

            for (Document doc : resultado) {
                String nomeFuncionario = doc.getString("nome");
                int totalRegistros = doc.getInteger("total_registros");

                System.out.printf("| %-30s | %-15d |\n", nomeFuncionario, totalRegistros);
            }

        } catch (Exception e) {
            System.out.println("ERRO: Falha ao gerar relatório de contagem (MongoDB).");
            e.printStackTrace();
        }
        System.out.println("+--------------------------------+-----------------+\n");
    }


   
    public void gerarRelatorioMensalFuncionario(Funcionario funcionario, int ano, int mes) {
        System.out.println("\n--- FOLHA DE PONTO MENSAL (MongoDB) ---");
        System.out.println("Funcionário: " + funcionario.getNome());
        System.out.println("Mês/Ano....: " + String.format("%02d", mes) + "/" + ano);
        System.out.println("+------------+----------+----------+");
        System.out.println("| DIA        | ENTRADA  | SAÍDA    |");
        System.out.println("+------------+----------+----------+");

        LocalDate inicioMes = LocalDate.of(ano, mes, 1);
        LocalDate fimMes = inicioMes.plusMonths(1);

        try {
            MongoDatabase db = ConexaoMongoDB.getConexao();
            MongoCollection<Document> colecaoRegistros = db.getCollection("registros_ponto");

            
            Document filtro = new Document("id_funcionario", funcionario.getId())
                                .append("data_hora", new Document("$gte", Timestamp.valueOf(inicioMes.atStartOfDay()))
                                                    .append("$lt", Timestamp.valueOf(fimMes.atStartOfDay())));
            
            Document ordenacao = new Document("data_hora", 1);

            Map<Integer, ParDeHoras> registrosDoMes = new HashMap<>();
            DateTimeFormatter formatadorHora = DateTimeFormatter.ofPattern("HH:mm:ss");

          
            for (Document doc : colecaoRegistros.find(filtro).sort(ordenacao)) {
                Date dataHoraDate = doc.getDate("data_hora");
                LocalDateTime dataHora = new Timestamp(dataHoraDate.getTime()).toLocalDateTime();
                
                int dia = dataHora.getDayOfMonth();
                String horaFormatada = dataHora.format(formatadorHora);
                String tipo = doc.getString("tipo");

                ParDeHoras par = registrosDoMes.computeIfAbsent(dia, k -> new ParDeHoras());

                if (tipo.equalsIgnoreCase("Entrada")) {
                    par.entrada = horaFormatada;
                } else if (tipo.equalsIgnoreCase("Saída")) {
                    par.saida = horaFormatada;
                }
            }
    
            
            int diasNoMes = YearMonth.of(ano, mes).lengthOfMonth();
            DateTimeFormatter formatadorDia = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            for (int dia = 1; dia <= diasNoMes; dia++) {
                LocalDate dataAtual = LocalDate.of(ano, mes, dia);
                ParDeHoras par = registrosDoMes.getOrDefault(dia, new ParDeHoras());
                System.out.printf("| %-10s | %-8s | %-8s |\n", dataAtual.format(formatadorDia), par.entrada, par.saida);
            }

        } catch (Exception e) {
            System.out.println("ERRO: Falha ao gerar relatório mensal (MongoDB).");
            e.printStackTrace();
            return;
        }
        System.out.println("+------------+----------+----------+\n");
    }
}