package com.sportcenter.sportcenter.service;

import java.util.regex.Pattern;

public class PasswordValidator {

    private static final Pattern MINUSCULA = Pattern.compile("[a-z]");

    private static final Pattern MAYUSCULA = Pattern.compile("[A-Z]");

    private static final Pattern NUMERO = Pattern.compile("[0-9]");

    private static final Pattern CARACTER_ESPECIAL = Pattern.compile("[^A-Za-z0-9\\s]");

    public static boolean esValida(String password) {

        if (password == null || password.length() < 8) {
            return false;
        }

        return MINUSCULA.matcher(password).find()
                && MAYUSCULA.matcher(password).find()
                && NUMERO.matcher(password).find()
                && CARACTER_ESPECIAL.matcher(password).find();
    }
}