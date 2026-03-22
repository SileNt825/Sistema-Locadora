package com.Locadora.service;

import com.Locadora.Locacao.Locacao;
import com.Locadora.model.Account.Account;
import com.Locadora.model.Account.AdminAccount;
import com.Locadora.CarTypeEnums.CarType;
import com.Locadora.ColorEnums.CarColors;
import com.Locadora.exception.CPFMatchException;
import com.Locadora.exception.EmailMatchException;
import com.Locadora.persistence.NoteBlockDataBase;
import com.Locadora.model.Reservas.Reserva;
import com.Locadora.model.Vehicles.Carro;
import com.Locadora.model.Vehicles.Veiculo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

import com.Locadora.model.Account.ClientAccount;
import org.jetbrains.annotations.NotNull;


public class SistemaLocadora {
    private Set<Veiculo> veiculos = new HashSet<>();
    private Map<String, Account> clientes = new LinkedHashMap<>();
    private List<Locacao> locacoes = new ArrayList<>();
    Scanner sc = new Scanner(System.in);
    private static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private Account usuarioLogado;


    public SistemaLocadora() {
    }

    public SistemaLocadora(Set<Veiculo> veiculos, Map<String, Account> clientes, List<Locacao> locacoes) {
        this.veiculos = veiculos;
        this.clientes = clientes;
        this.locacoes = locacoes;
    }


    public Set<Veiculo> getVeiculos() {
        return veiculos;
    }

    public Map<String, Account> getClientes() {
        return clientes;
    }

    public List<Locacao> getLocacoes() {
        return locacoes;
    }

    public Account getUsuarioLogado() {
        return usuarioLogado;
    }


    public boolean clientLogin() {
        System.out.println("--- LOGIN DE CLIENTE ---");

        System.out.print("Digite seu CPF: ");
        String cpf = sc.nextLine();
        System.out.print("Digite sua senha: ");
        String senha = sc.nextLine();

        if (clientes.containsKey(cpf)) {
            Account conta = clientes.get(cpf);
            if (conta.getPassword().equals(senha)) {
                this.usuarioLogado = conta;
                System.out.println("Login efetuado! Bem-vindo, " + conta.getNome());
                return true;
            } else {
                System.err.println("Erro: Senha incorreta.");
                return false;
            }
        } else {
            System.err.println("Erro: CPF não cadastrado.");
            return false;
        }
    }

    public void cadastrarCliente(NoteBlockDataBase db) {
        try {
            System.out.print("Email: ");
            String email = sc.nextLine().trim();
            validarEmailDuplicado(email);

            System.out.print("Nome: ");
            String name = sc.nextLine();

            System.out.print("CPF: ");
            String cpf = sc.nextLine();
            if (clientes.containsKey(cpf)) {
                throw new CPFMatchException("Erro: Já existe um cliente cadastrado com este CPF.");
            }

            String password = passwordSecurity();

            Account newClient = new ClientAccount(email, cpf, name, password);
            clientes.put(cpf, newClient);

            db.salvarUsuario(newClient);
            salvarDados(db);

            System.out.println("Cliente cadastrado com sucesso!");

        } catch (CPFMatchException | EmailMatchException | IllegalArgumentException e) {
            System.err.println("ERRO NO CADASTRO: " + e.getMessage());
            System.out.println("Nenhuma alteração foi salva no banco de dados.");
        }
    }

    private String passwordSecurity() {
        System.out.println("Digite uma senha (mínimo 8 caracteres): ");
        String password = sc.nextLine();

        while (password.length() < 8) {
            System.err.println("A senha tem que ter pelo menos 8 caracteres. Digite Novamente: ");
            password = sc.nextLine();
        }
        return password;
    }

    public void removerClientes() {
        if (clientes.isEmpty()) {
            System.out.println("lista de clientes vazia.");
            return;
        }
        String cpfParaRemover = sc.nextLine();
        clientes.remove(cpfParaRemover);
    }

