package com.Locadora.model.Account;

import com.Locadora.Utils.InputValidator;
import com.Locadora.model.Account.accountType.CargoAccount;

import java.util.Objects;

public class Account {
    protected String email;
    protected String cpf;
    protected String nome;
    protected CargoAccount cargo;
    protected String password;
    protected boolean isCadastrado;
    protected boolean isLogado;


    public Account(String email, String cpf, String nome,String password, CargoAccount cargo) {
        if (!InputValidator.validarCPF(cpf)) {
            throw new IllegalArgumentException("CPF inválido");
        }
        if(!InputValidator.validarEmail(email)){
            throw new IllegalArgumentException("Email inválido");
        }
        this.email = email;
        this.cpf = cpf;
        this.nome = nome;
        this.password = InputValidator.hashSenha(password);
        this.cargo = cargo;
        this.isCadastrado = false;
        this.isLogado = false;
    }

    public String getEmail() {
        return email;
    }


    public String getCpf() {
        return cpf;
    }

    public String getNome() {
        return nome;
    }

    public CargoAccount getCargos() {
        return cargo;
    }

    public String getPassword() {
        return password;
    }

    public boolean verificarSenha(String senha) {
        return InputValidator.verificarSenha(senha, this.password);
    }

    public boolean isAdmin() {
        return this.cargo == CargoAccount.ADMIN;
    }

    public boolean isCliente() {
        return this.cargo == CargoAccount.CLIENTE;
    }

    public boolean isLoggedIn() {
        return this != null;
    }

    public boolean isCadastrado() {
        return isCadastrado;
    }

    public void setCadastrado(boolean cadastrado) {
        isCadastrado = cadastrado;
    }

    public boolean isLogado() {
        return isLogado;
    }

    public void setLogado(boolean logado) {
        isLogado = logado;
    }

@Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return Objects.equals(getEmail(), account.getEmail()) && Objects.equals(getCpf(), account.getCpf());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getEmail(), getCpf());
    }
}
