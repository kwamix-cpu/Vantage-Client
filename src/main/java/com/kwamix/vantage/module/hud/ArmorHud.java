package com.kwamix.vantage.module.hud;

import com.kwamix.vantage.module.HudModule;
import com.kwamix.vantage.platform.HudGraphics;
import com.kwamix.vantage.setting.BooleanSetting;
import com.kwamix.vantage.setting.ModeSetting;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Your armour and held item, with how much durability each has left. */
public final class ArmorHud extends HudModule {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private final BooleanSetting showHeld = add(new BooleanSetting("show_held", "Show Held Item", true));
    private final ModeSetting durability = add(new ModeSetting("durability", "Durability", "Percent", "Percent", "Points", "Off"));
    private final BooleanSetting warning = add(new BooleanSetting("warning", "Low Durability Warning", true));

    public ArmorHud() { super("armor", "Armor Status", "Armour and held item with durability.", true, 1.0, 0.55); }

    private List<ItemStack> stacks(boolean editing) {
        List<ItemStack> out = new ArrayList<>();
        if (mc.player == null) return out; // item data isn't loaded outside a world, so the preview draws placeholders
        for (EquipmentSlot slot : SLOTS) {
            ItemStack s = mc.player.getItemBySlot(slot);
            if (!s.isEmpty()) out.add(s);
        }
        if (showHeld.get() && !mc.player.getMainHandItem().isEmpty()) out.add(mc.player.getMainHandItem());
        return out;
    }

    private String label(ItemStack s) {
        if (durability.is("Off") || !s.isDamageableItem()) return s.getCount() > 1 ? String.valueOf(s.getCount()) : "";
        int left = s.getMaxDamage() - s.getDamageValue();
        return durability.is("Points") ? String.valueOf(left) : Math.round(100.0 * left / s.getMaxDamage()) + "%";
    }

    @Override public int width() { return 16 + 6 + (durability.is("Off") ? 0 : mc.font.width("100%") + 4) + 4; }
    private int previewSlots() { return showHeld.get() ? 5 : 4; }

    @Override public int height() {
        int n = mc.player == null ? previewSlots() : stacks(true).size();
        return Math.max(1, n) * 18 + 4;
    }

    @Override
    protected void draw(HudGraphics g, int x, int y, boolean editing) {
        int yy = y + 2;
        if (mc.player == null) {
            if (!editing) return;
            for (int i = 0; i < previewSlots(); i++) {
                g.rounded(x + 3, yy + 1, x + 19, yy + 17, 3, 0x6022CCE6);
                if (!durability.is("Off")) g.text(durability.is("Points") ? "1561" : "100%", x + 23, yy + 5, 0xFFFFFFFF, textShadow.get());
                yy += 18;
            }
            return;
        }
        for (ItemStack s : stacks(editing)) {
            g.item(s, x + 3, yy + 1);
            String text = label(s);
            if (!text.isEmpty()) {
                int color = 0xFFFFFFFF;
                if (warning.get() && s.isDamageableItem()) {
                    double f = (s.getMaxDamage() - s.getDamageValue()) / (double) s.getMaxDamage();
                    color = f < 0.1 ? 0xFFEF4444 : f < 0.25 ? 0xFFF59E0B : 0xFFFFFFFF;
                }
                g.text(text, x + 23, yy + 5, color, textShadow.get());
            }
            yy += 18;
        }
    }
}
