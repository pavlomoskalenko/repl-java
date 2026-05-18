package org.example.repl_java;

public class Main {

    public static Terminal terminal; // to be refactored

    public static void main(String[] args) throws Exception {
        terminal = new Terminal();
        terminal.run();
    }

}
