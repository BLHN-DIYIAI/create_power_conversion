package com.feiyu.eepowerbridge.block;

import com.feiyu.eepowerbridge.block.entity.PowerBridgeBlockEntity;
import com.feiyu.eepowerbridge.ee.PowerBridgeDevice;
import com.feiyu.eepowerbridge.registry.ModDeviceTypes;
import com.feiyu.eepowerbridge.core.PowerCoreTier;
import com.feiyu.eepowerbridge.menu.PowerBridgeMenu;
import com.george_vi.electroenergetics.devices.device.SimulatedDeviceType;
import com.george_vi.electroenergetics.foundation.device.ElectricalDeviceBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

/**
 * 电力转化机（单方块，七级）。
 * 正面 = 操作面板（右击开 GUI）
 * 背面 = FE 接口
 * 左面 = CEE 正极，右面 = CEE 负极
 */
public class PowerBridgeBlock extends HorizontalDirectionalBlock
        implements EntityBlock, IWrenchable, ElectricalDeviceBlock<PowerBridgeDevice> {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final com.mojang.serialization.MapCodec<PowerBridgeBlock> CODEC =
            simpleCodec(PowerBridgeBlock::new);

    public PowerBridgeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /** 等级由方块 id 推导（power_bridge_copper → COPPER） */
    public static PowerCoreTier tierOf(Block block) {
        String path = block.builtInRegistryHolder().key().location().getPath();
        int idx = path.lastIndexOf('_');
        if (idx >= 0 && idx + 1 < path.length()) {
            String tail = path.substring(idx + 1);
            if (tail.equals("star")) {
                return PowerCoreTier.NETHER_STAR;
            }
            return PowerCoreTier.byId(tail);
        }
        return PowerCoreTier.COPPER;
    }

    public PowerCoreTier tier() {
        return tierOf(this);
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    // ------------------------------------------------------------ EE 接线节点

    /** 正极 = 方块左面，负极 = 方块右面（跟着朝向转） */
    public static Direction positiveSide(BlockState state) {
        return state.getValue(FACING).getCounterClockWise();
    }

    public static Direction negativeSide(BlockState state) {
        return state.getValue(FACING).getClockWise();
    }

    private static Vec3 sideCenter(Direction dir) {
        return new Vec3(0.5D + dir.getStepX() * 0.5D, 0.5D, 0.5D + dir.getStepZ() * 0.5D);
    }

    @Override
    public SimulatedDeviceType<PowerBridgeDevice> getDevice() {
        return ModDeviceTypes.POWER_BRIDGE.get();
    }

    @Override
    public Map<Integer, Vec3> getNodePositions(Level level, BlockPos pos, BlockState state) {
        return Map.of(0, sideCenter(positiveSide(state)), 1, sideCenter(negativeSide(state)));
    }

    @Override
    public Vec3 getNodePosition(Level level, BlockPos pos, BlockState state, int node) {
        return sideCenter(node == 0 ? positiveSide(state) : negativeSide(state));
    }

    @Override
    public net.minecraft.network.chat.MutableComponent getNodeLabel(Level level, BlockPos pos, BlockState state, int node) {
        return Component.translatable(node == 0
                ? "tooltip.ee_power_bridge.node_positive"
                : "tooltip.ee_power_bridge.node_negative");
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PowerBridgeBlockEntity(pos, state);
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        // 只有正面（面板面）能开界面
        if (hit.getDirection() != state.getValue(FACING)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof PowerBridgeBlockEntity be) {
            player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new PowerBridgeMenu(id, inv, pos, be),
                    Component.translatable("block.ee_power_bridge.power_bridge")),
                    buf -> buf.writeBlockPos(pos));
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof PowerBridgeBlockEntity be)) {
            return InteractionResult.PASS;
        }
        be.toggleMode();
        if (player != null) {
            player.displayClientMessage(Component.translatable(be.isSourceMode()
                            ? "message.ee_power_bridge.mode_source"
                            : "message.ee_power_bridge.mode_load").withStyle(ChatFormatting.GOLD), true);
        }
        return InteractionResult.CONSUME;
    }
}
