package br.com.pokedex.importacao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SqlInsertParser {

    private static final Pattern INSERT =
            Pattern.compile("INSERT\\s+INTO\\s+(\\w+)\\s*\\(([^)]*)\\)\\s*VALUES", Pattern.CASE_INSENSITIVE);

    public Map<String, List<Map<String, String>>> ler(String sql) {
        Map<String, List<Map<String, String>>> tabelas = new LinkedHashMap<>();
        Matcher matcher = INSERT.matcher(sql);

        while (matcher.find()) {
            String tabela = matcher.group(1).toLowerCase();
            List<String> colunas = lerColunas(matcher.group(2));
            List<List<String>> linhas = lerLinhas(sql, matcher.end());

            List<Map<String, String>> registros = tabelas.computeIfAbsent(tabela, chave -> new ArrayList<>());
            for (List<String> valores : linhas) {
                if (valores.size() != colunas.size()) {
                    throw new IllegalArgumentException("Linha com " + valores.size() + " valores na tabela " + tabela
                            + ", esperado " + colunas.size());
                }
                Map<String, String> registro = new LinkedHashMap<>();
                for (int i = 0; i < colunas.size(); i++) {
                    registro.put(colunas.get(i), valores.get(i));
                }
                registros.add(registro);
            }
        }
        return tabelas;
    }

    private List<String> lerColunas(String texto) {
        List<String> colunas = new ArrayList<>();
        for (String coluna : texto.split(",")) {
            colunas.add(coluna.replace("`", "").trim());
        }
        return colunas;
    }

    private List<List<String>> lerLinhas(String sql, int inicio) {
        List<List<String>> linhas = new ArrayList<>();
        List<String> linha = null;
        StringBuilder valor = new StringBuilder();
        boolean dentroDeTexto = false;

        for (int i = inicio; i < sql.length(); i++) {
            char c = sql.charAt(i);

            if (dentroDeTexto) {
                if (c != '\'') {
                    valor.append(c);
                } else if (i + 1 < sql.length() && sql.charAt(i + 1) == '\'') {
                    valor.append('\'');
                    i++;
                } else {
                    dentroDeTexto = false;
                }
            } else if (c == '\'') {
                dentroDeTexto = true;
            } else if (c == ';') {
                break;
            } else if (c == '(') {
                linha = new ArrayList<>();
                valor.setLength(0);
            } else if (c == ',' && linha != null) {
                linha.add(valor.toString().trim());
                valor.setLength(0);
            } else if (c == ')' && linha != null) {
                linha.add(valor.toString().trim());
                linhas.add(linha);
                linha = null;
            } else if (linha != null) {
                valor.append(c);
            }
        }
        return linhas;
    }
}
