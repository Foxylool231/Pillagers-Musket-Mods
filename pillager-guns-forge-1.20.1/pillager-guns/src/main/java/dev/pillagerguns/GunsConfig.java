package dev.pillagerguns;

import net.minecraftforge.common.ForgeConfigSpec;

/** Genera config/pillagerguns-common.toml */
public final class GunsConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue MUSKET_WEIGHT, BLUNDERBUSS_WEIGHT, PISTOL_WEIGHT,
        BAYONET_WEIGHT, SCOPE_WEIGHT, AMMO_MIN, AMMO_MAX;
    public static final ForgeConfigSpec.BooleanValue ALLOW_CROSSBOWS, DROP_AMMO;
    public static final ForgeConfigSpec.DoubleValue CROSSBOW_CHANCE, GUN_DROP_CHANCE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Pesos relativos de cada arma. 0 la desactiva. Si todos son 0 se usa el mosquete.")
            .push("armas");
        MUSKET_WEIGHT = b.defineInRange("mosquete", 60, 0, 1000);
        BLUNDERBUSS_WEIGHT = b.defineInRange("trabuco", 30, 0, 1000);
        PISTOL_WEIGHT = b.defineInRange("pistola", 10, 0, 1000);
        BAYONET_WEIGHT = b.defineInRange("mosqueteConBayoneta", 0, 0, 1000);
        SCOPE_WEIGHT = b.defineInRange("mosqueteConMira", 0, 0, 1000);
        GUN_DROP_CHANCE = b.comment("Probabilidad de soltar el arma al morir.")
            .defineInRange("probabilidadSoltarArma", 0.085, 0.0, 1.0);
        b.pop();

        b.push("ballestas");
        ALLOW_CROSSBOWS = b.comment("Permitir que algunos Pillagers conserven la ballesta.")
            .define("permitir", false);
        CROSSBOW_CHANCE = b.comment("Solo se usa si permitir = true.")
            .defineInRange("probabilidad", 0.2, 0.0, 1.0);
        b.pop();

        b.comment("Cartuchos de papel (musketmod:cartridge) por Pillager, contando cada recarga.")
            .push("municion");
        AMMO_MIN = b.comment("-1 = infinita (comportamiento original del Musket Mod).")
            .defineInRange("minimo", -1, -1, 64);
        AMMO_MAX = b.defineInRange("maximo", 16, 0, 64);
        DROP_AMMO = b.comment("Soltar los cartuchos sobrantes al morir (solo con munición limitada).")
            .define("soltarSobrantes", false);
        b.pop();

        SPEC = b.build();
    }
}
