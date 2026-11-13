package br.com.cinedesk.view;

import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.Color;

public final class Tema {

    /* ============ PALETA DE CORES feitas pelo Fabricio============ */
    public static final Color VINHO = new Color(116, 25, 25);
    public static final Color BRANCO = Color.WHITE;

    private Tema(){
    }

    //bordas da box
    //margem interna dos formulários (janelas de cadastro)
    public static Border bordaFormulario(){
        return new EmptyBorder(15, 15, 10, 15);
    }
}
