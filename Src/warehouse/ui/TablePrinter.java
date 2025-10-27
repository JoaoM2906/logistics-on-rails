package Src.warehouse.ui;

import java.util.*;
import java.util.function.Function;

/** Impressão tabular simples para a CLI. */
public class TablePrinter {
    public static <T> void print(List<T> rows, List<Col<T, ?>> cols) {
        if (rows == null || rows.isEmpty()) { System.out.println("(sem registos)"); return; }
        int[] w = new int[cols.size()];
        for (int i=0;i<cols.size();i++) w[i] = cols.get(i).name.length();
        for (T r: rows) for (int i=0;i<cols.size();i++)
            w[i] = Math.max(w[i], String.valueOf(cols.get(i).getter.apply(r)).length());

        // header
        StringBuilder sb = new StringBuilder();
        for (int i=0;i<cols.size();i++)
            sb.append(pad(cols.get(i).name, w[i])).append(i==cols.size()-1?"":"  ");
        System.out.println(sb);

        // rows
        for (T r: rows) {
            sb.setLength(0);
            for (int i=0;i<cols.size();i++)
                sb.append(pad(String.valueOf(cols.get(i).getter.apply(r)), w[i]))
                        .append(i==cols.size()-1?"":"  ");
            System.out.println(sb);
        }
    }
    private static String pad(String s, int w){ return String.format("%-" + w + "s", s); }
}

/** Coluna genérica para TablePrinter. */
class Col<T,R> {
    final String name;
    final Function<T,R> getter;
    Col(String n, Function<T,R> g){ name=n; getter=g; }
}