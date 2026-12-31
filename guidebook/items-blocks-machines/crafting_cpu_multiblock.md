---
navigation:
  parent: items-blocks-machines/items-blocks-machines-index.md
  title: Crafting CPU Multiblock (Storage, Coprocessor, Monitor, Unit)
  icon: 1k_crafting_storage
  position: 210
categories:
- devices
item_ids:
- ae2:1k_crafting_storage
- ae2:sky_stone_1k_crafting_storage
- ae2:4k_crafting_storage
- ae2:sky_stone_4k_crafting_storage
- ae2:16k_crafting_storage
- ae2:sky_stone_16k_crafting_storage
- ae2:64k_crafting_storage
- ae2:sky_stone_64k_crafting_storage
- ae2:256k_crafting_storage
- ae2:sky_stone_256k_crafting_storage
- ae2:crafting_accelerator
- ae2:sky_stone_crafting_accelerator
- ae2:crafting_monitor
- ae2:sky_stone_crafting_monitor
- ae2:crafting_unit
- ae2:sky_stone_crafting_unit
---

# The Crafting CPU

<Row gap="20">
<GameScene zoom="4" background="transparent">
  <ImportStructure src="../assets/assemblies/crafting_cpus.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>
<GameScene zoom="4" background="transparent">
  <ImportStructure src="../assets/assemblies/sky_stone_crafting_cpus.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>
</Row>

<Row>
  <BlockImage id="1k_crafting_storage" scale="4" />

  <BlockImage id="crafting_accelerator" scale="4" />

  <BlockImage id="crafting_monitor" scale="4" />

  <BlockImage id="crafting_unit" scale="4" />
</Row>

Crafting CPUs manage crafting requests/jobs. They store the intermediate ingredients while crafting jobs with multiple steps are
being carried out, and affect how big jobs can be, and to some degree how fast they are completed. See [autocrafting](../ae2-mechanics/autocrafting.md)
for more details.

Each crafting CPU handles 1 request or job, so if you want to request both a calculation processor and 256 smooth stone at once, you need 2 CPU multiblocks.

They can be set to handle requests from players, automation (export buses and interfaces), or both.

Right-clicking one brings up a crafting status UI where you can check the progress on the crafting job the CPU is handling.

## Settings

*   The CPU can be set to accept requests from just players, just automation (like <ItemLink id="export_bus" />es with
    <ItemLink id="crafting_card" />s), or both.

## Construction

Crafting CPUs are multiblocks, and must be solid rectangular prisms with no gaps. They are made out of several components.

Each CPU must contain at least 1 crafting storage block (and the minimum viable CPU is in fact just a single 1k crafting storage).

# Crafting Unit

<Row gap="20">
<BlockImage id="crafting_unit" scale="4" />
<BlockImage id="sky_stone_crafting_unit" scale="4" />
</Row>

(Optional) Crafting units simply fill space in a CPU in order to make it a solid rectangular prism, if you don't have enough
of the other components. They are also a base ingredient in the other components.

<RecipeFor id="crafting_unit" />

# Crafting Storage

<Row>
  <BlockImage id="1k_crafting_storage" scale="4" />

  <BlockImage id="4k_crafting_storage" scale="4" />

  <BlockImage id="16k_crafting_storage" scale="4" />

  <BlockImage id="64k_crafting_storage" scale="4" />

  <BlockImage id="256k_crafting_storage" scale="4" />
</Row>

<Row>
  <BlockImage id="sky_stone_1k_crafting_storage" scale="4" />

  <BlockImage id="sky_stone_4k_crafting_storage" scale="4" />

  <BlockImage id="sky_stone_16k_crafting_storage" scale="4" />

  <BlockImage id="sky_stone_64k_crafting_storage" scale="4" />

  <BlockImage id="sky_stone_256k_crafting_storage" scale="4" />
</Row>

(Required) Crafting storages are available in all the standard cell sizes (1k, 4k, 16k, 64k, 256k). They store the ingredients and
intermediate ingredients involved in a craft, so larger or more storages are required for the CPU to handle crafting jobs
with more ingredients.

<Column>
  <Row>
    <RecipeFor id="1k_crafting_storage" />

    <RecipeFor id="4k_crafting_storage" />

    <RecipeFor id="16k_crafting_storage" />
  </Row>

  <Row>
    <RecipeFor id="64k_crafting_storage" />

    <RecipeFor id="256k_crafting_storage" />
  </Row>
</Column>

# Crafting Co-Processing Unit

<Row gap="20">
<BlockImage id="crafting_accelerator" scale="4" />
<BlockImage id="sky_stone_crafting_accelerator" scale="4" />
</Row>

(Optional) Crafting co-processors make the system send out ingredient batches from <ItemLink id="pattern_provider" />s more often
by making the CPU tick faster.
This allows them to keep up with machines that process quickly. An example of this is a pattern provider surrounded by
<ItemLink id="molecular_assembler" />s being able to push ingredients faster than a single assembler can process, and thus
distributing the ingredient batches between the surrounding assemblers.

Some complex recipes have multiple steps that can be done in parallel, like making planks and books simultaneously for making bookshelves.
In the crafting status screen (visible by right-clicking a CPU or with the hammer icon in a [terminal](terminals.md)), these
steps will all show up as "scheduled". Each extra coprocessor allows one more of these steps to be done in parallel (and thus show up as "crafting").
However, this is not as relevant because you'll typically have more coprocessors purely for the insertion speed than a recipe has steps that could conceivably be done in parallel.

<RecipeFor id="crafting_accelerator" />

# Crafting Monitor

<Row gap="20">
<BlockImage id="crafting_monitor" scale="4" />
<BlockImage id="sky_stone_crafting_monitor" scale="4" />
</Row>

(Optional) The crafting monitor displays the job the CPU is handling at the moment.
The screen can be colored with a <ItemLink id="color_applicator" />.

<RecipeFor id="crafting_monitor" />
