package dev.pillagerguns;

/** Selección aleatoria por pesos. Sin dependencias de Minecraft. */
public final class WeaponRoller {
    /** roll está en [0, 1). Devuelve el índice elegido, o 0 si no hay pesos. */
    public static int pick(double roll, int... weights) {
        int total = 0;
        for (int w : weights) total += w;
        double point = roll * total;
        for (int i = 0; i < weights.length; i++) {
            point -= weights[i];
            if (point < 0) return i;
        }
        return 0;
    }
}
