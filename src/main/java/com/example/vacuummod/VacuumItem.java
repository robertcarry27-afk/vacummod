package com.example.vacuummod;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class VacuumItem extends Item {
    private static final int MAX_MOBS = 5;
    private static final double RANGE = 6.0;
    private static final Set<String> BLOCKED = Set.of("minecraft:ender_dragon", "minecraft:wither");

    public VacuumItem(Properties props) { super(props); }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) { return 72000; }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) { return ItemUseAnimation.BOW; }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (level instanceof ServerLevel serverLevel) release(serverLevel, player, stack);
            return InteractionResult.SUCCESS;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        Vec3 look = user.getLookAngle();
        Vec3 mouth = user.getEyePosition().add(look.scale(1.2));
        AABB area = user.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(1.5);

        for (Mob mob : level.getEntitiesOfClass(Mob.class, area, this::canCapture)) {
            Vec3 pull = mouth.subtract(mob.position()).normalize().scale(0.4);
            mob.setDeltaMovement(pull);
            mob.hurtMarked = true;

            if (mob.distanceToSqr(mouth) < 2.0 && storedMobs(stack).size() < MAX_MOBS) {
                capture(serverLevel, stack, mob);
            }
        }
    }

    private boolean canCapture(Mob mob) {
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
        return mob.isAlive() && !BLOCKED.contains(id);
    }

    private List<CompoundTag> storedMobs(ItemStack stack) {
        return stack.getOrDefault(ModComponents.STORED_MOBS, List.of());
    }

    private void capture(ServerLevel level, ItemStack stack, Mob mob) {
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        if (!mob.save(out)) return;          // algunas entidades no se pueden guardar
        CompoundTag data = out.buildResult();

        List<CompoundTag> list = new ArrayList<>(storedMobs(stack));
        list.add(data);
        stack.set(ModComponents.STORED_MOBS, list);
        mob.discard();
    }

    private void release(ServerLevel level, Player player, ItemStack stack) {
        List<CompoundTag> list = new ArrayList<>(storedMobs(stack));
        if (list.isEmpty()) return;

        CompoundTag data = list.remove(list.size() - 1).copy();
        data.remove("UUID");

        ValueInput in = TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), data);
        Optional<Entity> opt = EntityType.by(in)
            .flatMap(type -> EntityType.create(type, in, level, EntitySpawnReason.BUCKET));
        if (opt.isEmpty()) return;

        Entity mob = opt.get();
        Vec3 look = player.getLookAngle();
        Vec3 pos = player.getEyePosition().add(look.scale(1.5));
        mob.snapTo(pos.x, pos.y, pos.z, player.getYRot(), 0f);
        mob.setDeltaMovement(look.scale(1.2));
        level.addFreshEntity(mob);

        stack.set(ModComponents.STORED_MOBS, list);
    }
}
