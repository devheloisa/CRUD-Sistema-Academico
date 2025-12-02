package br.com.seuapp.crud_sistema_academico.utils;

public class Validador {

    public static boolean isVazio(String s) {
        return s == null || s.trim().isEmpty();
    }
}
