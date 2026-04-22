package com.Locadora.service;

import com.Locadora.DbRepositories.AccountRepository;
import com.Locadora.DbRepositories.VehicleRepository;
import com.Locadora.Locacao.Locacao;
import com.Locadora.CarTypeEnums.CarType;
import com.Locadora.ColorEnums.CarColors;
import com.Locadora.exception.CPFMatchException;
import com.Locadora.exception.EmailMatchException;
import com.Locadora.model.Account.Account;
import com.Locadora.model.Account.AdminAccount;
import com.Locadora.model.Account.ClientAccount;
import com.Locadora.model.Reservas.Reserva;
import com.Locadora.model.Vehicles.Carro;
import com.Locadora.model.Vehicles.Veiculo;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class SistemaLocadora {

    private final Set<Veiculo> veiculos = new HashSet<>();
    private final Map<String, Account> contas = new LinkedHashMap<>();
    private final List<Locacao> locacoes = new ArrayList<>();

    private final AccountRepository accountRepo = new AccountRepository();
    private final VehicleRepository vehicleRepo = new VehicleRepository();

    private final Scanner sc = new Scanner(System.in);
    private static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Account usuarioLogado;

    // ===================== GETTERS =====================

    public Set<Veiculo> getVeiculos()         { return veiculos; }
    public Map<String, Account> getContas()   { return contas; }
    public List<Locacao> getLocacoes()        { return locacoes; }
    public Account getUsuarioLogado()         { return usuarioLogado; }

    // ===================== CARREGAR DADOS DO MYSQL =====================

    public void carregarDados() {
        this.contas.clear();
        this.contas.putAll(accountRepo.buscarTodas());
        System.out.println(contas.size() + " conta(s) carregada(s) do banco de dados.");
    }

    public void carregarVeiculos() {
        this.veiculos.clear();
        this.veiculos.addAll(vehicleRepo.buscarTodos());
        System.out.println(veiculos.size() + " veículo(s) carregado(s) do banco de dados.");
    }

    // ===================== LOGIN / LOGOUT =====================

    public boolean clientLogin() {
        System.out.println("--- LOGIN DE CLIENTE ---");
        System.out.print("CPF: ");
        String cpf = sc.nextLine();
        System.out.print("Senha: ");
        String senha = sc.nextLine();

        Account conta = contas.get(cpf);

        if (conta == null) {
            System.err.println("Erro: CPF não cadastrado.");
            return false;
        }
        if (conta.isAdmin()) {
            System.err.println("Erro: Use o acesso administrativo para contas de administrador.");
            return false;
        }
        if (!conta.getPassword().equals(senha)) {
            System.err.println("Erro: Senha incorreta.");
            return false;
        }

        this.usuarioLogado = conta;
        System.out.println("Bem-vindo, " + conta.getNome() + "!");
        return true;
    }

    public boolean adminLogin() {
        System.out.println("--- LOGIN DE ADMINISTRADOR ---");
        System.out.print("CPF: ");
        String cpf = sc.nextLine();
        System.out.print("Senha: ");
        String senha = sc.nextLine();

        Account conta = contas.get(cpf);

        if (conta == null) {
            System.err.println("Erro: CPF não cadastrado.");
            return false;
        }
        if (!conta.isAdmin()) {
            System.err.println("Acesso negado: esta conta não é de administrador.");
            return false;
        }
        if (!conta.getPassword().equals(senha)) {
            System.err.println("Erro: Senha incorreta.");
            return false;
        }

        this.usuarioLogado = conta;
        System.out.println("Bem-vindo, Admin " + conta.getNome() + "!");
        return true;
    }

    public void logout() {
        if (usuarioLogado != null) {
            System.out.println("Até logo, " + usuarioLogado.getNome() + "!");
            usuarioLogado = null;
        }
    }

    // ===================== CADASTRO =====================

    public void cadastrarCliente() {
        try {
            System.out.print("Email: ");
            String email = sc.nextLine().trim();
            validarEmailDuplicado(email);

            System.out.print("Nome: ");
            String nome = sc.nextLine();

            System.out.print("CPF: ");
            String cpf = sc.nextLine();

            if (contas.containsKey(cpf) || accountRepo.existeCpf(cpf)) {
                throw new CPFMatchException("Erro: Já existe um cliente cadastrado com este CPF.");
            }

            String password = passwordSecurity();

            Account novoCliente = new ClientAccount(email, cpf, nome, password);
            contas.put(cpf, novoCliente);
            accountRepo.salvarConta(novoCliente);

            System.out.println("Cliente cadastrado com sucesso!");

        } catch (CPFMatchException | EmailMatchException | IllegalArgumentException e) {
            System.err.println("ERRO NO CADASTRO: " + e.getMessage());
        }
    }

    /**
     * Cadastro de admin é responsabilidade exclusiva da AdminAccount.
     * Apenas um admin já autenticado pode chamar este método.
     */
    public void cadastrarAdmin() {
        try {
            AdminAccount novoAdmin = AdminAccount.createAdmin();

            if (contas.containsKey(novoAdmin.getCpf()) || accountRepo.existeCpf(novoAdmin.getCpf())) {
                throw new CPFMatchException("Erro: Já existe um usuário com este CPF.");
            }
            if (accountRepo.existeEmail(novoAdmin.getEmail())) {
                throw new EmailMatchException("Erro: Este e-mail já está cadastrado.");
            }

            contas.put(novoAdmin.getCpf(), novoAdmin);
            accountRepo.salvarConta(novoAdmin);

            System.out.println("Administrador cadastrado com sucesso!");

        } catch (SecurityException | IllegalArgumentException | CPFMatchException | EmailMatchException e) {
            System.err.println("ERRO NO CADASTRO DE ADMIN: " + e.getMessage());
        }
    }

    // ===================== VEÍCULOS (requer admin) =====================

    public void adicionarVeiculo() {
        verificarAdmin();
        try {
            System.out.println("\n========== ADICIONAR NOVO CARRO ==========");

            System.out.print("Placa: ");
            String placa = sc.nextLine().toUpperCase();

            System.out.print("Marca: ");
            String marca = sc.nextLine();

            System.out.print("Modelo: ");
            String modelo = sc.nextLine();

            System.out.print("Ano: ");
            int ano = sc.nextInt();
            sc.nextLine();

            System.out.print("Cor (AZUL, AMARELO, PRETO, PRATA): ");
            CarColors cor = CarColors.valueOf(sc.nextLine().toUpperCase());

            System.out.print("Valor da diária: ");
            double valorDiaria = sc.nextDouble();
            sc.nextLine();

            System.out.print("Tipo (ECONOMICO, INTERMEDIARIO, LUXO): ");
            CarType tipo = CarType.valueOf(sc.nextLine().toUpperCase());

            System.out.print("Câmbio (Manual/Automatico): ");
            String cambio = sc.nextLine();

            System.out.print("Número de portas: ");
            int portas = sc.nextInt();
            sc.nextLine();

            Carro novoCarro = new Carro(placa, marca, modelo, ano, valorDiaria, cor, tipo, cambio, portas);
            veiculos.add(novoCarro);
            vehicleRepo.salvarVeiculo(novoCarro);

            System.out.println("Veículo adicionado com sucesso!");

        } catch (IllegalArgumentException e) {
            System.err.println("Erro: Valor inválido! " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Erro ao adicionar veículo: " + e.getMessage());
        }
    }

    public void removerVeiculo() {
        verificarAdmin();
        listarVeiculos();
        System.out.print("Digite a placa para remover: ");
        String placa = sc.nextLine();

        boolean found = veiculos.removeIf(v -> v.getPlaca().equalsIgnoreCase(placa));
        if (found) {
            vehicleRepo.removerVeiculo(placa);
            System.out.println("Veículo de placa " + placa + " removido com sucesso!");
        } else {
            System.out.println("Nenhum veículo encontrado com essa placa.");
        }
    }

    public void listarClientes() {
        verificarAdmin();
        System.out.println("============ Lista de Contas ============");
        if (contas.isEmpty()) {
            System.out.println("Nenhuma conta cadastrada.");
            return;
        }
        for (Account c : contas.values()) {
            System.out.println(c.getCargos() + " | " + c.getNome() + " | " + c.getEmail());
        }
    }

    public void buscarClientePorCpf() {
        verificarAdmin();
        System.out.print("Digite o CPF para busca: ");
        String cpf = sc.nextLine();

        Account c = contas.get(cpf);
        if (c != null) {
            System.out.println("Encontrado: " + c.getNome() + " | " + c.getEmail() + " | " + c.getCargos());
        } else {
            System.out.println("Nenhum registro encontrado com o CPF informado.");
        }
    }

    public void removerCliente() {
        verificarAdmin();
        if (contas.isEmpty()) {
            System.out.println("Lista de contas vazia.");
            return;
        }
        System.out.print("Digite o CPF da conta para remover: ");
        String cpf = sc.nextLine();

        if (contas.remove(cpf) != null) {
            accountRepo.removerConta(cpf);
            System.out.println("Conta removida com sucesso.");
        } else {
            System.out.println("CPF não encontrado.");
        }
    }

    // ===================== VEÍCULOS (acesso geral) =====================

    public void buscarVeiculoPorPlaca() {
        verificarLogado();
        System.out.print("Digite a placa do veículo para buscar: ");
        String placa = sc.nextLine();

        veiculos.stream()
                .filter(v -> v.getPlaca().equalsIgnoreCase(placa))
                .findFirst()
                .ifPresentOrElse(
                        System.out::println,
                        () -> System.err.println("Veículo não encontrado.")
                );
    }

    public void listarVeiculos() {
        verificarLogado();
        System.out.println("============ Lista de Veículos ============");
        if (veiculos.isEmpty()) {
            System.out.println("Nenhum veículo registrado.");
            return;
        }
        for (Veiculo v : veiculos) {
            System.out.println(v + " | Disponível: " + v.isDisponivel());
        }
    }

    // ===================== ALUGUEL / DEVOLUÇÃO =====================

    public void alugarVeiculo() {
        verificarLogado();
        listarVeiculos();
        System.out.print("Digite a placa do carro para alugar: ");
        String placa = sc.nextLine();

        Veiculo veiculoSelecionado = veiculos.stream()
                .filter(v -> v.getPlaca().equalsIgnoreCase(placa))
                .findFirst()
                .orElse(null);

        if (veiculoSelecionado == null) {
            System.err.println("Erro: Veículo não encontrado.");
            return;
        }

        if (!veiculoSelecionado.isDisponivel()) {
            System.err.println("Erro: Este veículo já está alugado.");
            return;
        }
        adicionarReserva(veiculoSelecionado);
    }

    public void devolverVeiculo() {
        verificarLogado();
        System.out.print("Digite a placa do carro para devolver: ");
        String placa = sc.nextLine();

        Veiculo veiculoSelecionado = veiculos.stream()
                .filter(v -> v.getPlaca().equalsIgnoreCase(placa))
                .findFirst()
                .orElse(null);

        if (veiculoSelecionado == null) {
            System.err.println("Erro: Veículo não encontrado.");
            return;
        }
        if (!veiculoSelecionado.isDisponivel()) {
            veiculoSelecionado.setDisponivel();
            vehicleRepo.atualizarDisponibilidade(placa, true);
            System.out.println("Veículo " + placa + " devolvido com sucesso!");
        } else {
            System.err.println("Erro: Este veículo não está alugado no momento.");
        }
    }

    public void adicionarReserva(Veiculo v) {
        try {
            if (!(usuarioLogado instanceof ClientAccount cliente)) {
                System.err.println("Erro: Apenas clientes podem realizar aluguéis.");
                return;
            }

            System.out.print("Data de início (dd/MM/yyyy): ");
            LocalDate inicio = LocalDate.parse(sc.next(), fmt);
            System.out.print("Data de fim (dd/MM/yyyy): ");
            LocalDate fim = LocalDate.parse(sc.next(), fmt);
            sc.nextLine();
            isDisponivelParaPeriodo(v, inicio, fim);

            if (!isDisponivelParaPeriodo(v, inicio, fim)) {
                return;
            }

            Locacao locacao = new Locacao(cliente, v, inicio, fim);

            locacao.calcularValorTotal(v);
            locacao.ativarLocacao();
            locacoes.add(locacao);

            v.setNotDisponivel();
            vehicleRepo.atualizarDisponibilidade(v.getPlaca(), false);
            System.out.println("Reserva confirmada para o veículo: " + v.getModelo());

        } catch (DateTimeParseException e) {
            System.err.println("Erro: Formato de data inválido. Use dd/MM/yyyy.");
        } catch (Exception e) {
            System.err.println("Erro ao reservar: " + e.getMessage());
        }
    }

    // ===================== GUARDS =====================

    private void verificarAdmin() {
        if (usuarioLogado == null || !usuarioLogado.isAdmin()) {
            throw new SecurityException("Acesso negado: apenas administradores podem realizar esta operação.");
        }
    }

    private void verificarLogado() {
        if (usuarioLogado == null) {
            throw new SecurityException("Você precisa estar logado para realizar esta operação.");
        }
    }

    // ===================== HELPERS =====================

    private boolean isDisponivelParaPeriodo(Veiculo v, LocalDate inicioDesejado, @NotNull LocalDate fimDesejado) {
        if (fimDesejado.isBefore(inicioDesejado) || fimDesejado.isEqual(inicioDesejado)) {
            System.err.println("Erro: A data de fim não pode ser anterior ou igual ao início.");
            return false;
        }
        for (Reserva r : v.getHistoricoDeReservas()) {
            boolean conflito = inicioDesejado.isBefore(r.getFim()) && fimDesejado.isAfter(r.getInicio());
            if (conflito) {
                System.err.println("Erro: Este veículo já está reservado neste período!");
                return false;
            }
        }
        return true;
    }

    private void validarEmailDuplicado(String email) throws EmailMatchException {
        for (Account a : contas.values()) {
            if (a.getEmail().equalsIgnoreCase(email)) {
                throw new EmailMatchException("Erro: Este e-mail já está em uso.");
            }
        }
        if (accountRepo.existeEmail(email)) {
            throw new EmailMatchException("Erro: Este e-mail já está cadastrado no banco de dados.");
        }
    }

    private String passwordSecurity() {
        String password;

        while (true) {
            System.out.print("Digite uma senha: ");
            password = sc.nextLine();

            List<String> erros = new ArrayList<>();
            if (password.length() < 8) erros.add("mínimo 8 caracteres");
            if (!password.matches(".*[A-Z].*")) erros.add("uma letra maiúscula");
            if (!password.matches(".*[0-9].*")) erros.add("um número");
            if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) erros.add("um caractere especial");

            if (!erros.isEmpty()) {
                System.err.println("❌ Senha inválida. Requisitos faltando: " + String.join(", ", erros));
                break;
            }
        }
        return password;
    }
}