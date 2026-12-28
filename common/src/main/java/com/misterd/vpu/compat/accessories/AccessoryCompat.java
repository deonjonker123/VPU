package com.misterd.vpu.compat.accessories;

import com.misterd.vpu.util.ItemSlot;
import com.mojang.logging.LogUtils;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class AccessoryCompat {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String ACCESSORIES = "io.wispforest.accessories.";
    private static final String CURIOS = "top.theillusivec4.curios.api.";
    private static final String TRINKETS = "dev.emi.trinkets.api.";

    private interface SlotFinder {
        void find(Player player, Map<String, ItemSlot> slots) throws ReflectiveOperationException;
    }

    private record AccessorySlot(Supplier<ItemStack> getter, Consumer<ItemStack> setter, Supplier<Object> dropRule) implements ItemSlot {

        @Override
        public ItemStack get() {
            try {
                return getter.get();
            } catch (RuntimeException e) {
                LOGGER.error("Failed to read an accessory slot", e);
                return ItemStack.EMPTY;
            }
        }

        @Override
        public boolean set(ItemStack stack) {
            try {
                Item item = stack.getItem();
                int count = stack.getCount();
                setter.accept(stack.copy());
                ItemStack result = getter.get();
                return result.is(item) && result.getCount() == count;
            } catch (RuntimeException e) {
                LOGGER.error("Failed to change an accessory slot", e);
                return false;
            }
        }

        @Override
        public boolean dropsOnDeath() {
            try {
                if (EnchantmentHelper.has(get(), EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) return false;
                String rule = String.valueOf(dropRule.get());
                return !rule.equals("KEEP") && !rule.equals("ALWAYS_KEEP") && !rule.equals("DESTROY");
            } catch (RuntimeException e) {
                LOGGER.error("Failed to read an accessory's drop rule", e);
                return false;
            }
        }
    }

    public static Map<String, ItemSlot> getSlots(Player player) {
        Map<String, ItemSlot> slots = new LinkedHashMap<>();
        if (Balm.isModLoaded("accessories")) addSlots(AccessoryCompat::addAccessories, player, slots);
        if (isUsed("curios", "cclayer")) addSlots(AccessoryCompat::addCurios, player, slots);
        if (isUsed("trinkets", "tclayer")) addSlots(AccessoryCompat::addTrinkets, player, slots);
        return slots;
    }

    private static boolean isUsed(String mod, String replacement) {
        return Balm.isModLoaded(mod) && !Balm.isModLoaded(replacement) && !Balm.isModLoaded("accessories_compat_layer");
    }

    private static void addSlots(SlotFinder finder, Player player, Map<String, ItemSlot> slots) {
        try {
            finder.find(player, slots);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LOGGER.error("Failed to find accessory slots", e);
        }
    }

    private static void addAccessories(Player player, Map<String, ItemSlot> slots) throws ReflectiveOperationException {
        Class<?> containerType = Class.forName(ACCESSORIES + "api.AccessoriesContainer");
        Class<?> referenceType = Class.forName(ACCESSORIES + "api.slot.SlotReference");
        Method getCapability = Class.forName(ACCESSORIES + "api.AccessoriesCapability").getMethod("getOptionally", LivingEntity.class);
        Method getContainers = Class.forName(ACCESSORIES + "api.AccessoriesCapability").getMethod("getContainers");
        Method getStacks = containerType.getMethod("getAccessories");
        Method getCosmeticStacks = containerType.getMethod("getCosmeticAccessories");
        Method getSlotType = containerType.getMethod("slotType");
        Method getSlotRule = Class.forName(ACCESSORIES + "api.slot.SlotType").getMethod("dropRule");
        Method createReference = referenceType.getMethod("of", LivingEntity.class, String.class, int.class);
        Method getAccessory = Class.forName(ACCESSORIES + "api.AccessoriesAPI").getMethod("getOrDefaultAccessory", ItemStack.class);
        Method getItemRule = Class.forName(ACCESSORIES + "api.Accessory").getMethod("getDropRule", ItemStack.class, referenceType, DamageSource.class);
        GameRules.Key<?> keepRule = (GameRules.Key<?>) Class.forName(ACCESSORIES + "Accessories").getField("RULE_KEEP_ACCESSORY_INVENTORY").get(null);

        Optional<?> capability = (Optional<?>) call(getCapability, null, player);
        if (capability.isEmpty()) return;

        for (Map.Entry<?, ?> entry : ((Map<?, ?>) call(getContainers, capability.get())).entrySet()) {
            String name = (String) entry.getKey();
            Object container = entry.getValue();
            for (boolean cosmetic : new boolean[]{false, true}) {
                Container stacks = (Container) call(cosmetic ? getCosmeticStacks : getStacks, container);
                for (int i = 0; i < stacks.getContainerSize(); i++) {
                    int index = i;
                    slots.put((cosmetic ? "accessories_cosmetic:" : "accessories:") + name + ":" + index, new AccessorySlot(
                            () -> stacks.getItem(index),
                            stack -> stacks.setItem(index, stack),
                            () -> {
                                if (player.level().getGameRules().getRule(keepRule).toString().equals("true")) return "KEEP";

                                Object slotType = call(getSlotType, container);
                                Object rule = slotType == null ? null : call(getSlotRule, slotType);
                                if (!isDefault(rule)) return rule;

                                ItemStack stack = stacks.getItem(index);
                                Object reference = call(createReference, null, player, name, index);
                                return call(getItemRule, call(getAccessory, null, stack), stack, reference, getDamageSource(player));
                            }));
                }
            }
        }
    }

    private static void addCurios(Player player, Map<String, ItemSlot> slots) throws ReflectiveOperationException {
        Method getInventory = Class.forName(CURIOS + "CuriosApi").getMethod("getCuriosInventory", LivingEntity.class);
        Method getCurios = Class.forName(CURIOS + "type.capability.ICuriosItemHandler").getMethod("getCurios");
        Class<?> handlerType = Class.forName(CURIOS + "type.inventory.ICurioStacksHandler");
        Method getStacks = handlerType.getMethod("getStacks");
        Method getCosmeticStacks = handlerType.getMethod("getCosmeticStacks");

        Optional<?> inventory = (Optional<?>) call(getInventory, null, player);
        if (inventory.isEmpty()) return;

        for (Map.Entry<?, ?> entry : ((Map<?, ?>) call(getCurios, inventory.get())).entrySet()) {
            String id = (String) entry.getKey();
            Object handler = entry.getValue();
            addCurioStacks(player, slots, id, handler, call(getStacks, handler), false);
            addCurioStacks(player, slots, id, handler, call(getCosmeticStacks, handler), true);
        }
    }

    private static void addCurioStacks(Player player, Map<String, ItemSlot> slots, String id, Object handler, Object stacks, boolean cosmetic) throws ReflectiveOperationException {
        Class<?> stacksType = Class.forName(CURIOS + "type.inventory.IDynamicStackHandler");
        Method getSlots = stacksType.getMethod("getSlots");
        Method getStack = stacksType.getMethod("getStackInSlot", int.class);
        Method setStack = stacksType.getMethod("setStackInSlot", int.class, ItemStack.class);
        Class<?> contextType = Class.forName(CURIOS + "SlotContext");
        Constructor<?> createContext = contextType.getConstructor(String.class, LivingEntity.class, int.class, boolean.class, boolean.class);
        Method getCurio = Class.forName(CURIOS + "CuriosApi").getMethod("getCurio", ItemStack.class);
        Method getItemRule = Class.forName(CURIOS + "type.capability.ICurio").getMethod("getDropRule", contextType, DamageSource.class, boolean.class);
        Method getSlotRule = Class.forName(CURIOS + "type.inventory.ICurioStacksHandler").getMethod("getDropRule");

        int size = (int) call(getSlots, stacks);
        for (int i = 0; i < size; i++) {
            int index = i;
            Object context = createContext.newInstance(id, player, index, cosmetic, true);
            Supplier<ItemStack> getter = () -> (ItemStack) call(getStack, stacks, index);
            slots.put((cosmetic ? "curios_cosmetic:" : "curios:") + id + ":" + index, new AccessorySlot(
                    getter,
                    stack -> call(setStack, stacks, index, stack),
                    () -> {
                        Optional<?> curio = (Optional<?>) call(getCurio, null, getter.get());
                        Object rule = curio.isPresent() ? call(getItemRule, curio.get(), context, getDamageSource(player), true) : null;
                        return isDefault(rule) ? call(getSlotRule, handler) : rule;
                    }));
        }
    }

    private static void addTrinkets(Player player, Map<String, ItemSlot> slots) throws ReflectiveOperationException {
        Class<?> api = Class.forName(TRINKETS + "TrinketsApi");
        Class<?> inventoryType = Class.forName(TRINKETS + "TrinketInventory");
        Class<?> referenceType = Class.forName(TRINKETS + "SlotReference");
        Method getComponent = api.getMethod("getTrinketComponent", LivingEntity.class);
        Method getInventory = Class.forName(TRINKETS + "TrinketComponent").getMethod("getInventory");
        Constructor<?> createReference = referenceType.getConstructor(inventoryType, int.class);
        Method getTrinket = api.getMethod("getTrinket", Item.class);
        Method getItemRule = Class.forName(TRINKETS + "Trinket").getMethod("getDropRule", ItemStack.class, referenceType, LivingEntity.class);
        Method getSlotType = inventoryType.getMethod("getSlotType");
        Method getSlotRule = Class.forName(TRINKETS + "SlotType").getMethod("getDropRule");

        Optional<?> component = (Optional<?>) call(getComponent, null, player);
        if (component.isEmpty()) return;

        for (Map.Entry<?, ?> group : ((Map<?, ?>) call(getInventory, component.get())).entrySet()) {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) group.getValue()).entrySet()) {
                Container inventory = (Container) entry.getValue();
                for (int i = 0; i < inventory.getContainerSize(); i++) {
                    int index = i;
                    Object reference = createReference.newInstance(inventory, index);
                    slots.put("trinkets:" + group.getKey() + ":" + entry.getKey() + ":" + index, new AccessorySlot(
                            () -> inventory.getItem(index),
                            stack -> inventory.setItem(index, stack),
                            () -> {
                                ItemStack stack = inventory.getItem(index);
                                Object rule = call(getItemRule, call(getTrinket, null, stack.getItem()), stack, reference, player);
                                return isDefault(rule) ? call(getSlotRule, call(getSlotType, inventory)) : rule;
                            }));
                }
            }
        }
    }

    private static boolean isDefault(@Nullable Object rule) {
        return rule == null || rule.toString().equals("DEFAULT");
    }

    private static DamageSource getDamageSource(Player player) {
        DamageSource source = player.getLastDamageSource();
        return source == null ? player.damageSources().generic() : source;
    }

    private static Object call(Method method, @Nullable Object target, Object... args) {
        try {
            return method.invoke(target, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to call " + method, e);
        }
    }
}