package org.example.apresentacao;

import javax.swing.SwingUtilities;

public class Main {

    //MÉTODOS
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}
