package meowtail;

import javax.swing.*;
import java.nio.file.*;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->{
            Theme.apply();
            Path save = Paths.get(System.getProperty("user.home"), "Meowtail-save.properties");
            new Window(new Shop(save)).setVisible(true);
        });
    }
}
