package com.Locadora.model.Vehicles;

import com.Locadora.CarTypeEnums.CarType;
import com.Locadora.ColorEnums.CarColors;

public class Carro extends Veiculo{
    private CarType carType;
    private String tipoCambio;
    private Integer numeroDePortas;
    private boolean arCondicionado;
    private CarColors colors;

    public Carro(String placa, String marca, String modelo, Integer ano, Double valorDiaria, CarColors colors, CarType carType, String tipoCambio, Integer numeroDePortas) {
        super(placa, marca, modelo, ano, valorDiaria);
        this.carType = carType;
        this.tipoCambio = tipoCambio;
        this.numeroDePortas = numeroDePortas;
        this.arCondicionado = false;
        this.colors = colors;
    }

    public CarType getCarType() {
        return carType;
    }

    public void setCarType(CarType carType) {
        this.carType = carType;
    }

    public String getTipoCambio() {
        return tipoCambio;
    }

    public void setTipoCambio(String tipoCambio) {
        this.tipoCambio = tipoCambio;
    }

    public CarColors getColors() {
        return colors;
    }

    public void setColors(CarColors colors) {
        this.colors = colors;
    }

    public Integer getNumeroDePortas() {
        return numeroDePortas;
    }

    public void setNumeroDePortas(Integer numeroDePortas) {
        this.numeroDePortas = numeroDePortas;
    }

    public boolean isArCondicionado() {
        return arCondicionado;
    }

    public void setArCondicionado(boolean arCondicionado) {
        this.arCondicionado = arCondicionado;
    }

    @Override
    double calcularSeguro(CarType type) {
        return switch (type){
            case LUXO -> this.getValorDiaria() + this.getValorDiaria() * 0.3;
            case ECONOMICO -> this.getValorDiaria() - this.getValorDiaria() * 0.3;
            case INTERMEDIARIO -> this.getValorDiaria() * 0.3;
        };
    }
}
