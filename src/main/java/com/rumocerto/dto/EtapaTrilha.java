package com.rumocerto.dto;

public class EtapaTrilha {

    private final int ordem;
    private final String habilidade;
    private final String estudar;
    private final String praticar;
    private final String material;
    private final String link;

    public EtapaTrilha(
            int ordem,
            String habilidade,
            String estudar,
            String praticar,
            String material,
            String link) {

        this.ordem = ordem;
        this.habilidade = habilidade;
        this.estudar = estudar;
        this.praticar = praticar;
        this.material = material;
        this.link = link;
    }

    public int getOrdem() {
        return ordem;
    }

    public String getHabilidade() {
        return habilidade;
    }

    public String getEstudar() {
        return estudar;
    }

    public String getPraticar() {
        return praticar;
    }

    public String getMaterial() {
        return material;
    }

    public String getLink() {
        return link;
    }
}