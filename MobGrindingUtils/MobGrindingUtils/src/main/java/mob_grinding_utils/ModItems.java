package mob_grinding_utils;

import com.google.common.collect.ImmutableSet;
import mob_grinding_utils.components.MGUComponents;
import mob_grinding_utils.components.MGUStaticTooltip;
import mob_grinding_utils.items.*;
import mob_grinding_utils.util.RL;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Set;

// My Generic Item Registry ;)
public class ModItems {
    public static void init(IEventBus bus) {
        ITEMS.register(bus);
    }
    public static DeferredRegister.Items ITEMS = DeferredRegister.createItems(Reference.MOD_ID);

    public static final ResourceKey<EquipmentAsset> MONOCLE_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, RL.mgu("monocle"));

    public static DeferredItem<Item> FAN_UPGRADE_WIDTH = ITEMS.registerItem("fan_upgrade_width", $ -> new ItemFanUpgrade($.stacksTo(64), ItemFanUpgrade.UpgradeType.WIDTH));
    public static DeferredItem<Item> FAN_UPGRADE_HEIGHT = ITEMS.registerItem("fan_upgrade_height", $ -> new ItemFanUpgrade($.stacksTo(64), ItemFanUpgrade.UpgradeType.HEIGHT));
    public static DeferredItem<Item> FAN_UPGRADE_SPEED = ITEMS.registerItem("fan_upgrade_speed", $ -> new ItemFanUpgrade($.stacksTo(64), ItemFanUpgrade.UpgradeType.SPEED));
    public static DeferredItem<Item> FAN_DOWNGRADE_SLOW = ITEMS.registerItem("fan_downgrade_speed", $ -> new ItemFanUpgrade($.stacksTo(64), ItemFanUpgrade.UpgradeType.SLOW));
    public static DeferredItem<Item> ABSORPTION_UPGRADE = ITEMS.registerItem("absorption_upgrade", $ -> new ItemAbsorptionUpgrade($.stacksTo(64).component(MGUComponents.STATIC_TOOLTIP, MGUStaticTooltip.of(Component.translatable("tooltip.hopperupgrade").withStyle(ChatFormatting.YELLOW))), true));
    public static DeferredItem<Item> ABSORPTION_DOWNGRADE = ITEMS.registerItem("absorption_downgrade", $ -> new ItemAbsorptionUpgrade($.stacksTo(64).component(MGUComponents.STATIC_TOOLTIP, MGUStaticTooltip.of(Component.translatable("tooltip.hopperdowngrade").withStyle(ChatFormatting.YELLOW))), false)); //TODO finish implementing this once the mod compiles and can be tested.
    public static DeferredItem<Item> SAW_UPGRADE_ARTHROPOD = ITEMS.registerItem("saw_upgrade_arthropod", $ -> new ItemSawUpgrade($.stacksTo(64), ItemSawUpgrade.SawUpgradeType.ARTHROPOD));
    public static DeferredItem<Item> SAW_UPGRADE_BEHEADING = ITEMS.registerItem("saw_upgrade_beheading", $ -> new ItemSawUpgrade($.stacksTo(64), ItemSawUpgrade.SawUpgradeType.BEHEADING));
    public static DeferredItem<Item> SAW_UPGRADE_FIRE = ITEMS.registerItem("saw_upgrade_fire", $ -> new ItemSawUpgrade($.stacksTo(64), ItemSawUpgrade.SawUpgradeType.FIRE));
    public static DeferredItem<Item> SAW_UPGRADE_LOOTING = ITEMS.registerItem("saw_upgrade_looting", $ -> new ItemSawUpgrade($.stacksTo(64), ItemSawUpgrade.SawUpgradeType.LOOTING	));
    public static DeferredItem<Item> SAW_UPGRADE_SHARPNESS = ITEMS.registerItem("saw_upgrade_sharpness", $-> new ItemSawUpgrade($.stacksTo(64), ItemSawUpgrade.SawUpgradeType.SHARPNESS));
    public static DeferredItem<Item> SAW_UPGRADE_SMITE = ITEMS.registerItem("saw_upgrade_smite", $ -> new ItemSawUpgrade($.stacksTo(64), ItemSawUpgrade.SawUpgradeType.SMITE));
    public static DeferredItem<Item> MOB_SWAB = ITEMS.registerItem("mob_swab", $ -> new ItemMobSwab($.stacksTo(1), false));
    public static DeferredItem<Item> MOB_SWAB_USED = ITEMS.registerItem("mob_swab_used", $ -> new ItemMobSwab($.stacksTo(1), true));
    public static DeferredItem<Item> GM_CHICKEN_FEED = ITEMS.registerItem("gm_chicken_feed", $ -> new ItemGMChickenFeed($.stacksTo(1), ItemGMChickenFeed.FeedType.MOB));
    public static DeferredItem<Item> GM_CHICKEN_FEED_CURSED = ITEMS.registerItem("gm_chicken_feed_cursed", $ -> new ItemGMChickenFeed($.stacksTo(1), ItemGMChickenFeed.FeedType.CURSED));
    public static DeferredItem<Item> NUTRITIOUS_CHICKEN_FEED = ITEMS.registerItem("nutritious_chicken_feed", $ -> new ItemGMChickenFeed($.stacksTo(1), ItemGMChickenFeed.FeedType.NUTRITIOUS));
    public static DeferredItem<Item> FLUID_XP_BUCKET = ITEMS.registerItem("fluid_xp_bucket", $ -> new BucketItem(ModBlocks.FLUID_XP.get(), $.craftRemainder(Items.BUCKET).stacksTo(1)));
    public static DeferredItem<Item> NULL_SWORD = ITEMS.registerItem("null_sword", ItemImaginaryInvisibleNotReallyThereSword::new);
    public static DeferredItem<Item> ROTTEN_EGG = ITEMS.registerItem("rotten_egg", $ -> new ItemRottenEgg($.stacksTo(1)));
    public static DeferredItem<Item> GOLDEN_EGG = ITEMS.registerItem("golden_egg", $ -> new ItemGoldenEgg($.stacksTo(1)));
    public static DeferredItem<Item> SOLID_XP_MOULD_BLANK = ITEMS.registerItem("solid_xp_mould_blank", $ -> new ItemSolidXPMould($.stacksTo(64), ItemSolidXPMould.Mould.BLANK));
    public static DeferredItem<Item> SOLID_XP_MOULD_BABY = ITEMS.registerItem("solid_xp_mould_baby", $ -> new ItemSolidXPMould($.stacksTo(64), ItemSolidXPMould.Mould.BABY));
    public static DeferredItem<Item> SOLID_XP_BABY = ITEMS.registerItem("solid_xp_baby", $ -> new ItemSolidXP($.stacksTo(64).food((new FoodProperties.Builder()).nutrition(0).saturationModifier(0F).alwaysEdible().build()), 50));
    public static DeferredItem<Item> XP_SOLIDIFIER_UPGRADE = ITEMS.registerItem("xp_solidifier_upgrade", $ -> new ItemSolidifierUpgrade($.stacksTo(64)));
    public static DeferredItem<Item> SPAWNER_UPGRADE_WIDTH = ITEMS.registerItem("spawner_upgrade_width", $ -> new ItemSpawnerUpgrade($.stacksTo(64), ItemSpawnerUpgrade.SpawnerUpgrade.WIDTH));
    public static DeferredItem<Item> SPAWNER_UPGRADE_HEIGHT = ITEMS.registerItem("spawner_upgrade_height", $ -> new ItemSpawnerUpgrade($.stacksTo(64), ItemSpawnerUpgrade.SpawnerUpgrade.HEIGHT));
    public static DeferredItem<Item> MONOCLE = ITEMS.registerItem("monocle", $ -> new ItemMonocle($.stacksTo(1).durability(256).component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
                    .setAsset(MONOCLE_ASSET).setEquipSound(ArmorMaterials.CHAINMAIL.equipSound()).build()).repairable(Items.IRON_INGOT)));
    //public static RegistryObject<Item> SPAWNEGG = ITEMS.register("witheregg", () -> new SpawnEggItem(EntityType.WITHER, 0x0, 0xffffff, new Item.Properties().group(MobGrindingUtils.TAB)));

    public static final Set<DeferredItem<Item>> TAB_ORDER = ImmutableSet.of(
        FAN_UPGRADE_HEIGHT, FAN_UPGRADE_WIDTH, FAN_UPGRADE_SPEED, FAN_DOWNGRADE_SLOW,
        SAW_UPGRADE_FIRE, SAW_UPGRADE_SMITE, SAW_UPGRADE_ARTHROPOD, SAW_UPGRADE_BEHEADING, SAW_UPGRADE_LOOTING, SAW_UPGRADE_SHARPNESS,
        ABSORPTION_UPGRADE, ABSORPTION_DOWNGRADE, MOB_SWAB, MOB_SWAB_USED, FLUID_XP_BUCKET, ROTTEN_EGG, GOLDEN_EGG,
        SOLID_XP_MOULD_BLANK, SOLID_XP_MOULD_BABY, SOLID_XP_BABY, XP_SOLIDIFIER_UPGRADE,
        SPAWNER_UPGRADE_HEIGHT, SPAWNER_UPGRADE_WIDTH, MONOCLE, NUTRITIOUS_CHICKEN_FEED, GM_CHICKEN_FEED, GM_CHICKEN_FEED_CURSED
    );
}