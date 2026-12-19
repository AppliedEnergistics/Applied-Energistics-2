package appeng.datagen.providers.models;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ItemModelOutput;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import appeng.api.implementations.parts.ICablePart;
import appeng.api.parts.IPartItem;
import appeng.client.api.model.parts.ClientPart;
import appeng.client.api.model.parts.PartModel;
import appeng.client.render.SkyStoneModels;
import appeng.core.definitions.SkyStoneVariants;
import appeng.datagen.providers.IAE2DataProvider;

public final class AE2ModelProvider extends ModelProvider implements IAE2DataProvider {
    private final PackOutput.PathProvider partModelOutput;
    @Nullable
    private PartModelCollector partModelCollector;

    /**
     * @param resources The existing resources, used to look up hand-written models and textures.
     */
    public static Factory<DataProvider> create(ResourceManager resources, ModelSubProviderFactory... subProviders) {
        var subProviderList = List.of(subProviders);
        return output -> new AE2ModelProvider(output, resources, subProviderList);
    }

    // This matches the super-class constructor of ModelSubProvider
    @FunctionalInterface
    public interface ModelSubProviderFactory {
        ModelSubProvider create(BlockModelGenerators blockModels, ItemModelGenerators itemModels,
                PartModelOutput partModels);
    }

    private final List<ModelSubProviderFactory> subProviders;
    private final ResourceManager resources;

    public AE2ModelProvider(PackOutput packOutput, ResourceManager resources,
            List<ModelSubProviderFactory> subProviders) {
        super(packOutput);
        this.resources = resources;
        this.subProviders = subProviders;
        this.partModelOutput = packOutput.createPathProvider(PackOutput.Target.RESOURCE_PACK, "ae2/parts");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        var partModelCollector = new PartModelCollector(this::getKnownItems);
        this.partModelCollector = partModelCollector;
        CompletableFuture<?> future;
        try {
            future = super.run(output);
        } finally {
            this.partModelCollector = null;
        }
        partModelCollector.finalizeAndValidate();
        return CompletableFuture.allOf(future, partModelCollector.save(output, partModelOutput));
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        // Record everything the sub-providers generate, since the sky stone variants are derived from it
        var recordedBlockStates = new IdentityHashMap<Block, BlockModelDefinitionGenerator>();
        var recordedModels = new HashMap<Identifier, ModelInstance>();
        var itemRecorder = new RecordingItemModelOutput(blockModels.itemModelOutput);

        Consumer<BlockModelDefinitionGenerator> blockStateOutput = generator -> {
            recordedBlockStates.put(generator.block(), generator);
            blockModels.blockStateOutput.accept(generator);
        };
        BiConsumer<Identifier, ModelInstance> modelOutput = (id, model) -> {
            recordedModels.put(id, model);
            blockModels.modelOutput.accept(id, model);
        };

        var recordingBlockModels = new BlockModelGenerators(blockStateOutput, itemRecorder, modelOutput);
        var recordingItemModels = new ItemModelGenerators(itemRecorder, modelOutput);
        for (var subProvider : subProviders) {
            subProvider.create(recordingBlockModels, recordingItemModels, partModelCollector).register();
        }

        generateSkyStoneVariants(recordedBlockStates, recordedModels, itemRecorder, blockModels);
    }

