package com.practice;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import com.practice.cli.TaskCli;
import com.practice.infrastructure.ServiceFactory;

/**
 * Punto de entrada. Con argumentos ejecuta un comando ({@code task add "idea" -p alta});
 * sin argumentos abre el modo interactivo.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        TaskCli cli = new TaskCli(ServiceFactory.sqlite(), out, err);

        if (args.length > 0) {
            System.exit(cli.run(args));
        }
        cli.interactive(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)));
    }
}
