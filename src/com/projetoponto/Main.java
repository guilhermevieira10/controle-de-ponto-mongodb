package com.projetoponto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.mongodb.client.MongoDatabase;
import org.bson.types.ObjectId;

import com.projetoponto.connection.ConexaoMongoDB;
import com.projetoponto.controller.FuncionarioController;
import com.projetoponto.controller.RegistroPontoController;
import com.projetoponto.model.Funcionario;
import com.projetoponto.reports.RelatoriosController;
import com.projetoponto.utils.Menu;
import com.projetoponto.utils.SplashScreen;

public class Main {

    
    private static List<Funcionario> funcionariosListados = new ArrayList<>();

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        FuncionarioController funcionarioController = new FuncionarioController();
        RegistroPontoController registroPontoController = new RegistroPontoController();
        RelatoriosController relatoriosController = new RelatoriosController();

      
        long totalFuncionariosLong = 0;
        long totalRegistrosLong = 0;
        try {
            MongoDatabase db = ConexaoMongoDB.getConexao();
            if (db != null) {
                totalFuncionariosLong = db.getCollection("funcionarios").countDocuments();
                totalRegistrosLong = db.getCollection("registros_ponto").countDocuments();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        SplashScreen.mostrar((int)totalFuncionariosLong, (int)totalRegistrosLong);

        
        while (true) {
            Menu.mostrarMenuPrincipal();
            int opcao = -1;
            try {
                opcao = scanner.nextInt();
            } catch (Exception e) {
                System.out.println("ERRO: Por favor, digite um número válido.");
            } finally {
                scanner.nextLine();
            }

            switch (opcao) {
                case 1: 
                    
                    String continuarCadastro;
                    do {
                        System.out.println("\n--- Cadastro de Novo Funcionário ---");
                        System.out.print("Digite o nome: ");
                        String nome = scanner.nextLine();
                        System.out.print("Digite o cargo: ");
                        String cargo = scanner.nextLine();
                        Funcionario novoFunc = new Funcionario();
                        novoFunc.setNome(nome);
                        novoFunc.setCargo(cargo);
                        funcionarioController.adicionarFuncionario(novoFunc);
                        System.out.print("\nDeseja cadastrar outro funcionário? (S/N): ");
                        continuarCadastro = scanner.nextLine();
                    } while (continuarCadastro.equalsIgnoreCase("S"));
                    break;

                case 2: 
                    String continuarAtualizacao;
                    do {
                        System.out.println("\n--- Atualizar Funcionário ---");
                        
                        if (!listarFuncionariosParaUsuario(funcionarioController)) break; // Se não há funcionários, sai

                       
                        System.out.print("Digite o NÚMERO da lista do funcionário que deseja atualizar (ou 0 para cancelar): ");
                        int indiceAtualizar = scanner.nextInt();
                        scanner.nextLine();
                        
                        if (indiceAtualizar == 0) break; 

                        
                        Funcionario funcParaAtualizar = getFuncionarioFromList(indiceAtualizar);
                        if (funcParaAtualizar == null) {
                            System.out.println("ERRO: Número da lista inválido.");
                            continuarAtualizacao = "S"; continue;
                        }

                        System.out.print("Digite o novo nome (atual: " + funcParaAtualizar.getNome() + "): ");
                        String novoNome = scanner.nextLine();
                        System.out.print("Digite o novo cargo (atual: " + funcParaAtualizar.getCargo() + "): ");
                        String novoCargo = scanner.nextLine();
                        
                        funcParaAtualizar.setNome(novoNome);
                        funcParaAtualizar.setCargo(novoCargo);

                        
                        funcionarioController.atualizarFuncionario(funcParaAtualizar);
                        
                        System.out.println("\n--- Dados Atualizados do Funcionário ---");
                        System.out.println("ID...: " + funcParaAtualizar.getId());
                        System.out.println("Nome.: " + funcParaAtualizar.getNome());
                        System.out.println("Cargo: " + funcParaAtualizar.getCargo());

                        System.out.print("\nDeseja atualizar outro funcionário? (S/N): ");
                        continuarAtualizacao = scanner.nextLine();
                    } while (continuarAtualizacao.equalsIgnoreCase("S"));
                    break;

                case 3: 
                    String continuarRemocao;
                    do {
                        System.out.println("\n--- Remover Funcionário ---");
                        if (!listarFuncionariosParaUsuario(funcionarioController)) break;

                        System.out.print("Digite o NÚMERO da lista do funcionário que deseja remover (ou 0 para cancelar): ");
                        int indiceRemover = scanner.nextInt();
                        scanner.nextLine();

                        if (indiceRemover == 0) break; 
                        
                        Funcionario funcParaRemover = getFuncionarioFromList(indiceRemover);
                        if (funcParaRemover == null) {
                            System.out.println("ERRO: Número da lista inválido.");
                            continuarRemocao = "S"; continue;
                        }
                        
                        ObjectId idRemover = funcParaRemover.getId(); 

                        System.out.print("Tem certeza que deseja remover o funcionário '" + funcParaRemover.getNome() + "' (ID: " + idRemover + ")? (S/N): ");
                        String confirmacao = scanner.nextLine();
                        
                        if (confirmacao.equalsIgnoreCase("S")) {
                            boolean podeRemoverDireto = funcionarioController.tentarRemoverFuncionario(idRemover);
                            if (!podeRemoverDireto) {
                                System.out.print("Este funcionário possui registros de ponto. Deseja remover TODOS os registros associados para poder excluir o funcionário? (S/N): ");
                                String confirmacaoExcluirFilhos = scanner.nextLine();
                                if (confirmacaoExcluirFilhos.equalsIgnoreCase("S")) {
                                    boolean filhosRemovidos = registroPontoController.removerRegistrosPorFuncionario(idRemover);
                                    if (filhosRemovidos) {
                                        boolean paiRemovido = funcionarioController.forcarRemocaoFuncionario(idRemover);
                                        if (paiRemovido) {
                                            System.out.println("SUCESSO: Funcionário e seus registros de ponto foram removidos!");
                                        } else { System.out.println("ERRO INESPERADO: Falha ao remover o funcionário após remover os registros."); }
                                    } else { System.out.println("ERRO: Falha ao remover os registros de ponto associados. Remoção do funcionário cancelada."); }
                                } else { System.out.println("Remoção cancelada pelo usuário."); }
                            }
                        } else { System.out.println("Remoção cancelada pelo usuário."); }
                        
                        System.out.print("\nDeseja tentar remover outro funcionário? (S/N): ");
                        continuarRemocao = scanner.nextLine();
                    } while (continuarRemocao.equalsIgnoreCase("S"));
                    break;

                case 4: 
                    listarFuncionariosParaUsuario(funcionarioController);
                    break;
                    
                case 5: 
                    String continuarRegistro;
                    do {
                        System.out.println("\n--- Registrar Ponto ---");
                        if (!listarFuncionariosParaUsuario(funcionarioController)) break;
                        
                        System.out.print("Digite o NÚMERO da lista do funcionário (ou 0 para cancelar): ");
                        int indicePonto = scanner.nextInt();
                        scanner.nextLine();
                        
                         if (indicePonto == 0) break;
                         
                        Funcionario funcPonto = getFuncionarioFromList(indicePonto);
                        if (funcPonto == null) {
                            System.out.println("ERRO: Número da lista inválido.");
                            continuarRegistro = "S"; continue;
                        }
                        
                        ObjectId idFuncPonto = funcPonto.getId();
                        
                        System.out.print("Digite a data e hora do ponto (formato dd/MM/yyyy HH:mm): ");
                        String dataHoraStr = scanner.nextLine();
                        
                        String tipoRegistro = "";
                        while (true) {
                            System.out.print("Digite o tipo do registro (1 - Entrada / 2 - Saída): ");
                            int tipoInput = scanner.nextInt();
                            scanner.nextLine();
                            if (tipoInput == 1) { tipoRegistro = "Entrada"; break; }
                            else if (tipoInput == 2) { tipoRegistro = "Saída"; break; }
                            else { System.out.println("Opção inválida! Digite 1 ou 2."); }
                        }
                        
                        try {
                            DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                            LocalDateTime dataHora = LocalDateTime.parse(dataHoraStr, formatador);
                            registroPontoController.registrarPonto(idFuncPonto, dataHora, tipoRegistro);
                        } catch (DateTimeParseException e) {
                            System.out.println("ERRO: Formato de data/hora inválido. Use dd/MM/yyyy HH:mm");
                        }
                        
                        System.out.print("\nDeseja registrar outro ponto? (S/N): ");
                        continuarRegistro = scanner.nextLine();
                    } while (continuarRegistro.equalsIgnoreCase("S"));
                    break;

                case 6: // Ver Relatórios
                    executarSubmenuRelatorios(scanner, relatoriosController, funcionarioController);
                    break;
                    
                case 0: // Sair
                    System.out.println("\nSaindo do sistema... Obrigado por utilizar!");
                    ConexaoMongoDB.fecharConexao();
                    scanner.close();
                    return;
                    
                default:
                    System.out.println("\nERRO: Opção inválida! Por favor, tente novamente.");
                    break;
            }
        }
    }

   
    private static boolean listarFuncionariosParaUsuario(FuncionarioController controller) {
        
        funcionariosListados = controller.listarFuncionarios();
        
        if (funcionariosListados.isEmpty()) {
            System.out.println("Nenhum funcionário cadastrado no sistema.");
            return false;
        }
        
        System.out.println("\nFuncionários Cadastrados:");
        System.out.println("+-----+--------------------------+--------------------------------+");
        System.out.println("| Nº  | NOME                     | CARGO                          |");
        System.out.println("+-----+--------------------------+--------------------------------+");
        
       
        for (int i = 0; i < funcionariosListados.size(); i++) {
            Funcionario f = funcionariosListados.get(i);
          
            System.out.printf("| %-3d | %-24s | %-30s |\n", (i + 1), f.getNome(), f.getCargo());
        }
        System.out.println("+-----+--------------------------+--------------------------------+\n");
        return true;
    }

   
    private static Funcionario getFuncionarioFromList(int indice) {
        int indexReal = indice - 1; 
        if (indexReal >= 0 && indexReal < funcionariosListados.size()) {
            return funcionariosListados.get(indexReal);
        }
        return null; 
    }

  
    private static void executarSubmenuRelatorios(Scanner scanner, RelatoriosController relatoriosController, FuncionarioController funcionarioController) {
        while (true) {
            Menu.mostrarSubmenuRelatorios();
            int opcaoRelatorio = -1;
            try {
                opcaoRelatorio = scanner.nextInt();
            } catch (Exception e) {
                System.out.println("ERRO: Por favor, digite um número válido.");
            } finally {
                scanner.nextLine();
            }

            switch (opcaoRelatorio) {
                case 1:
                    relatoriosController.gerarRelatorioDetalhadoDePontos();
                    break;
                case 2:
                    relatoriosController.gerarRelatorioDeContagemPorFuncionario();
                    break;
                case 3:
                    System.out.println("\n--- Gerar Folha de Ponto Mensal ---");
                    if (!listarFuncionariosParaUsuario(funcionarioController)) break;
                    
                    System.out.print("Digite o NÚMERO da lista do funcionário (ou 0 para cancelar): ");
                    int indiceRelatorio = scanner.nextInt();
                    scanner.nextLine();
                    
                    if (indiceRelatorio == 0) break;
                    
                    Funcionario funcRelatorio = getFuncionarioFromList(indiceRelatorio);
                    if (funcRelatorio == null) {
                        System.out.println("ERRO: Número da lista inválido.");
                        break;
                    }
                    
                    System.out.print("Digite o Ano (ex: 2025): ");
                    int ano = scanner.nextInt();
                    System.out.print("Digite o Mês (1-12): ");
                    int mes = scanner.nextInt();
                    scanner.nextLine();
                    
                    relatoriosController.gerarRelatorioMensalFuncionario(funcRelatorio, ano, mes);
                    break;
                case 0:
                    return; 
                default:
                    System.out.println("\nERRO: Opção de relatório inválida!");
                    break;
            }
        }
    }
}