    public void adicionarVeiculo() {
        if (usuarioLogado == null || !usuarioLogado.isAdmin()) {
            System.err.println("Acesso negado! Apenas administradores podem adicionar veículos.");
            return;
        }
        if (usuarioLogado == null || !usuarioLogado.isAdmin()) {
            System.err.println("Acesso negado! Apenas administradores podem adicionar veículos.");
            return;
        }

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

            System.out.print("Quilometragem: (INTEIRO)");
            int km = sc.nextInt();
            sc.nextLine();

            System.out.print("Valor da diária: ");
            double valorDiaria = sc.nextDouble();
            sc.nextLine();

            System.out.print("Agencia atual: ");
            String agencia = sc.nextLine();

            System.out.print("Tipo (ECONOMICO, INTERMEDIARIO, LUXO): ");
            CarType tipo = CarType.valueOf(sc.nextLine().toUpperCase());

            System.out.print("Câmbio (manual/automatico): ");
            String cambio = sc.nextLine();

            System.out.print("Número de portas: ");
            int portas = sc.nextInt();
            sc.nextLine();

            Carro novoCarro = new Carro(placa, marca, modelo, ano, cor, km, valorDiaria,
                    agencia, tipo, cambio, portas);
            veiculos.add(novoCarro);

            System.out.println("Veículo adicionado com sucesso!");

        } catch (IllegalArgumentException e) {
            System.err.println("Erro: Cor ou tipo de veículo inválido!");
        } catch (Exception e) {
            System.err.println("Erro ao adicionar veículo: " + e.getMessage());
        }
    }


    public void removerVeiculo() {
        if (usuarioLogado == null || !usuarioLogado.isAdmin()) {
            System.err.println("Acesso negado! Apenas administradores podem remover veículos.");
            return;
        }

        System.out.println("Digite a placa para remover:");
        String placa = sc.nextLine();

        boolean founded = veiculos.removeIf(v -> v.getPlaca().equalsIgnoreCase(placa));

        if (founded) {
            System.out.println("Veiculo da placa: " + placa + " foi removido com sucesso!");
        } else {
            System.out.println("Nenhum veiculo encontrado com essa placa.");
        }
    }

    public void buscarClientePorCpf() {
        if (usuarioLogado == null || !usuarioLogado.isAdmin()) {
            System.err.println("Acesso negado! Apenas administradores podem buscar clientes.");
            return;
        }

        System.out.println("Digite o CPF para busca: ");
        String buscarPorCpf = sc.nextLine();
        if (clientes.containsKey(buscarPorCpf)) {
            Account c = clientes.get(buscarPorCpf);
            System.out.println("Cliente encontrado: " + c.getEmail() + ": " + c.getNome());
        } else {
            System.out.println("Não há registros com o CPF digitado. Tente um cpf válido.");
        }
    }

    public void buscarVeiculoPorPlaca() {
        if (usuarioLogado == null) {
            System.err.println("Você precisa estar logado para buscar veículos.");
            return;
        }
        System.out.println("Digite a placa do veículo para buscar. ");
        String buscarPorPlaca = sc.nextLine();

        veiculos.stream()
                .filter(v -> v.getPlaca().equalsIgnoreCase(buscarPorPlaca))
                .findFirst()
                .ifPresentOrElse(v -> System.out.println(v),
                        () -> System.err.println("Atenção: O veículo informado não foi encontrado na lista."));
    }
    public void carregarVeiculos(NoteBlockDataBase db) {
        List<String> linhas = db.lerArquivoVeiculos();
        this.veiculos.clear();

        for (String linha : linhas) {
            try {
                String[] partes = linha.split(";");

                if (partes[0].equals("VEICULO")) {

                    String placa = partes[1];
                    String marca = partes[2];
                    String modelo = partes[3];
                    int ano = Integer.parseInt(partes[4]);
                    CarColors cor = CarColors.valueOf(partes[5]);
                    int km = Integer.parseInt(partes[6]);

                    double valor = Double.parseDouble(partes[7].replace(",", "."));
                    String agencia = partes[8];


                    CarType tipo = CarType.valueOf(partes[9]);
                    String cambio = partes[10];
                    int portas = Integer.parseInt(partes[11]);


                    Carro carroCarregado = new Carro(placa, marca, modelo, ano, cor, km, valor, agencia, tipo, cambio, portas);

                    this.veiculos.add(carroCarregado);
                }
            } catch (Exception e) {
                System.err.println("Erro ao carregar o veículo da linha: " + linha);
            }
        }
    }

    public void salvarDados(NoteBlockDataBase db) {
        List<String> dadosParaSalvar = new ArrayList<>();

        for (Account c : clientes.values()) {
            String tipo = c.isAdmin() ? "ADMINISTRADOR" : "CLIENTE";
            dadosParaSalvar.add(tipo + ";" + c.getNome() + ";" + c.getCpf() + ";" + c.getEmail() + ";" + c.getPassword());
        }

        for (Veiculo v : veiculos) {
            if (v instanceof Carro) {
                Carro carro = (Carro) v;
                dadosParaSalvar.add("VEICULO;" + carro.getPlaca() + ";" + carro.getMarca() + ";" + carro.getModelo() + ";" +
                        carro.getAno() + ";" + carro.getCor() + ";" + carro.getQuilometragem() + ";" +
                        carro.getValorDiaria() + ";" + carro.getAgenciaAtual() + ";" + carro.getCarType() + ";" +
                        carro.getTipoCambio() + ";" + carro.getNumeroDePortas());
            }
        }

        db.setLinhasModificadas(dadosParaSalvar);
        db.adicionarLinhasAoDB();
        System.out.println("Dados salvos com sucesso!");
    }

    public boolean adminLogin() {
        System.out.println("--- LOGIN DE ADMINISTRADOR ---");

        System.out.print("Digite seu CPF: ");
        String cpf = sc.nextLine();
        System.out.print("Digite sua senha: ");
        String senha = sc.nextLine();

        if (clientes.containsKey(cpf)) {
            Account conta = clientes.get(cpf);
            if (conta.isAdmin() && conta.getPassword().equals(senha)) {
                this.usuarioLogado = conta;
                System.out.println("Login efetuado! Bem-vindo, Admin " + conta.getNome());
                return true;
            } else {
                System.err.println("Erro: Credenciais inválidas.");
                return false;
            }
        } else {
            System.err.println("Erro: CPF não cadastrado.");
            return false;
        }
    }

    public void cadastrarAdmin(NoteBlockDataBase db) {
        try {
            AdminAccount newAdmin = AdminAccount.createAdmin();

            if (clientes.containsKey(newAdmin.getCpf())) {
                throw new CPFMatchException("Erro: Já existe um usuário com este CPF.");
            }

            validarEmailDuplicado(newAdmin.getEmail());

            clientes.put(newAdmin.getCpf(), newAdmin);

            salvarAdminNoBanco(db, newAdmin);
            salvarDados(db);

            System.out.println("Administrador cadastrado com sucesso!");

        } catch (SecurityException | IllegalArgumentException | CPFMatchException | EmailMatchException e) {
            System.err.println("ERRO NO CADASTRO DE ADMIN: " + e.getMessage());
            System.out.println("Nenhuma alteração foi salva no banco de dados.");
        }
    }

    private void salvarAdminNoBanco(NoteBlockDataBase db, Account admin) {
        List<String> linhas = db.lerArquivo();

        for (String linha : linhas) {
            String[] partes = linha.split(";");
            if (partes.length > 0) {
                if (partes[0].equals("ADMINISTRADOR") || partes[0].equals("CLIENTE")) {
                    String emailExistente = partes[3];
                    if (emailExistente.equalsIgnoreCase(admin.getEmail())) {
                        throw new EmailMatchException("Erro: email já cadastrado no banco.");
                    }
                    String cpfExistente = partes[2];
                    if (cpfExistente.equalsIgnoreCase(admin.getCpf())) {
                        throw new CPFMatchException("Erro: CPF já cadastrado.");
                    }
                }
            }
        }

        String novaLinha = "ADMINISTRADOR;" +
                admin.getNome() + ";" +
                admin.getCpf() + ";" +
                admin.getEmail() + ";" +
                admin.getPassword();

        linhas.add(novaLinha);
        db.setLinhasModificadas(linhas);
        db.adicionarLinhasAoDB();
    }

    public void carregarDados(@NotNull NoteBlockDataBase db) {
        List<String> linhas = db.lerArquivo();

        this.clientes.clear();

        for (String linha : linhas) {
            try {
                String[] partes = linha.split(";");

                if (partes[0].equals("CLIENTE")) {
                    Account c = new ClientAccount(partes[3], partes[2], partes[1], partes[4]);
                    this.clientes.put(c.getCpf(), c);
                } else if (partes[0].equals("ADMINISTRADOR")) {
                    Account c = new AdminAccount(partes[3], partes[2], partes[1], partes[4]);
                    this.clientes.put(c.getCpf(), c);
                } else if (partes[0].equals("VEICULO") && partes.length >= 12) {
                    String placa = partes[1];
                    String marca = partes[2];
                    String modelo = partes[3];
                    int ano = Integer.parseInt(partes[4]);
                    CarColors cor = CarColors.valueOf(partes[5]);
                    int km = Integer.parseInt(partes[6]);
                    double valorDiaria = Double.parseDouble(partes[7]);
                    String agencia = partes[8];
                    CarType tipo = CarType.valueOf(partes[9]);
                    String cambio = partes[10];
                    int portas = Integer.parseInt(partes[11]);

                    veiculos.add(new Carro(placa, marca, modelo, ano, cor, km, valorDiaria, agencia, tipo, cambio, portas));
                }
            } catch (Exception e) {
                System.err.println("Erro ao carregar linha: " + e.getMessage());
            }
        }
    }

    public void listarClientes() {
        System.out.println("============Lista de clientes cadastrados============");
        if (usuarioLogado == null || !usuarioLogado.isAdmin()) {
            System.err.println("Acesso negado! Apenas administradores podem listar clientes.");
            return;
        }
        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado no sistema.");
            return;
        }
        for (Account c : clientes.values()) {
            System.out.println(c.getCargos() + " " + c.getNome() + " " + c.getEmail());
        }
    }

    public void listarVeiculos() {
        if (usuarioLogado == null) {
            System.err.println("Você precisa estar logado para listar os veículos.");
            return;
        }

        System.out.println("============Lista de Veículos============");
        if (veiculos.isEmpty()) {
            System.out.println("Nenhum veículo registrado.");
            return;
        }
        for (Veiculo v : veiculos) {
            System.out.println("Carro: " + v + "Disponivel: " + v.isDisponivel());
        }
    }

    public void alugarVeiculo() {
        if (usuarioLogado == null) {
            System.err.println("Você precisa estar logado para alugar um veículo.");
            return;
        }

        System.out.println("Carros Disponiveis: ");
        listarVeiculos();

        System.out.println("Digite a placa do carro para alugar: ");
        String placa = sc.nextLine();
        Veiculo veiculoSelecionado = veiculos.stream()
                .filter(v -> v.getPlaca()
                        .equalsIgnoreCase(placa))
                .findFirst()
                .orElse(null);

        if (veiculoSelecionado == null) {
            System.err.println("Erro: Veículo não encontrado.");
            return;
        }
        adicionarReserva(veiculoSelecionado);
    }

    public void devolverVeiculo() {
        if (usuarioLogado == null) {
            System.err.println("Você precisa estar logado para devolver um veículo.");
            return;
        }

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
            System.out.println("Veículo " + veiculoSelecionado.getPlaca() + " devolvido com sucesso!");
        } else {
            System.err.println("Erro: Este veículo não está alugado no momento. Ele já está disponível.");
        }
    }

    private void isDisponivelParaPeriodo(Veiculo v, LocalDate inicioDesejado, @NotNull LocalDate fimDesejado) {
        if (fimDesejado.isBefore(inicioDesejado)) {
            throw new IllegalStateException("Erro: A data de fim não pode ser anterior ao início.");
        }

        for (Reserva r : v.getHistoricoDeReservas()) {
            boolean conflito = inicioDesejado.isBefore(r.getFim()) &&
                    fimDesejado.isAfter(r.getInicio());
            if (conflito) {
                throw new IllegalStateException("Erro: Este veículo já está reservado neste período!");
            }
        }
    }

    public void adicionarReserva(Veiculo v) {
        try {
            System.out.println("Data de inicio: (dd/MM/yyyy)");
            LocalDate inicio = LocalDate.parse(sc.next(), fmt);

            System.out.println("Data de fim: (dd/MM/yyyy)");
            LocalDate fim = LocalDate.parse(sc.next(), fmt);
            sc.nextLine();

            isDisponivelParaPeriodo(v, inicio, fim);
            v.setNotDisponivel();
            System.out.println("Reserva confirmada para o veículo: " + v.getModelo());

        } catch (DateTimeParseException e) {
            System.err.println("Erro: Formato de data inválido. Use DD-MM-YYYY.");
        } catch (Exception e) {
            System.out.println("Erro ao reservar: " + e.getMessage());
        }
    }

    private void validarEmailDuplicado(String email) throws EmailMatchException {
        for (Account a : clientes.values()) {
            if (a.getEmail().equalsIgnoreCase(email)) {
                throw new EmailMatchException("Erro: Este e-mail já está em uso por outro usuário");
            }
        }
    }
    public void logout() {
        if (usuarioLogado != null) {
            System.out.println("Até logo, " + usuarioLogado.getNome() + "!");
            usuarioLogado = null;
        }
    }
}

