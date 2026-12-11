package org.example.negocio.sys;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class Persistencia {

    //VARIÁVEIS
    public static final String ARQUIVO = "dados/giroblu.dat";

    //MÉTODOS
    public void salvar(SistemaGiroBlu sistema) throws IOException {
        salvar(sistema, Path.of(ARQUIVO));
    }

    public void salvar(SistemaGiroBlu sistema, Path caminho) throws IOException {
        Path pai = caminho.getParent();
        if (pai != null) {
            Files.createDirectories(pai);
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(caminho))) {
            oos.writeObject(sistema);
        }
    }

    public SistemaGiroBlu carregar() throws IOException, ClassNotFoundException {
        return carregar(Path.of(ARQUIVO));
    }

    public SistemaGiroBlu carregar(Path caminho) throws IOException, ClassNotFoundException {
        if (!Files.exists(caminho)) {
            return new SistemaGiroBlu();
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(caminho))) {
            return (SistemaGiroBlu) ois.readObject();
        }
    }
}
