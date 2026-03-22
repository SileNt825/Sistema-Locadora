package com.Locadora.model.Account;

import com.Locadora.model.Account.accountType.CargoAccount;

public class ClientAccount extends Account {

    public ClientAccount(String email, String cpf, String nome, String password) {
        super(email, cpf, nome, password, CargoAccount.CLIENTE);
        this.cargo = CargoAccount.CLIENTE;
    }
}
