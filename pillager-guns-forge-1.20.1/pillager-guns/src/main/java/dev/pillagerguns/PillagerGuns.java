package dev.pillagerguns;

import ewewukek.musketmod.GunItem;
import ewewukek.musketmod.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

/**
 * Solo cambia el equipamiento. La recarga, el disparo, las animaciones y la IA
 * son las del propio Musket Mod (PillagerMixin + RangedGunAttackGoal).
 */
@Mod(PillagerGuns.MODID)
public class PillagerGuns {
    public static final String MODID = "pillagerguns";

    private static final String DONE = "pillagerguns_equipped";
    private static final String KEEP_CROSSBOW = "pillagerguns_crossbow";
    private static final String AMMO = "pillagerguns_ammo";
    private static final String WAS_LOADED = "pillagerguns_loaded";
    private static final String MELEE = "pillagerguns_melee";

    public PillagerGuns() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, GunsConfig.SPEC);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, this::onJoin);
        MinecraftForge.EVENT_BUS.addListener(this::onEquipmentChange);
        MinecraftForge.EVENT_BUS.addListener(this::onTick);
        MinecraftForge.EVENT_BUS.addListener(this::onDrops);
    }

    /** Ocurre después de finalizeSpawn y de las mejoras de raid (applyRaidBuffs). */
    private void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Pillager pillager)) return;
        CompoundTag data = pillager.getPersistentData();

        // Las metas de IA no se guardan en disco: hay que volver a añadirlas.
        if (data.getBoolean(MELEE)) addMeleeGoal(pillager);
        if (data.getBoolean(DONE)) return;

        ItemStack held = pillager.getMainHandItem();
        // Se respeta cualquier otra arma que haya puesto un comando u otro mod.
        if (!held.is(net.minecraft.world.item.Items.CROSSBOW) && !held.is(Items.PISTOL)) return;
        data.putBoolean(DONE, true);

        if (GunsConfig.ALLOW_CROSSBOWS.get()
                && pillager.getRandom().nextDouble() < GunsConfig.CROSSBOW_CHANCE.get()) {
            data.putBoolean(KEEP_CROSSBOW, true);
            if (!held.is(net.minecraft.world.item.Items.CROSSBOW)) {
                pillager.setItemSlot(EquipmentSlot.MAINHAND,
                    new ItemStack(net.minecraft.world.item.Items.CROSSBOW));
            }
            return;
        }
        giveGun(pillager);
    }

    /** Red de seguridad: otra fuente vuelve a poner una ballesta. */
    private void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof Pillager pillager) || pillager.level().isClientSide) return;
        if (event.getSlot() != EquipmentSlot.MAINHAND) return;
        if (!event.getTo().is(net.minecraft.world.item.Items.CROSSBOW)) return;
        CompoundTag data = pillager.getPersistentData();
        if (data.getBoolean(KEEP_CROSSBOW) || data.getBoolean(MELEE)) return;
        data.putBoolean(DONE, true);
        giveGun(pillager);
    }

    private void giveGun(Pillager pillager) {
        int index = WeaponRoller.pick(pillager.getRandom().nextDouble(),
            GunsConfig.MUSKET_WEIGHT.get(),
            GunsConfig.BLUNDERBUSS_WEIGHT.get(),
            GunsConfig.PISTOL_WEIGHT.get(),
            GunsConfig.BAYONET_WEIGHT.get(),
            GunsConfig.SCOPE_WEIGHT.get());
        Item[] guns = {
            Items.MUSKET, Items.BLUNDERBUSS, Items.PISTOL,
            Items.MUSKET_WITH_BAYONET, Items.MUSKET_WITH_SCOPE
        };
        pillager.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(guns[index]));
        pillager.setDropChance(EquipmentSlot.MAINHAND, GunsConfig.GUN_DROP_CHANCE.get().floatValue());

        int min = GunsConfig.AMMO_MIN.get();
        int max = Math.max(min, GunsConfig.AMMO_MAX.get());
        int ammo = min < 0 ? -1 : min + pillager.getRandom().nextInt(max - min + 1);
        pillager.getPersistentData().putInt(AMMO, ammo);
    }

    /**
     * El Musket Mod no consume munición en mobs, así que se cuenta aquí:
     * un cartucho cada vez que el arma pasa de descargada a cargada.
     */
    private void onTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Pillager pillager) || pillager.level().isClientSide) return;
        CompoundTag data = pillager.getPersistentData();
        if (!data.contains(AMMO) || data.getBoolean(MELEE)) return;
        int ammo = data.getInt(AMMO);
        if (ammo < 0) return; // infinita

        ItemStack held = pillager.getMainHandItem();
        if (!(held.getItem() instanceof GunItem)) return;

        boolean loaded = GunItem.isLoaded(held);
        if (loaded && !data.getBoolean(WAS_LOADED) && ammo > 0) {
            data.putInt(AMMO, --ammo);
        }
        data.putBoolean(WAS_LOADED, loaded);

        if (!loaded && ammo <= 0) {
            // Sin cartuchos: pasa a combate cuerpo a cuerpo.
            data.putBoolean(MELEE, true);
            pillager.stopUsingItem();
            pillager.setItemSlot(EquipmentSlot.MAINHAND,
                new ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
            pillager.setDropChance(EquipmentSlot.MAINHAND, 0.0f);
            addMeleeGoal(pillager);
        }
    }

    private void addMeleeGoal(Pillager pillager) {
        pillager.goalSelector.addGoal(3, new MeleeAttackGoal(pillager, 1.0, false));
    }

    private void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Pillager pillager) || !GunsConfig.DROP_AMMO.get()) return;
        int ammo = pillager.getPersistentData().getInt(AMMO);
        if (ammo <= 0) return;
        ItemStack cartridges = new ItemStack(Items.CARTRIDGE);
        cartridges.setCount(Math.min(ammo, cartridges.getMaxStackSize()));
        event.getDrops().add(new ItemEntity(pillager.level(),
            pillager.getX(), pillager.getY(), pillager.getZ(), cartridges));
    }
}
