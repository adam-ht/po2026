package agh.po.sluza.app;

import javafx.application.Application;

import java.io.IOException;

public class Main { // Nie dziedziczy po Application, dzięki czemu działa zwykłe Run w IntelliJ

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && args[0].equals("console")) {
            new ConsoleApp().run();
        } else {
            Application.launch(WindowApp.class, args);
        }
    }
}
