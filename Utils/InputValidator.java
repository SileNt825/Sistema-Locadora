package com.Locadora.Utils;

import com.Locadora.model.Reservas.Reserva;
import com.Locadora.model.Vehicles.Veiculo;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.mindrot.jbcrypt.BCrypt;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class InputValidator {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String PLACA_REGEX = "^[A-Z]{3}[0-9][0-9A-Z][0-9]{2}$";
    private static final int ANO_MINIMO = 1900;
    private static final int SENHA_ADMIN_TAMANHO_MINIMO = 12;

    // ==================== SENHA ====================

    public static @NotNull List<String> validarSenha(String password) {
        List<String> erros = new ArrayList<>();
        if (password == null) {
            erros.add("senha não pode ser nula");
            return erros;
        }
        if (password.length() < 8) erros.add("mínimo 8 caracteres");
        if (!password.matches(".*[A-Z].*")) erros.add("uma letra maiúscula");
        if (!password.matches(".*[0-9].*")) erros.add("um número");
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) erros.add("um caractere especial");
        return erros;
    }

    public static boolean isSenhaValida(String password) {
        return validarSenha(password).isEmpty();
    }

    public static String hashSenha(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    public static boolean verificarSenha(String password, String hashedPassword) {
        return BCrypt.checkpw(password, hashedPassword);
    }

    public static boolean validarSenhaAdmin(String password, String masterKey) {
        if (password == null || masterKey == null) return false;
        if (!password.contains(masterKey)) return false;
        return password.length() >= SENHA_ADMIN_TAMANHO_MINIMO;
    }

    // ==================== CPF ====================

    public static boolean validarCPF(String CPF) {
        if (CPF == null || CPF.equals("00000000000") || CPF.equals("11111111111") ||
                CPF.equals("22222222222") || CPF.equals("33333333333") ||
                CPF.equals("44444444444") || CPF.equals("55555555555") ||
                CPF.equals("66666666666") || CPF.equals("77777777777") ||
                CPF.equals("88888888888") || CPF.equals("99999999999") ||
                (CPF.length() != 11)) {
            return false;
        }

        char dig10, dig11;
        int sm, i, r, num, peso;

        sm = 0; peso = 10;
        for (i = 0; i < 9; i++) {
            num = (int)(CPF.charAt(i) - 48);
            sm = sm + (num * peso);
            peso = peso - 1;
        }
        r = 11 - (sm % 11);
        if ((r == 10) || (r == 11)) dig10 = '0';
        else dig10 = (char)(r + 48);

        sm = 0; peso = 11;
        for (i = 0; i < 10; i++) {
            num = (int)(CPF.charAt(i) - 48);
            sm = sm + (num * peso);
            peso = peso - 1;
        }
        r = 11 - (sm % 11);
        if ((r == 10) || (r == 11)) dig11 = '0';
        else dig11 = (char)(r + 48);

        return (dig10 == CPF.charAt(9)) && (dig11 == CPF.charAt(10));
    }

    // ==================== EMAIL ====================

    public static boolean validarEmail(String email) {
        if (email == null) return false;
        String regex = "^[\\w!#$%&'*+/=?`{|}~^-]+(?:\\.[\\w!#$%&'*+/=?`{|}~^-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,6}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    // ==================== DATA ====================

    @Contract(pure = true)
    public static @NotNull LocalDate parseData(String data) throws DateTimeParseException {
        return LocalDate.parse(data, DATE_FORMAT);
    }

    public static boolean isDataValida(String data) {
        try {
            parseData(data);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    // ==================== PERIODO ====================

    public static boolean isPeriodoValido(LocalDate inicio, LocalDate fim) {
        return !fim.isBefore(inicio) && !fim.isEqual(inicio);
    }

    public static boolean validarPeriodoReserva(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null) return false;
        if (fim.isBefore(inicio)) return false;
        return !fim.isEqual(inicio);
    }

    // ==================== VEICULO ====================

    public static boolean validarPlaca(String placa) {
        if (placa == null) return false;
        return placa.matches(PLACA_REGEX);
    }

    public static boolean validarAno(int ano) {
        int anoAtual = LocalDate.now().getYear();
        return ano >= ANO_MINIMO && ano <= anoAtual + 1;
    }

    public static boolean validarValorDiaria(double valor) {
        return valor > 0;
    }

    // ==================== RESERVA ====================

    public static boolean isVeiculoDisponivelParaPeriodo(Veiculo v, LocalDate inicio, LocalDate fim) {
        if (v == null || inicio == null || fim == null) return false;
        if (!validarPeriodoReserva(inicio, fim)) return false;
        if (v.getHistoricoDeReservas() == null) return true;

        for (Reserva r : v.getHistoricoDeReservas()) {
            boolean conflito = inicio.isBefore(r.getFim()) && fim.isAfter(r.getInicio());
            if (conflito) return false;
        }
        return true;
    }
}
