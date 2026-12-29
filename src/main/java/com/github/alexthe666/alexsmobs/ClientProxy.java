package com.github.alexthe666.alexsmobs;

import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import com.github.alexthe666.alexsmobs.client.ClientLayerRegistry;
import com.github.alexthe666.alexsmobs.client.event.ClientEvents;
import com.github.alexthe666.alexsmobs.client.gui.GUIAnimalDictionary;
import com.github.alexthe666.alexsmobs.client.gui.GUITransmutationTable;
import com.github.alexthe666.alexsmobs.client.particle.*;
import com.github.alexthe666.alexsmobs.client.render.*;
import com.github.alexthe666.alexsmobs.client.render.item.AMItemRenderProperties;
import com.github.alexthe666.alexsmobs.client.render.item.CustomArmorRenderProperties;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderCapsid;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderEndPirateAnchor;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderEndPirateAnchorWinch;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderEndPirateDoor;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderEndPirateFlag;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderEndPirateShipWheel;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderTransmutationTable;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderVoidWormBeak;
import com.github.alexthe666.alexsmobs.client.sound.SoundBearMusicBox;
import com.github.alexthe666.alexsmobs.client.sound.SoundLaCucaracha;
import com.github.alexthe666.alexsmobs.client.sound.SoundWormBoss;
import com.github.alexthe666.alexsmobs.entity.*;
import com.github.alexthe666.alexsmobs.entity.util.RainbowUtil;
import com.github.alexthe666.alexsmobs.inventory.AMMenuRegistry;
import com.github.alexthe666.alexsmobs.item.*;
import com.github.alexthe666.alexsmobs.tileentity.AMTileEntityRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Locale;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.neoforged.neoforge.registries.RegisterEvent;

@OnlyIn(Dist.CLIENT)
public class ClientProxy extends CommonProxy {

    public static final Int2ObjectMap<SoundBearMusicBox> BEAR_MUSIC_BOX_SOUND_MAP = new Int2ObjectOpenHashMap<>();
    public static final Int2ObjectMap<SoundLaCucaracha> COCKROACH_SOUND_MAP = new Int2ObjectOpenHashMap<>();
    public static final Int2ObjectMap<SoundWormBoss> WORMBOSS_SOUND_MAP = new Int2ObjectOpenHashMap<>();
    public static final List<UUID> currentUnrenderedEntities = new ArrayList<>();
    public static int voidPortalCreationTime = 0;
    public CameraType prevPOV = CameraType.FIRST_PERSON;
    public boolean initializedRainbowBuffers = false;
    private int pupfishChunkX = 0;
    private int pupfishChunkZ = 0;
    private int singingBlueJayId = -1;
    private final ItemStack[] transmuteStacks = new ItemStack[3];

