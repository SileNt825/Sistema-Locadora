package com.Locadora.persistence;

import com.Locadora.model.Account.Account;
import com.Locadora.exception.CPFMatchException;
import com.Locadora.exception.EmailMatchException;
import com.Locadora.model.Vehicles.Veiculo;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;


public class NoteBlockDataBase {
    private String filePath = "NoteBlockDB.txt";
    private String veiculosPath = "VeiculosDB.txt";
    private List<String> linhasModificadas = new ArrayList<>();

    public NoteBlockDataBase() {
    }

    public void setLinhasModificadas(List<String> novasLinhas) {
        this.linhasModificadas = novasLinhas;
    }

    public void adicionarLinhasAoDB() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (String line : linhasModificadas) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar no banco de dados: " + e.getMessage());
        }
    }

    public List<String> lerArquivo() {
        List<String> linhas = new ArrayList<>();
        File arquivo = new File(filePath);

        if (!arquivo.exists()) return linhas;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                linhas.add(linha);
            }
        } catch (IOException e) {
            System.err.println("Erro ao carregar banco: " + e.getMessage());
        }
        return linhas;
    }

    public void salvarUsuario(Account cliente) {
        List<String> linhas = lerArquivo();

        for (String linha : linhas) {
            String[] partes = linha.split(";");
            if (partes[0].equals("CLIENTE")) {
                String emailExistente = partes[3];
                if (emailExistente.equalsIgnoreCase(cliente.getEmail())) {
                    throw new EmailMatchException("Erro: email já cadastrado no banco.");
                }
                String cpf = partes[2];
                if(cpf.equalsIgnoreCase(cliente.getCpf())){
                    throw new CPFMatchException("Erro: cpf ja cadastrado");
                }
            }
        }
        String novaLinha =
                "CLIENTE;" +
                        cliente.getNome() + ";" +
                        cliente.getCpf() + ";" +
                        cliente.getEmail() + ";" +
                        cliente.getPassword() + ";" +
                        cliente.getCargos();

        linhas.add(novaLinha);
        setLinhasModificadas(linhas);
        adicionarLinhasAoDB();
    }
    public List<String> lerArquivoVeiculos() {
        List<String> linhas = new ArrayList<>();
        File arquivo = new File(veiculosPath);
        if (!arquivo.exists()) return linhas;

        try (BufferedReader br = new BufferedReader(new FileReader(veiculosPath))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                linhas.add(linha);
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler veículos: " + e.getMessage());
        }
        return linhas;
    }
    public void salvarTodosVeiculos(Set<Veiculo> veiculos) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(veiculosPath))) {
            for (Veiculo v : veiculos) {
                String linha = String.format("%s;%s;%s;%d;%.2f",
                        v.getPlaca(), v.getMarca(), v.getModelo(), v.getAno(), v.getValorDiaria());
                bw.write(linha);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar veículos: " + e.getMessage());
        }
    }
}


