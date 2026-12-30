package info.mudbourn.mmscombat.loadout;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public enum ItemKind implements StringRepresentable {

    SWORD(
        Items.IRON_SWORD,
        "minecraft:swords",
        "rpg_series:weapon_type/sword",
        "rpg_series:weapon_type/claymore",
        "rpg_series:weapon_type/spell_blade"
    ),
    AXE(
        Items.IRON_AXE,
        "minecraft:axes",
        "rpg_series:weapon_type/double_axe"
    ),
    MACE(
        Items.MACE,
        "c:tools/mace",
        "rpg_series:weapon_type/mace",
        "rpg_series:weapon_type/hammer"
    ),
    SPEAR(
        Items.IRON_SPEAR,
        "minecraft:spears",
        "c:tools/trident",
        "rpg_series:weapon_type/spear",
        "rpg_series:weapon_type/glaive"
    ),
    DAGGER(
        Items.FLINT,
        "rpg_series:weapon_type/dagger",
        "rpg_series:weapon_type/sickle"
    ),
    STAFF(
        Items.BLAZE_ROD,
        "rpg_series:weapon_type/damage_staff",
        "rpg_series:weapon_type/damage_wand",
        "rpg_series:weapon_type/healing_staff",
        "rpg_series:weapon_type/healing_wand",
        "rpg_series:weapon_type/spell_scythe"
    ),
    BOW(
        Items.BOW,
        "c:tools/bow",
        "rpg_series:weapon_type/long_bow",
        "rpg_series:weapon_type/short_bow"
    ),
    CROSSBOW(
        Items.CROSSBOW,
        "c:tools/crossbow",
        "rpg_series:weapon_type/heavy_crossbow",
        "rpg_series:weapon_type/rapid_crossbow"
    ),
    ARROW(
        Items.ARROW,
        "minecraft:arrows"
    ),
    SHIELD(
        Items.SHIELD,
        "c:tools/shield",
        "rpg_series:weapon_type/shield"
    ),
    PICKAXE(
        Items.IRON_PICKAXE,
        "minecraft:pickaxes"
    ),
    SHOVEL(
        Items.IRON_SHOVEL,
        "minecraft:shovels"
    ),
    HOE(
        Items.IRON_HOE,
        "minecraft:hoes"
    ),
    FOOD(
        Items.COOKED_BEEF,
        "c:foods"
    ),
    POTION(
        Items.POTION,
        "c:potions"
    ),
    BLOCK(Items.COBBLESTONE);

    public static final Codec<ItemKind> CODEC = StringRepresentable.fromEnum(ItemKind::values);

    public static final StreamCodec<ByteBuf, ItemKind> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(
        id -> values()[Math.floorMod(id, values().length)],
        ItemKind::ordinal
    );

    private final Item icon;
    private final List<TagKey<Item>> tags;

    ItemKind(Item icon, String... tags) {
        this.icon = icon;

        this.tags = Stream.of(tags)
            .map(tag -> TagKey.create(
                Registries.ITEM,
                Identifier.parse(tag)
            ))
            .toList();
    }

    public Item icon() {
        return icon;
    }

    public Component label() {
        return Component.translatable("mms_combat.loadout.kind." + getSerializedName());
    }

    public boolean matches(ItemStack stack) {
        if (this == BLOCK) {
            return stack.getItem() instanceof BlockItem;
        }

        return tags.stream().anyMatch(stack::is);
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