    private static void registerItemProperties(RegisterEvent event) {
        for (ModelProperty property : ModelProperty.values()) {
            event.register(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, AlexsMobs.prefix(property.name().toLowerCase(Locale.ROOT)), property::type);
        }
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new CustomArmorRenderProperties(),
                AMItemRegistry.ROADDRUNNER_BOOTS, AMItemRegistry.CROCODILE_CHESTPLATE, AMItemRegistry.CENTIPEDE_LEGGINGS,
                AMItemRegistry.MOOSE_HEADGEAR, AMItemRegistry.FRONTIER_CAP, AMItemRegistry.SOMBRERO,
                AMItemRegistry.SPIKED_TURTLE_SHELL, AMItemRegistry.EMU_LEGGINGS, AMItemRegistry.FEDORA,
                AMItemRegistry.TARANTULA_HAWK_ELYTRA, AMItemRegistry.FROSTSTALKER_HELMET, AMItemRegistry.ROCKY_CHESTPLATE,
                AMItemRegistry.FLYING_FISH_BOOTS, AMItemRegistry.NOVELTY_HAT, AMItemRegistry.UNSETTLING_KIMONO);
        event.registerItem(new IClientItemExtensions() {
            @Override
            public boolean applyCustomHandTransform(PoseStack matrixStackIn, PlayerRenderState playerState, HumanoidArm arm, ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
                LocalPlayer player = Minecraft.getInstance().player;
                if (player != null && player.getUseItem().getItem() instanceof ItemDimensionalCarver) {
                    InteractionHand hand = player.getCurrentSwing() == null ? InteractionHand.MAIN_HAND : player.getCurrentSwing().hand();
                    float f = player.getSwingAnimation(partialTick);
                    // float f1 = Mth.lerp(event.getPartialTick(),
                    // Minecraft.getInstance().player.xRotO,
                    // Minecraft.getInstance().player.getXRot());
                    float f5 = -0.4F * Mth.sin(Mth.sqrt(f) * Mth.PI);
                    float f6 = 0.2F * Mth.sin(Mth.sqrt(f) * Mth.TWO_PI);
                    float f10 = -0.2F * Mth.sin(f * Mth.PI);
                    int l = hand.asArm(player.getMainArm()) == HumanoidArm.RIGHT ? 1 : -1;
                    matrixStackIn.translate((float) l * f5, f6, f10);
                }
                return false;
            }
        }, AMItemRegistry.DIMENSIONAL_CARVER, AMItemRegistry.SHATTERED_DIMENSIONAL_CARVER);
    }

    private enum ModelProperty implements RangeSelectItemModelProperty {
        EMPTY, BROKEN, SILLY, ACTIVE, IN_CHUNK;

        private final MapCodec<ModelProperty> codec = MapCodec.unit(this);

        @Override
        public MapCodec<ModelProperty> type() {
            return codec;
        }

        @Override
        public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
            LivingEntity entity = owner == null ? null : owner.asLivingEntity();
            return switch (this) {
                case EMPTY -> {
                    boolean usable = stack.is(AMItemRegistry.BLOOD_SPRAYER.get()) ? ItemBloodSprayer.isUsable(stack) : ItemHemolymphBlaster.isUsable(stack);
                    yield !usable || entity instanceof Player player && player.getCooldowns().isOnCooldown(stack) ? 1.0F : 0.0F;
                }
                case BROKEN -> ItemTarantulaHawkElytra.isUsable(stack) ? 0.0F : 1.0F;
                case SILLY -> AlexsMobs.isAprilFools() ? 1.0F : 0.0F;
                case ACTIVE -> ItemTendonWhip.isActive(stack, entity) ? 1.0F : 0.0F;
                case IN_CHUNK -> {
                    ClientProxy proxy = (ClientProxy) AlexsMobs.PROXY;
                    int x = proxy.pupfishChunkX * 16;
                    int z = proxy.pupfishChunkZ * 16;
                    yield entity != null && entity.getX() >= x && entity.getX() <= x + 16 && entity.getZ() >= z
                            && entity.getZ() <= z + 16 ? 1.0F : 0.0F;
                }
            };
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static void onBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
        AlexsMobs.LOGGER.info("loaded in block colorizer");
        event.register(List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return -1;
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return RainbowUtil.calculateGlassColor(pos);
            }
        }), AMBlockRegistry.RAINBOW_GLASS.get());
    }

    @OnlyIn(Dist.CLIENT)
    private static void setupRenderers(IEventBus modEventBus) {
        DependentDeferredRegister.MenuScreen screens = DependentDeferredRegister.createMenuScreens(AlexsMobs.MODID);
        screens.registerScreen(AMMenuRegistry.TRANSMUTATION_TABLE, GUITransmutationTable::new);
        screens.register(modEventBus);

        DependentDeferredRegister.EntityRenderers entities = DependentDeferredRegister.createEntityRenderers(AlexsMobs.MODID);
        DependentDeferredRegister.BlockEntityRenderers blockEntities = DependentDeferredRegister.createBlockEntityRenderers(AlexsMobs.MODID);
        entities.registerRenderer(AMEntityRegistry.GRIZZLY_BEAR, RenderGrizzlyBear::new);
        entities.registerRenderer(AMEntityRegistry.ROADRUNNER, RenderRoadrunner::new);
        entities.registerRenderer(AMEntityRegistry.BONE_SERPENT, RenderBoneSerpent::new);
        entities.registerRenderer(AMEntityRegistry.BONE_SERPENT_PART, RenderBoneSerpentPart::new);
        entities.registerRenderer(AMEntityRegistry.GAZELLE, RenderGazelle::new);
        entities.registerRenderer(AMEntityRegistry.CROCODILE, RenderCrocodile::new);
        entities.registerRenderer(AMEntityRegistry.FLY, RenderFly::new);
        entities.registerRenderer(AMEntityRegistry.HUMMINGBIRD, RenderHummingbird::new);
        entities.registerRenderer(AMEntityRegistry.ORCA, RenderOrca::new);
        entities.registerRenderer(AMEntityRegistry.SUNBIRD, RenderSunbird::new);
        entities.registerRenderer(AMEntityRegistry.GORILLA, RenderGorilla::new);
        entities.registerRenderer(AMEntityRegistry.CRIMSON_MOSQUITO, RenderCrimsonMosquito::new);
        entities.registerRenderer(AMEntityRegistry.MOSQUITO_SPIT, RenderMosquitoSpit::new);
        entities.registerRenderer(AMEntityRegistry.RATTLESNAKE, RenderRattlesnake::new);
        entities.registerRenderer(AMEntityRegistry.ENDERGRADE, RenderEndergrade::new);
        entities.registerRenderer(AMEntityRegistry.HAMMERHEAD_SHARK, RenderHammerheadShark::new);
        entities.registerRenderer(AMEntityRegistry.SHARK_TOOTH_ARROW, RenderSharkToothArrow::new);
        entities.registerRenderer(AMEntityRegistry.LOBSTER, RenderLobster::new);
        entities.registerRenderer(AMEntityRegistry.KOMODO_DRAGON, RenderKomodoDragon::new);
        entities.registerRenderer(AMEntityRegistry.CAPUCHIN_MONKEY, RenderCapuchinMonkey::new);
        entities.registerRenderer(AMEntityRegistry.TOSSED_ITEM, RenderTossedItem::new);
        entities.registerRenderer(AMEntityRegistry.CENTIPEDE_HEAD, RenderCentipedeHead::new);
        entities.registerRenderer(AMEntityRegistry.CENTIPEDE_BODY, RenderCentipedeBody::new);
        entities.registerRenderer(AMEntityRegistry.CENTIPEDE_TAIL, RenderCentipedeTail::new);
        entities.registerRenderer(AMEntityRegistry.WARPED_TOAD, RenderWarpedToad::new);
        entities.registerRenderer(AMEntityRegistry.MOOSE, RenderMoose::new);
        entities.registerRenderer(AMEntityRegistry.MIMICUBE, RenderMimicube::new);
        entities.registerRenderer(AMEntityRegistry.RACCOON, RenderRaccoon::new);
        entities.registerRenderer(AMEntityRegistry.BLOBFISH, RenderBlobfish::new);
        entities.registerRenderer(AMEntityRegistry.SEAL, RenderSeal::new);
        entities.registerRenderer(AMEntityRegistry.COCKROACH, RenderCockroach::new);
        entities.registerRenderer(AMEntityRegistry.COCKROACH_EGG, (render) -> {
            return new ThrownItemRenderer<>(render, 0.75F, true);
        });
        entities.registerRenderer(AMEntityRegistry.SHOEBILL, RenderShoebill::new);
        entities.registerRenderer(AMEntityRegistry.ELEPHANT, RenderElephant::new);
        entities.registerRenderer(AMEntityRegistry.SOUL_VULTURE, RenderSoulVulture::new);
        entities.registerRenderer(AMEntityRegistry.SNOW_LEOPARD, RenderSnowLeopard::new);
        entities.registerRenderer(AMEntityRegistry.SPECTRE, RenderSpectre::new);
        entities.registerRenderer(AMEntityRegistry.CROW, RenderCrow::new);
        entities.registerRenderer(AMEntityRegistry.ALLIGATOR_SNAPPING_TURTLE, RenderAlligatorSnappingTurtle::new);
        entities.registerRenderer(AMEntityRegistry.MUNGUS, RenderMungus::new);
        entities.registerRenderer(AMEntityRegistry.MANTIS_SHRIMP, RenderMantisShrimp::new);
        entities.registerRenderer(AMEntityRegistry.GUSTER, RenderGuster::new);
        entities.registerRenderer(AMEntityRegistry.SAND_SHOT, RenderSandShot::new);
        entities.registerRenderer(AMEntityRegistry.GUST, RenderGust::new);
        entities.registerRenderer(AMEntityRegistry.WARPED_MOSCO, RenderWarpedMosco::new);
        entities.registerRenderer(AMEntityRegistry.HEMOLYMPH, RenderHemolymph::new);
        entities.registerRenderer(AMEntityRegistry.STRADDLER, RenderStraddler::new);
        entities.registerRenderer(AMEntityRegistry.STRADPOLE, RenderStradpole::new);
        entities.registerRenderer(AMEntityRegistry.STRADDLEBOARD, RenderStraddleboard::new);
        entities.registerRenderer(AMEntityRegistry.EMU, RenderEmu::new);
        entities.registerRenderer(AMEntityRegistry.EMU_EGG, (render) -> {
            return new ThrownItemRenderer<>(render, 0.75F, true);
        });
        entities.registerRenderer(AMEntityRegistry.PLATYPUS, RenderPlatypus::new);
        entities.registerRenderer(AMEntityRegistry.DROPBEAR, RenderDropBear::new);
        entities.registerRenderer(AMEntityRegistry.TASMANIAN_DEVIL, RenderTasmanianDevil::new);
        entities.registerRenderer(AMEntityRegistry.KANGAROO, RenderKangaroo::new);
        entities.registerRenderer(AMEntityRegistry.CACHALOT_WHALE, RenderCachalotWhale::new);
        entities.registerRenderer(AMEntityRegistry.CACHALOT_ECHO, RenderCachalotEcho::new);
        entities.registerRenderer(AMEntityRegistry.LEAFCUTTER_ANT, RenderLeafcutterAnt::new);
        entities.registerRenderer(AMEntityRegistry.ENDERIOPHAGE, RenderEnderiophage::new);
        entities.registerRenderer(AMEntityRegistry.ENDERIOPHAGE_ROCKET, (render) -> {
            return new ThrownItemRenderer<>(render, 0.75F, true);
        });
        entities.registerRenderer(AMEntityRegistry.BALD_EAGLE, RenderBaldEagle::new);
        entities.registerRenderer(AMEntityRegistry.TIGER, RenderTiger::new);
        entities.registerRenderer(AMEntityRegistry.TARANTULA_HAWK, RenderTarantulaHawk::new);
        entities.registerRenderer(AMEntityRegistry.VOID_WORM, RenderVoidWormHead::new);
        entities.registerRenderer(AMEntityRegistry.VOID_WORM_PART, RenderVoidWormBody::new);
        entities.registerRenderer(AMEntityRegistry.VOID_WORM_SHOT, RenderVoidWormShot::new);
        entities.registerRenderer(AMEntityRegistry.VOID_PORTAL, RenderVoidPortal::new);
        entities.registerRenderer(AMEntityRegistry.FRILLED_SHARK, RenderFrilledShark::new);
        entities.registerRenderer(AMEntityRegistry.MIMIC_OCTOPUS, RenderMimicOctopus::new);
        entities.registerRenderer(AMEntityRegistry.SEAGULL, RenderSeagull::new);
        entities.registerRenderer(AMEntityRegistry.FROSTSTALKER, RenderFroststalker::new);
        entities.registerRenderer(AMEntityRegistry.ICE_SHARD, RenderIceShard::new);
        entities.registerRenderer(AMEntityRegistry.TUSKLIN, RenderTusklin::new);
        entities.registerRenderer(AMEntityRegistry.LAVIATHAN, RenderLaviathan::new);
        entities.registerRenderer(AMEntityRegistry.COSMAW, RenderCosmaw::new);
        entities.registerRenderer(AMEntityRegistry.TOUCAN, RenderToucan::new);
        entities.registerRenderer(AMEntityRegistry.MANED_WOLF, RenderManedWolf::new);
        entities.registerRenderer(AMEntityRegistry.ANACONDA, RenderAnaconda::new);
        entities.registerRenderer(AMEntityRegistry.ANACONDA_PART, RenderAnacondaPart::new);
        entities.registerRenderer(AMEntityRegistry.VINE_LASSO, RenderVineLasso::new);
        entities.registerRenderer(AMEntityRegistry.ANTEATER, RenderAnteater::new);
        entities.registerRenderer(AMEntityRegistry.ROCKY_ROLLER, RenderRockyRoller::new);
        entities.registerRenderer(AMEntityRegistry.FLUTTER, RenderFlutter::new);
        entities.registerRenderer(AMEntityRegistry.POLLEN_BALL, RenderPollenBall::new);
        entities.registerRenderer(AMEntityRegistry.GELADA_MONKEY, RenderGeladaMonkey::new);
        entities.registerRenderer(AMEntityRegistry.JERBOA, RenderJerboa::new);
        entities.registerRenderer(AMEntityRegistry.TERRAPIN, RenderTerrapin::new);
        entities.registerRenderer(AMEntityRegistry.COMB_JELLY, RenderCombJelly::new);
        entities.registerRenderer(AMEntityRegistry.COSMIC_COD, RenderCosmicCod::new);
        entities.registerRenderer(AMEntityRegistry.BUNFUNGUS, RenderBunfungus::new);
        entities.registerRenderer(AMEntityRegistry.BISON, RenderBison::new);
        entities.registerRenderer(AMEntityRegistry.GIANT_SQUID, RenderGiantSquid::new);
        entities.registerRenderer(AMEntityRegistry.SQUID_GRAPPLE, RenderSquidGrapple::new);
        entities.registerRenderer(AMEntityRegistry.SEA_BEAR, RenderSeaBear::new);
        entities.registerRenderer(AMEntityRegistry.DEVILS_HOLE_PUPFISH, RenderDevilsHolePupfish::new);
        entities.registerRenderer(AMEntityRegistry.CATFISH, RenderCatfish::new);
        entities.registerRenderer(AMEntityRegistry.FLYING_FISH, RenderFlyingFish::new);
        entities.registerRenderer(AMEntityRegistry.SKELEWAG, RenderSkelewag::new);
        entities.registerRenderer(AMEntityRegistry.RAIN_FROG, RenderRainFrog::new);
        entities.registerRenderer(AMEntityRegistry.POTOO, RenderPotoo::new);
        entities.registerRenderer(AMEntityRegistry.MUDSKIPPER, RenderMudskipper::new);
        entities.registerRenderer(AMEntityRegistry.MUD_BALL, RenderMudBall::new);
        entities.registerRenderer(AMEntityRegistry.RHINOCEROS, RenderRhinoceros::new);
        entities.registerRenderer(AMEntityRegistry.SUGAR_GLIDER, RenderSugarGlider::new);
        entities.registerRenderer(AMEntityRegistry.FARSEER, RenderFarseer::new);
        entities.registerRenderer(AMEntityRegistry.SKREECHER, RenderSkreecher::new);
        entities.registerRenderer(AMEntityRegistry.UNDERMINER, RenderUnderminer::new);
        entities.registerRenderer(AMEntityRegistry.MURMUR, RenderMurmurBody::new);
        entities.registerRenderer(AMEntityRegistry.MURMUR_HEAD, RenderMurmurHead::new);
        entities.registerRenderer(AMEntityRegistry.TENDON_SEGMENT, RenderTendonSegment::new);
        entities.registerRenderer(AMEntityRegistry.SKUNK, RenderSkunk::new);
        entities.registerRenderer(AMEntityRegistry.FART, RenderFart::new);
        entities.registerRenderer(AMEntityRegistry.BANANA_SLUG, RenderBananaSlug::new);
        entities.registerRenderer(AMEntityRegistry.BLUE_JAY, RenderBlueJay::new);
        entities.registerRenderer(AMEntityRegistry.CAIMAN, RenderCaiman::new);
        entities.registerRenderer(AMEntityRegistry.TRIOPS, RenderTriops::new);
        blockEntities.registerRenderer(AMTileEntityRegistry.CAPSID, RenderCapsid::new);
        blockEntities.registerRenderer(AMTileEntityRegistry.VOID_WORM_BEAK, RenderVoidWormBeak::new);
        blockEntities.registerRenderer(AMTileEntityRegistry.TRANSMUTATION_TABLE, RenderTransmutationTable::new);
        // End Pirate TileEntity renderers
        blockEntities.registerRenderer(AMTileEntityRegistry.END_PIRATE_DOOR, RenderEndPirateDoor::new);
        blockEntities.registerRenderer(AMTileEntityRegistry.END_PIRATE_ANCHOR, RenderEndPirateAnchor::new);
        blockEntities.registerRenderer(AMTileEntityRegistry.END_PIRATE_ANCHOR_WINCH, RenderEndPirateAnchorWinch::new);
        blockEntities.registerRenderer(AMTileEntityRegistry.END_PIRATE_SHIP_WHEEL, RenderEndPirateShipWheel::new);
        blockEntities.registerRenderer(AMTileEntityRegistry.END_PIRATE_FLAG, RenderEndPirateFlag::new);
        entities.register(modEventBus);
        blockEntities.register(modEventBus);
    }

    public void init() {
        IEventBus bus = net.neoforged.fml.ModLoadingContext.get().getActiveContainer().getEventBus();
        bus.addListener(AMItemRenderProperties::registerModels);
        bus.addListener(ClientProxy::registerItemProperties);
        bus.addListener(ClientProxy::registerClientExtensions);
        bus.addListener(ClientProxy::onBlockColors);
        bus.addListener(ClientLayerRegistry::onAddLayers);
        setupParticles(bus);
        setupRenderers(bus);
        bus.addListener(AMRenderTypes::registerPipelines);
    }

    public void clientInit() {
        NeoForge.EVENT_BUS.register(new ClientEvents());
        initializedRainbowBuffers = true;
    }

    public void openBookGUI(ItemStack itemStackIn) {
        Minecraft.getInstance().gui.setScreen(new GUIAnimalDictionary(itemStackIn));
    }

    public void openBookGUI(ItemStack itemStackIn, String page) {
        Minecraft.getInstance().gui.setScreen(new GUIAnimalDictionary(itemStackIn, page));
    }

    public Player getClientSidePlayer() {
        return Minecraft.getInstance().player;
    }

    @OnlyIn(Dist.CLIENT)
    public Object getArmorModel(int armorId, LivingEntity entity) {
        switch (armorId) {
            /*
             * case 0:
             * return ROADRUNNER_BOOTS_MODEL;
             * case 1:
             * return MOOSE_HEADGEAR_MODEL;
             * case 2:
             * return FRONTIER_CAP_MODEL.withAnimations(entity);
             * case 3:
             * return SOMBRERO_MODEL;
             * case 4:
             * return SPIKED_TURTLE_SHELL_MODEL;
             * case 5:
             * return FEDORA_MODEL;
             * case 6:
             * return ELYTRA_MODEL.withAnimations(entity);
             *
             */
            default:
                return null;
        }
    }

    @OnlyIn(Dist.CLIENT)
    public void onEntityStatus(Entity entity, byte updateKind) {
        if (updateKind == 67) {
            if (entity instanceof EntityCockroach && entity.isAlive()) {
                SoundLaCucaracha sound;
                if (COCKROACH_SOUND_MAP.get(entity.getId()) == null) {
                    sound = new SoundLaCucaracha((EntityCockroach) entity);
                    COCKROACH_SOUND_MAP.put(entity.getId(), sound);
                } else {
                    sound = COCKROACH_SOUND_MAP.get(entity.getId());
                }
                if (!Minecraft.getInstance().getSoundManager().isActive(sound) && sound.canPlaySound()
                        && sound.isOnlyCockroach()) {
                    Minecraft.getInstance().getSoundManager().play(sound);
                }
            } else if (entity instanceof EntityVoidWorm && entity.isAlive()) {
                final float f2 = Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MUSIC);
                if (f2 <= 0) {
                    WORMBOSS_SOUND_MAP.clear();
                } else {
                    SoundWormBoss sound;
                    if (WORMBOSS_SOUND_MAP.get(entity.getId()) == null) {
                        sound = new SoundWormBoss((EntityVoidWorm) entity);
                        WORMBOSS_SOUND_MAP.put(entity.getId(), sound);
                    } else {
                        sound = WORMBOSS_SOUND_MAP.get(entity.getId());
                    }
                    if (!Minecraft.getInstance().getSoundManager().isActive(sound) && sound.isNearest()) {
                        Minecraft.getInstance().getSoundManager().play(sound);
                    }
                }
            } else if (entity instanceof EntityGrizzlyBear && entity.isAlive()) {
                SoundBearMusicBox sound;
                if (BEAR_MUSIC_BOX_SOUND_MAP.get(entity.getId()) == null) {
                    sound = new SoundBearMusicBox((EntityGrizzlyBear) entity);
                    BEAR_MUSIC_BOX_SOUND_MAP.put(entity.getId(), sound);
                } else {
                    sound = BEAR_MUSIC_BOX_SOUND_MAP.get(entity.getId());
                }
                if (!Minecraft.getInstance().getSoundManager().isActive(sound) && sound.canPlaySound()
                        && sound.isOnlyMusicBox()) {
                    Minecraft.getInstance().getSoundManager().play(sound);
                }
            } else if (entity instanceof EntityBlueJay && entity.isAlive()) {
                singingBlueJayId = entity.getId();
            }
        }
        if (entity instanceof EntityBlueJay && entity.isAlive() && updateKind == 68) {
            singingBlueJayId = -1;
        }
    }

    public void updateBiomeVisuals(int x, int z) {
        Minecraft.getInstance().levelExtractor.setBlocksDirty(x - 32, 0, x - 32, z + 32, 255, z + 32);
    }

    public static void setupParticles(IEventBus modEventBus) {
        DependentDeferredRegister.ParticleProviders registry = DependentDeferredRegister.createParticleProviders(AlexsMobs.MODID);
        AlexsMobs.LOGGER.debug("Registered particle factories");
        registry.registerSpriteRegistration(AMParticleRegistry.GUSTER_SAND_SPIN, ParticleGusterSandSpin.Factory::new);
        registry.registerSpriteRegistration(AMParticleRegistry.GUSTER_SAND_SHOT, ParticleGusterSandShot.Factory::new);
        registry.registerSpriteRegistration(AMParticleRegistry.GUSTER_SAND_SPIN_RED,
                ParticleGusterSandSpin.FactoryRed::new);
        registry.registerSpriteRegistration(AMParticleRegistry.GUSTER_SAND_SHOT_RED,
                ParticleGusterSandShot.FactoryRed::new);
        registry.registerSpriteRegistration(AMParticleRegistry.GUSTER_SAND_SPIN_SOUL,
                ParticleGusterSandSpin.FactorySoul::new);
        registry.registerSpriteRegistration(AMParticleRegistry.GUSTER_SAND_SHOT_SOUL,
                ParticleGusterSandShot.FactorySoul::new);
        registry.registerSpriteRegistration(AMParticleRegistry.HEMOLYMPH, ParticleHemolymph.Factory::new);
        registry.registerSpriteRegistration(AMParticleRegistry.PLATYPUS_SENSE, ParticlePlatypus.Factory::new);
        registry.registerSpriteRegistration(AMParticleRegistry.WHALE_SPLASH, ParticleWhaleSplash.Factory::new);
        registry.registerSpriteRegistration(AMParticleRegistry.DNA, ParticleDna.Factory::new);
        registry.registerSpriteRegistration(AMParticleRegistry.SHOCKED, ParticleSimpleHeart.Factory::new);
        registry.registerSpriteRegistration(AMParticleRegistry.WORM_PORTAL, ParticleWormPortal.Factory::new);
        registry.registerSpriteRegistration(AMParticleRegistry.INVERT_DIG, ParticleInvertDig.Factory::new);
        registry.registerSpriteRegistration(AMParticleRegistry.TEETH_GLINT, ParticleTeethGlint.Factory::new);
        registry.registerSpriteRegistration(AMParticleRegistry.SMELLY, ParticleSmelly.Factory::new);
        registry.registerSpriteRegistration(AMParticleRegistry.BUNFUNGUS_TRANSFORMATION,
                ParticleBunfungusTransformation.Factory::new);
        registry.registerSpriteRegistration(AMParticleRegistry.FUNGUS_BUBBLE, ParticleFungusBubble.Factory::new);
        registry.registerProvider(AMParticleRegistry.BEAR_FREDDY, ParticleBearFreddy.Factory::new);
        registry.registerSpriteRegistration(AMParticleRegistry.SUNBIRD_FEATHER, ParticleSunbirdFeather.Factory::new);
        registry.registerProvider(AMParticleRegistry.STATIC_SPARK, ParticleStaticSpark.Factory::new);
        registry.registerProvider(AMParticleRegistry.SKULK_BOOM, ParticleSkulkBoom.Factory::new);
        registry.registerSpriteRegistration(AMParticleRegistry.BIRD_SONG, ParticleBirdSong.Factory::new);
        registry.register(modEventBus);
    }

    public void setRenderViewEntity(Entity entity) {
        prevPOV = Minecraft.getInstance().options.getCameraType();
        Minecraft.getInstance().setCameraEntity(entity);
        Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK);
    }

    public void resetRenderViewEntity() {
        Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player);
    }

    public int getPreviousPOV() {
        return prevPOV.ordinal();
    }

    public boolean isFarFromCamera(double x, double y, double z) {
        Minecraft lvt_1_1_ = Minecraft.getInstance();
        return lvt_1_1_.gameRenderer.mainCamera().position().distanceToSqr(x, y, z) >= 256.0D;
    }

    public void resetVoidPortalCreation(Player player) {

    }

    // Empty method - kept for potential future use
    @OnlyIn(Dist.CLIENT)
    public void onRegisterEntityRenders(EntityRenderersEvent.RegisterLayerDefinitions event) {
    }

    @Override
    public Object getArmorRenderProperties() {
        return new CustomArmorRenderProperties();
    }

    public void spawnSpecialParticle(int type) {
        if (type == 0) {
            Minecraft.getInstance().level.addParticle(AMParticleRegistry.BEAR_FREDDY.get(),
                    Minecraft.getInstance().player.getX(), Minecraft.getInstance().player.getY(),
                    Minecraft.getInstance().player.getZ(), 0, 0, 0);
        }
    }

    public void processVisualFlag(Entity entity, int flag) {
        if (entity == Minecraft.getInstance().player && flag == 87) {
            ClientEvents.renderStaticScreenFor = 60;
        }
    }

    public void setPupfishChunkForItem(int chunkX, int chunkZ) {
        this.pupfishChunkX = chunkX;
        this.pupfishChunkZ = chunkZ;
    }

    public void setDisplayTransmuteResult(int slot, ItemStack stack) {
        transmuteStacks[Math.clamp(slot, 0, 2)] = stack;
    }

    public ItemStack getDisplayTransmuteResult(int slot) {
        ItemStack stack = transmuteStacks[Math.clamp(slot, 0, 2)];
        return stack == null ? ItemStack.EMPTY : stack;
    }

    public int getSingingBlueJayId() {
        return singingBlueJayId;
    }

}
