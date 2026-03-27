package com.Locadora.main;

import com.Locadora.googleGenerativeAI.GoogleGenerativeAI;
import com.Locadora.persistence.NoteBlockDataBase;
import com.Locadora.service.SistemaLocadora;

import java.util.Scanner;
public class Main {
    public static void mostrarMenuPrincipal(SistemaLocadora sistemaLocadora, NoteBlockDataBase db, GoogleGenerativeAI googleAI) {
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n========== MENU PRINCIPAL ==========");
            System.out.println("[1] Fazer Login");
            System.out.println("[2] Cadastrar-se");
            System.out.println("[0] Sair");
            System.out.print("Escolha uma opção: ");

            byte opcao = sc.nextByte();
            sc.nextLine();

            switch (opcao) {
                case 1:
                    fazerLogin(sistemaLocadora, db, googleAI);
                    break;
                case 2:
                    cadastrarNovoUsuario(sistemaLocadora, db);
                    break;
                case 0:
                    System.out.println("Encerrando sistema...");
                    running = false;
                    break;
                default:
                    System.out.println("Opção inválida!");
            }
        }
    }

    public static void fazerLogin(SistemaLocadora sistemaLocadora, NoteBlockDataBase db, GoogleGenerativeAI googleAI) {
        Scanner sc = new Scanner(System.in);

        System.out.println("\n========== LOGIN ==========");
        System.out.println("[1] Login Cliente");
        System.out.println("[2] Login Administrador");
        System.out.print("Escolha o tipo de login: ");

        byte opcao = sc.nextByte();
        sc.nextLine();

        boolean loginSucesso = false;

        switch (opcao) {
            case 1:
                loginSucesso = sistemaLocadora.clientLogin();
                break;
            case 2:
                loginSucesso = sistemaLocadora.adminLogin();
                break;
            default:
                System.out.println("Opção inválida!");
                return;
        }

        if (loginSucesso) {
            System.out.println("\nLogin realizado com sucesso!");
            mostrarOpcoesSistema(sistemaLocadora, db, googleAI);
        } else {
            System.out.println("\nFalha no login. Tente novamente.");
        }
    }

    public static void cadastrarNovoUsuario(SistemaLocadora sistemaLocadora, NoteBlockDataBase db) {
        Scanner sc = new Scanner(System.in);

        System.out.println("\n========== CADASTRO ==========");
        System.out.println("[1] Cadastrar como Cliente");
        System.out.println("[2] Cadastrar como Administrador");
        System.out.print("Escolha o tipo de cadastro: ");

        byte opcao = sc.nextByte();
        sc.nextLine();
        switch (opcao){
            case 1:
                sistemaLocadora.cadastrarCliente(db);
                break;
            case 2:
                sistemaLocadora.cadastrarAdmin(db);
                break;
            default:
                System.out.println("Digite uma opcão válida.");
                cadastrarNovoUsuario(sistemaLocadora, db);
        }

    }

    public static void mostrarOpcoesSistema(SistemaLocadora sistemaLocadora, NoteBlockDataBase db, GoogleGenerativeAI googleAI) {
        Scanner sc = new Scanner(System.in);
        boolean runTable = true;

        boolean isAdmin = sistemaLocadora.getUsuarioLogado() != null &&
                sistemaLocadora.getUsuarioLogado().isAdmin();

        while (runTable) {
            System.out.println("\n========== SISTEMA DE LOCADORA ==========");
            System.out.println("Usuário: " + sistemaLocadora.getUsuarioLogado().getNome());

            if (isAdmin) {
                System.out.println("[1] Cadastrar Clientes");
                System.out.println("[2] Adicionar veículo");
                System.out.println("[3] Remover veículo");
                System.out.println("[4] Alugar veículo");
                System.out.println("[5] Devolver veículo");
                System.out.println("[6] Listar clientes");
                System.out.println("[7] Listar veículos");
                System.out.println("[8] Buscar Veículo Por Placa");
                System.out.println("[9] Buscar Cliente por CPF");
                System.out.println("[10] Salvar No Banco De Dados");
                System.out.println("[11] Perguntar para a AI");
                System.out.println("[0] Logout");
                System.out.print("Opção: ");

                byte op = sc.nextByte();
                sc.nextLine();

                switch (op) {
                    case 1: sistemaLocadora.cadastrarCliente(db); break;
                    case 2: sistemaLocadora.adicionarVeiculo(); break;
                    case 3: sistemaLocadora.removerVeiculo(); break;
                    case 4: sistemaLocadora.alugarVeiculo(); break;
                    case 5: sistemaLocadora.devolverVeiculo(); break;
                    case 6: sistemaLocadora.listarClientes(); break;
                    case 7: sistemaLocadora.listarVeiculos(); break;
                    case 8: sistemaLocadora.buscarVeiculoPorPlaca(); break;
                    case 9: sistemaLocadora.buscarClientePorCpf(); break;
                    case 10: sistemaLocadora.salvarDados(db); break;
                    case 11:System.out.println(googleAI.geminiAI());break;
                    case 0:
                        sistemaLocadora.logout();
                        runTable = false;
                        break;
                    default: System.out.println("Opção inválida!");
                }
            } else {
                System.out.println("[1] Alugar veículo");
                System.out.println("[2] Devolver veículo");
                System.out.println("[3] Listar veículos");
                System.out.println("[4] Buscar Veículo Por Placa");
                System.out.println("[0] Logout");
                System.out.print("Opção: ");

                byte op = sc.nextByte();
                sc.nextLine();

                switch (op) {
                    case 1: sistemaLocadora.alugarVeiculo(); break;
                    case 2: sistemaLocadora.devolverVeiculo(); break;
                    case 3: sistemaLocadora.listarVeiculos(); break;
                    case 4: sistemaLocadora.buscarVeiculoPorPlaca(); break;
                    case 0:
                        sistemaLocadora.logout();
                        runTable = false;
                        break;
                    default: System.out.println("Opção inválida!");
                }
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("Bem vindo ao sistema de aluguel de carros!");
        GoogleGenerativeAI googleAI = new GoogleGenerativeAI();
        SistemaLocadora sistemaLocadora = new SistemaLocadora();
        NoteBlockDataBase db = new NoteBlockDataBase();
        sistemaLocadora.carregarDados(db);
        sistemaLocadora.carregarVeiculos(db);
        mostrarMenuPrincipal(sistemaLocadora, db, googleAI);
    }
}