    private void generateSkyStoneVariants(Map<Block, BlockModelDefinitionGenerator> blockStates,
            Map<Identifier, ModelInstance> models,
            RecordingItemModelOutput items,
            BlockModelGenerators output) {
        var generator = new SkyStoneModelGenerator(resources, models, output.modelOutput);

        // Storage cell models shown in sky stone drives and ME chests
        for (var cellModel : SkyStoneModels.getCellModels()) {
            if (generator.getSkyStoneModel(cellModel) == null) {
                throw new IllegalStateException("Storage cell model " + cellModel + " has no sky stone textures");
            }
        }

        for (var variant : SkyStoneVariants.getVariants()) {
            var baseItem = variant.base().asItem();
            var skyStoneItem = variant.skyStone().asItem();

            ClientItem baseClientItem = items.get(baseItem);
            if (baseItem instanceof BlockItem baseBlockItem && skyStoneItem instanceof BlockItem skyStoneBlockItem) {
                var baseBlockState = blockStates.get(baseBlockItem.getBlock());
                if (baseBlockState == null) {
                    throw new IllegalStateException("Missing block state definition for " + baseItem);
                }
                output.blockStateOutput.accept(
                        generator.createBlockModelDefinition(skyStoneBlockItem.getBlock(), baseBlockState));

                if (baseClientItem == null) {
                    // Same default as vanilla uses for block items
                    baseClientItem = new ClientItem(
                            ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(baseBlockItem.getBlock())),
                            ClientItem.Properties.DEFAULT);
                }
            } else if (baseItem instanceof IPartItem<?> basePartItem
                    && skyStoneItem instanceof IPartItem<?> skyStonePartItem) {
                var baseClientPart = partModelCollector.get(basePartItem);
                if (baseClientPart == null) {
                    throw new IllegalStateException("Missing part model definition for " + baseItem);
                }
                partModelCollector.register(skyStonePartItem, generator.createClientPart(baseClientPart));
            } else {
                throw new IllegalStateException("Don't know how to generate models for " + skyStoneItem);
            }

            if (baseClientItem == null) {
                throw new IllegalStateException("Missing item model definition for " + baseItem);
            }
            output.itemModelOutput.register(skyStoneItem, generator.createClientItem(baseClientItem));
        }
    }

    /**
     * Records the item models that are generated, while passing them through.
     */
    private static final class RecordingItemModelOutput implements ItemModelOutput {
        private final ItemModelOutput delegate;
        private final Map<Item, ClientItem> items = new IdentityHashMap<>();
        private final Map<Item, Item> copies = new IdentityHashMap<>();

        RecordingItemModelOutput(ItemModelOutput delegate) {
            this.delegate = delegate;
        }

        @Nullable
        ClientItem get(Item item) {
            var donor = copies.get(item);
            return items.get(donor != null ? donor : item);
        }

        @Override
        public void accept(Item item, ItemModel.Unbaked generator, ClientItem.Properties properties) {
            items.put(item, new ClientItem(generator, properties));
            delegate.accept(item, generator, properties);
        }

        @Override
        public void register(Item item, ClientItem clientItem) {
            items.put(item, clientItem);
            delegate.register(item, clientItem);
        }

        @Override
        public void register(Identifier identifier, ClientItem clientItem) {
            delegate.register(identifier, clientItem);
        }

        @Override
        public void copy(Item donor, Item acceptor) {
            copies.put(acceptor, donor);
            delegate.copy(donor, acceptor);
        }
    }

    @Override
    public String getName() {
        return super.getName() + " " + getClass().getName();
    }

    public static final class PartModelCollector implements PartModelOutput {
        private final Map<IPartItem<?>, ClientPart> parts = new HashMap<>();
        private final Map<IPartItem<?>, IPartItem<?>> copies = new HashMap<>();
        private final Supplier<Stream<? extends Holder<Item>>> knownItems;

        public PartModelCollector(Supplier<Stream<? extends Holder<Item>>> knownItems) {
            this.knownItems = knownItems;
        }

        @Override
        public void accept(IPartItem<?> part, PartModel.Unbaked model) {
            this.register(part, new ClientPart(model, ClientPart.Properties.DEFAULT));
        }

        @Override
        public void accept(IPartItem<?> part, PartModel.Unbaked model, ClientPart.Properties properties) {
            this.register(part, new ClientPart(model, properties));
        }

        @Override
        public void copy(IPartItem<?> from, IPartItem<?> to) {
            this.copies.put(to, from);
        }

        @Nullable
        public ClientPart get(IPartItem<?> part) {
            var donor = this.copies.get(part);
            return this.parts.get(donor != null ? donor : part);
        }

        public void register(IPartItem<?> part, ClientPart clientPart) {
            var existingPart = this.parts.put(part, clientPart);
            if (existingPart != null) {
                throw new IllegalStateException("Duplicate part model definition for " + IPartItem.getId(part));
            }
        }

        public void finalizeAndValidate() {
            this.copies.forEach((to, from) -> {
                var clientPart = this.parts.get(from);
                if (clientPart == null) {
                    throw new IllegalStateException("Missing donor: " + from + " -> " + to);
                } else {
                    this.register(to, clientPart);
                }
            });

            var missingPartModels = knownItems.get()
                    .filter(holder -> holder.value() instanceof IPartItem<?> partItem && !isCable(partItem)
                            && !this.parts.containsKey(partItem))
                    .map(holder -> holder.unwrapKey().orElseThrow().identifier())
                    .toList();
            if (!missingPartModels.isEmpty()) {
                throw new IllegalStateException("Missing part model definitions for: " + missingPartModels);
            }
        }

        private boolean isCable(IPartItem<?> partItem) {
            return ICablePart.class.isAssignableFrom(partItem.getPartClass());
        }

        public CompletableFuture<?> save(CachedOutput output, PackOutput.PathProvider pathProvider) {
            return DataProvider.saveAll(
                    output, ClientPart.CODEC,
                    partItem -> pathProvider.json(BuiltInRegistries.ITEM.getKey(partItem.asItem())), this.parts);
        }
    }
}
