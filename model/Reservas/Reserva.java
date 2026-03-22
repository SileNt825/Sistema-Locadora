package com.Locadora.model.Reservas;

import java.time.LocalDate;

public class Reserva {
    private LocalDate inicio;
    private LocalDate fim;

    public Reserva(LocalDate inicio, LocalDate fim) {
        this.inicio = inicio;
        this.fim = fim;
    }

    public LocalDate getInicio() { return inicio; }
    public LocalDate getFim() { return fim; }
}