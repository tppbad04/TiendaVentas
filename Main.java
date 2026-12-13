package com.tienda;

import util.ConexionBD;
import vista.MenuPrincipal;

public class Main {
    public static void main(String[] args) {
        try {
            new MenuPrincipal().iniciar();
        } finally {
            ConexionBD.cerrar();
        }
    }
}
