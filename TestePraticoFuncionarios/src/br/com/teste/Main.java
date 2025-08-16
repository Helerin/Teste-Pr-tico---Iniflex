package br.com.teste;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    private static final DateTimeFormatter BR_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat BR_MOEDA = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private static final BigDecimal SALARIO_MINIMO = new BigDecimal("1212.00");

    public static void main(String[] args) {

        List<Funcionario> funcionarios = new ArrayList<>(List.of(
                new Funcionario("Maria",  LocalDate.of(2000, 10, 18), new BigDecimal("2009.44"), "Operador"),
                new Funcionario("João",   LocalDate.of(1990,  5, 12), new BigDecimal("2284.38"), "Operador"),
                new Funcionario("Caio",   LocalDate.of(1961,  5,  2), new BigDecimal("9836.14"), "Coordenador"),
                new Funcionario("Miguel", LocalDate.of(1988, 10, 14), new BigDecimal("19119.88"),"Diretor"),
                new Funcionario("Alice",  LocalDate.of(1995,  1,  5), new BigDecimal("2234.68"), "Recepcionista"),
                new Funcionario("Heitor", LocalDate.of(1999, 11, 19), new BigDecimal("1582.72"), "Operador"),
                new Funcionario("Arthur", LocalDate.of(1993,  3, 31), new BigDecimal("4071.84"), "Contador"),
                new Funcionario("Laura",  LocalDate.of(1994,  7,  8), new BigDecimal("3017.45"), "Gerente"),
                new Funcionario("Heloísa",LocalDate.of(2003,  5, 24), new BigDecimal("1606.85"), "Eletricista"),
                new Funcionario("Helena", LocalDate.of(1996,  9,  2), new BigDecimal("2799.93"), "Gerente")
        ));


        funcionarios.removeIf(f -> f.getNome().equalsIgnoreCase("João"));

 
        titulo("3.3 – Lista de funcionários");
        funcionarios.forEach(Main::imprimeFuncionario);


        titulo("3.4 – Aumento de 10% (atualizado na lista)");
        funcionarios.forEach(f ->
                f.setSalario(f.getSalario().multiply(new BigDecimal("1.10")).setScale(2, RoundingMode.HALF_UP))
        );
        funcionarios.forEach(Main::imprimeFuncionario);


        Map<String, List<Funcionario>> porFuncao = funcionarios.stream()
                .collect(Collectors.groupingBy(Funcionario::getFuncao, LinkedHashMap::new, Collectors.toList()));


        titulo("3.6 – Funcionários agrupados por função");
        porFuncao.forEach((funcao, lista) -> {
            System.out.println("Função: " + funcao);
            lista.forEach(Main::imprimeFuncionario);
            System.out.println();
        });


        titulo("3.7 – Aniversariantes (meses 10 e 12)");
        funcionarios.stream()
                .filter(f -> {
                    int m = f.getDataNascimento().getMonthValue();
                    return m == 10 || m == 12;
                })
                .forEach(Main::imprimeFuncionario);


        titulo("3.8 – Funcionário com maior idade");
        funcionarios.stream()
                .min(Comparator.comparing(Funcionario::getDataNascimento)) // mais velho = data mais antiga
                .ifPresent(f -> System.out.printf("Maior idade: %s (%d anos)%n",
                        f.getNome(), calculaIdade(f.getDataNascimento())));


        titulo("3.9 – Funcionários por ordem alfabética");
        funcionarios.stream()
                .sorted(Comparator.comparing(Funcionario::getNome, String.CASE_INSENSITIVE_ORDER))
                .forEach(Main::imprimeFuncionario);


        titulo("3.10 – Total dos salários");
        BigDecimal total = funcionarios.stream()
                .map(Funcionario::getSalario)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("Total: " + BR_MOEDA.format(total));


        titulo("3.11 – Equivalência em salários mínimos");
        funcionarios.forEach(f -> {
            BigDecimal qtdMinimos = f.getSalario().divide(SALARIO_MINIMO, 2, RoundingMode.HALF_UP);
            System.out.printf("%s: %s %n",
                    f.getNome(),
                    BR_MOEDA.format(f.getSalario()),
                    qtdMinimos.toPlainString());
        });
    }


    private static int calculaIdade(LocalDate nascimento) {
        return Period.between(nascimento, LocalDate.now()).getYears();
    }

    private static void imprimeFuncionario(Funcionario f) {
        System.out.printf("Nome: %-10s | Nasc: %s | Salário: %s | Função: %s%n",
                f.getNome(),
                f.getDataNascimento().format(BR_DATE),
                BR_MOEDA.format(f.getSalario()),
                f.getFuncao());
    }

    private static void titulo(String t) {
        System.out.println();
        System.out.println("==== " + t + " ====");
    }
}
