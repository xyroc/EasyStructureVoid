package com.github.xyroc.esv.payload;

import com.github.xyroc.esv.Constants;
import com.github.xyroc.esv.ESVMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;

public record ESVTriggerPlacementC2SPayload(BlockPos structureBlockPosition,
                                            ESVMode esvMode,
                                            Set<Direction> directions) implements CustomPacketPayload {
    public static final ResourceLocation PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "trigger_placement");
    public static final CustomPacketPayload.Type<ESVTriggerPlacementC2SPayload> PAYLOAD_TYPE = new CustomPacketPayload.Type<>(PAYLOAD_ID);

    private static final StreamCodec<RegistryFriendlyByteBuf, Set<Direction>> DIRECTION_SET_STREAM_CODEC = StreamCodec.of((buffer, set) -> {
        int bitset = 0;
        for (Direction direction : set) {
            bitset |= 1 << direction.ordinal();
        }
        buffer.writeInt(bitset);
    }, (buffer) -> {
        Set<Direction> directions = new HashSet<>(6);
        int bitset = buffer.readInt();
        int ordinal = 0;
        while (bitset > 0) {
            if ((bitset & 1) > 0) {
                directions.add(Direction.values()[ordinal]);
            }
            bitset >>= 1;
            ordinal++;
        }
        return directions;
    });

    public static final StreamCodec<RegistryFriendlyByteBuf, ESVTriggerPlacementC2SPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            ESVTriggerPlacementC2SPayload::structureBlockPosition,
            ESVMode.STREAM_CODEC,
            ESVTriggerPlacementC2SPayload::esvMode,
            DIRECTION_SET_STREAM_CODEC,
            ESVTriggerPlacementC2SPayload::directions,
            ESVTriggerPlacementC2SPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PAYLOAD_TYPE;
    }

    public void handle(Level level, Player player) {
        Constants.LOG.info("Triggering placement for {} at {}", player, structureBlockPosition);
        if (!player.canUseGameMasterBlocks()) {
            return;
        }
        BlockEntity blockEntity = level.getBlockEntity(structureBlockPosition);

        BlockState toPlace = esvMode == ESVMode.PLACE_STRUCTURE_VOID ? Blocks.STRUCTURE_VOID.defaultBlockState() : Blocks.AIR.defaultBlockState();

        if (blockEntity instanceof StructureBlockEntity structureBlockEntity) {
            if (structureBlockEntity.getMode() != StructureMode.SAVE) {
                Constants.LOG.warn("Ignoring ESV placement by player {} at {} - the structure block is not in SAVE mode.", player, structureBlockPosition);
                return;
            }
            BoundingBox structureBoundingBox = getStructureBoundingBox(structureBlockEntity);

            for (Direction direction : directions) {
                fillFromDirection(toPlace, direction, structureBoundingBox, level);
            }
        }
    }

    private static @NotNull BoundingBox getStructureBoundingBox(StructureBlockEntity structureBlockEntity) {
        BlockPos structurePos = structureBlockEntity.getBlockPos().offset(structureBlockEntity.getStructurePos());
        Vec3i structureSize = structureBlockEntity.getStructureSize();
        return new BoundingBox(
                structurePos.getX(),
                structurePos.getY(),
                structurePos.getZ(),
                structurePos.getX() + structureSize.getX() - 1,
                structurePos.getY() + structureSize.getY() - 1,
                structurePos.getZ() + structureSize.getZ() - 1
        );
    }

    private void fillFromDirection(BlockState toPlace, Direction direction, BoundingBox structureBoundingBox, Level level) {
        int startX = direction == Direction.WEST ? structureBoundingBox.maxX() : structureBoundingBox.minX();
        int endX = direction == Direction.EAST ? structureBoundingBox.minX() : structureBoundingBox.maxX();
        int startY = direction == Direction.DOWN ? structureBoundingBox.maxY() : structureBoundingBox.minY();
        int endY = direction == Direction.UP ? structureBoundingBox.minY() : structureBoundingBox.maxY();
        int startZ = direction == Direction.NORTH ? structureBoundingBox.maxZ() : structureBoundingBox.minZ();
        int endZ = direction == Direction.SOUTH ? structureBoundingBox.minZ() : structureBoundingBox.maxZ();

        for (int x = startX; x <= endX; x++) {
            for (int y = startY; y <= endY; y++) {
                for (int z = startZ; z <= endZ; z++) {
                    placeUntilNonAir(toPlace, structureBoundingBox, level, new BlockPos(x, y, z), direction);
                }
            }
        }
    }

    private void placeUntilNonAir(BlockState toPlace, BoundingBox structureBoundingBox, Level level, BlockPos start, Direction direction) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        cursor.set(start);
        while (structureBoundingBox.isInside(cursor)) {
            BlockState state = level.getBlockState(cursor);
            if (!state.isAir() && state.getBlock() != Blocks.STRUCTURE_VOID) {
                break;
            }
            level.setBlock(cursor, toPlace, Block.UPDATE_ALL);
            cursor.move(direction);
        }
    }

}
