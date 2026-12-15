package net.minecraft.server;

// CraftBukkit start
import dev.azurite.spigot.configs.AzuriteConfig;
import dev.azurite.spigot.utils.UnimplementedList;
import org.bukkit.craftbukkit.inventory.CraftInventoryCrafting;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
// CraftBukkit end

public class ContainerPlayer extends Container {

    public InventoryCrafting craftInventory;
    public InventoryCraftResult resultInventory;
    public boolean g;
    private final EntityHuman h;
    // CraftBukkit start
    private CraftInventoryView bukkitEntity = null;
    public final PlayerInventory player;
    // CraftBukkit end

    public ContainerPlayer(final PlayerInventory playerinventory, boolean flag, EntityHuman entityhuman) {
        this.g = flag;
        this.h = entityhuman;
        this.resultInventory = new InventoryCraftResult(); // CraftBukkit - moved to before InventoryCrafting construction
        this.craftInventory = new InventoryCrafting(this, 2, 2, playerinventory.player); // CraftBukkit - pass player
        this.craftInventory.resultInventory = this.resultInventory; // CraftBukkit - let InventoryCrafting know about its result slot
        this.player = playerinventory; // CraftBukkit - save player
        this.a(new SlotResult(playerinventory.player, this.craftInventory, this.resultInventory, 0, 144, 36));

        int j;

        for (int i = 0; i < 2; ++i) {
            for (j = 0; j < 2; ++j) {
                this.a(new Slot(this.craftInventory, j + i * 2, 88 + j * 18, 26 + i * 18));
            }
        }

        for (int ii = 0; ii < 4; ++ii) {
            final int i = ii;
            this.a(new Slot(playerinventory, playerinventory.getSize() - 1 - ii, 8, 8 + ii * 18) {
                public int getMaxStackSize() {
                    return 1;
                }

                public boolean isAllowed(ItemStack itemstack) {
                    return itemstack != null && (itemstack.getItem() instanceof ItemArmor ? ((ItemArmor) itemstack.getItem()).b == i : ((itemstack.getItem() == Item.getItemOf(Blocks.PUMPKIN) || itemstack.getItem() == Items.SKULL) && i == 0));
                }
            });
        }

        for (int i = 0; i < 3; ++i) {
            for (j = 0; j < 9; ++j) {
                this.a(new Slot(playerinventory, j + (i + 1) * 9, 8 + j * 18, 84 + i * 18));
            }
        }

        for (int i = 0; i < 9; ++i) {
            this.a(new Slot(playerinventory, i, 8 + i * 18, 142));
        }

        // Beanes - we use an array instead for faster lookup
        this.b = new UnimplementedList<>();
    }

    public void a(IInventory iinventory) {
        CraftingManager.getInstance().lastCraftView = getBukkitView();
        ItemStack craftResult = CraftingManager.getInstance().craft(this.craftInventory, this.h.world);
        this.resultInventory.setItem(0, craftResult);
        if (super.listeners.isEmpty()) {
            return;
        }

        EntityPlayer player = (EntityPlayer) super.listeners.get(0); // TODO: Is this _always_ correct? Seems like it.
        player.playerConnection.sendPacket(new PacketPlayOutSetSlot(player.activeContainer.windowId, 0, craftResult));
    }

    public void b(EntityHuman entityhuman) {
        super.b(entityhuman);

        for (int i = 0; i < 4; ++i) {
            ItemStack itemstack = this.craftInventory.splitWithoutUpdate(i);

            if (itemstack != null) {
                entityhuman.drop(itemstack, false);
            }
        }

        this.resultInventory.setItem(0, null);
    }

    public boolean a(EntityHuman entityhuman) {
        return true;
    }

    public ItemStack b(EntityHuman entityhuman, int i) {
        ItemStack itemstack = null;
        Slot slot = this.c.get(i);

        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();

            itemstack = itemstack1.cloneItemStack();
            if (i == 0) {
                if (!this.a(itemstack1, 9, 45, true)) {
                    return null;
                }

                slot.a(itemstack1, itemstack);
            } else if (i < 5) {
                if (!this.a(itemstack1, 9, 45, false)) {
                    return null;
                }
            } else if (i < 9) {
                if (!this.a(itemstack1, 9, 45, false)) {
                    return null;
                }
            } else if (itemstack.getItem() instanceof ItemArmor && !this.c.get(5 + ((ItemArmor) itemstack.getItem()).b).hasItem()) {
                int j = 5 + ((ItemArmor) itemstack.getItem()).b;

                if (!this.a(itemstack1, j, j + 1, false)) {
                    return null;
                }
            } else if (i < 36) {
                if (!this.a(itemstack1, 36, 45, false)) {
                    return null;
                }
            } else if (i < 45) {
                if (!this.a(itemstack1, 9, 36, false)) {
                    return null;
                }
            } else if (!this.a(itemstack1, 9, 45, false)) {
                return null;
            }

            if (itemstack1.count == 0) {
                slot.set(null);
            } else {
                slot.f();
            }

            if (itemstack1.count == itemstack.count) {
                return null;
            }

            slot.a(entityhuman, itemstack1);
        }

        return itemstack;
    }

    public boolean a(ItemStack itemstack, Slot slot) {
        return slot.inventory != this.resultInventory && super.a(itemstack, slot);
    }

    // CraftBukkit start
    @Override
    public CraftInventoryView getBukkitView() {
        if (bukkitEntity != null) {
            return bukkitEntity;
        }

        bukkitEntity = new CraftInventoryView(this.player.player.getBukkitEntity(), new CraftInventoryCrafting(this.craftInventory, this.resultInventory), this);
        return bukkitEntity;
    }
    // CraftBukkit end

    // Beanes - more optimized inventory update + item use desync fix
    @Override
    public void b() {
        // Update result slot
        this.updateSlot(this.resultInventory.items[0], 0);

        // Update crafting slots
        this.updateSlot(this.craftInventory.items[0],1);
        this.updateSlot(this.craftInventory.items[1], 2);
        this.updateSlot(this.craftInventory.items[2], 3);
        this.updateSlot(this.craftInventory.items[3], 4);

        // Update armor slots
        this.updateSlot(this.player.armor[3], 5);
        this.updateSlot(this.player.armor[2], 6);
        this.updateSlot(this.player.armor[1], 7);
        this.updateSlot(this.player.armor[0], 8);

        // Update inventory slots
        this.updateSlot(this.player.items[9], 9);
        this.updateSlot(this.player.items[10], 10);
        this.updateSlot(this.player.items[11], 11);
        this.updateSlot(this.player.items[12], 12);
        this.updateSlot(this.player.items[13], 13);
        this.updateSlot(this.player.items[15], 15);
        this.updateSlot(this.player.items[16], 16);
        this.updateSlot(this.player.items[14], 14);
        this.updateSlot(this.player.items[17], 17);
        this.updateSlot(this.player.items[18], 18);
        this.updateSlot(this.player.items[19], 19);
        this.updateSlot(this.player.items[20], 20);
        this.updateSlot(this.player.items[21], 21);
        this.updateSlot(this.player.items[22], 22);
        this.updateSlot(this.player.items[23], 23);
        this.updateSlot(this.player.items[24], 24);
        this.updateSlot(this.player.items[25], 25);
        this.updateSlot(this.player.items[26], 26);
        this.updateSlot(this.player.items[27], 27);
        this.updateSlot(this.player.items[28], 28);
        this.updateSlot(this.player.items[29], 29);
        this.updateSlot(this.player.items[30], 30);
        this.updateSlot(this.player.items[31], 31);
        this.updateSlot(this.player.items[32], 32);
        this.updateSlot(this.player.items[33], 33);
        this.updateSlot(this.player.items[34], 34);
        this.updateSlot(this.player.items[35], 35);

        // Calculate using slot for item use desync
        int slotUsing = -1;
        int slotEating = -1;

        if (AzuriteConfig.patchItemDesyncBug.getValue()) {
            ItemStack itemInHand = this.player.getItemInHand();
            if (itemInHand != null) {
                EnumAnimation animation = itemInHand.getItem().e(itemInHand);

                if (animation == EnumAnimation.BLOCK || animation == EnumAnimation.BOW) {
                    slotUsing = this.player.itemInHandIndex;
                }
            }
        }

        if (player.player.isEating() && AzuriteConfig.patchDropEatRunBug.getValue()) {
            ItemStack itemInHand = this.player.getItemInHand();
            if (itemInHand != null) {
                EnumAnimation animation = itemInHand.getItem().e(itemInHand);

                if (animation == EnumAnimation.EAT) {
                    slotEating = this.player.itemInHandIndex;
                }
            }
        }

        // Update hotbar slots
        for (int slotIndex = 36; slotIndex <= 44; slotIndex++) {
            int inventoryIndex = slotIndex - 36;

            if (inventoryIndex == slotEating) {
                this.updateSlotWithEatTransaction(this.player.items[inventoryIndex], slotIndex);
            } else if (inventoryIndex != slotUsing) {
                this.updateSlot(this.player.items[inventoryIndex], slotIndex);
            } else {
                this.updateSlotNoDurability(this.player.items[inventoryIndex], slotIndex);
            }


        }

        this.tickCount++;
    }

    private final ItemStack[] lastItemStacks = new ItemStack[45];

    // Beanes - we override this so we dont add null to this.b (as this.b is not implemented)
    @Override
    protected Slot a(Slot slot) {
        slot.rawSlotIndex = this.c.size();
        this.c.add(slot);
        return slot;
    }


    // Beanes - we override this so we dont add update this.b (as this.b is not implemented)
    @Override
    public void updateSlotsToLatest() {
        for (int slotIndex = 0; slotIndex < this.c.size(); slotIndex++) {
            ItemStack lastItemStack = this.c.get(slotIndex).getItem();
            ItemStack newItemStack = (lastItemStack == null) ? null : lastItemStack.cloneItemStack();
            this.lastItemStacks[slotIndex] = newItemStack;
        }
    }

    private void updateSlot(ItemStack lastItemStack, int slotIndex) {
        ItemStack newItemStack = lastItemStacks[slotIndex];
        if (!ItemStack.fastMatches(newItemStack, lastItemStack) || (this.tickCount % 20 == 0 && !ItemStack.matches(newItemStack, lastItemStack))) {
            newItemStack = (lastItemStack == null) ? null : lastItemStack.cloneItemStack();
            lastItemStacks[slotIndex] = newItemStack;
            for (ICrafting listener : this.listeners)
                listener.a(this, slotIndex, newItemStack);
        }
    }

    private void updateSlotNoDurability(ItemStack lastItemStack, int slotIndex) {
        ItemStack newItemStack = lastItemStacks[slotIndex];
        if (!ItemStack.fastMatchesWithoutDurability(newItemStack, lastItemStack) || (this.tickCount % 20 == 0 && !ItemStack.matchesWithoutDurability(newItemStack, lastItemStack))) {
            newItemStack = (lastItemStack == null) ? null : lastItemStack.cloneItemStack();
            lastItemStacks[slotIndex] = newItemStack;
            for (ICrafting listener : this.listeners)
                listener.a(this, slotIndex, newItemStack);
        }
    }

    private void updateSlotWithEatTransaction(ItemStack lastItemStack, int slotIndex) {
        ItemStack newItemStack = lastItemStacks[slotIndex];
        if (!ItemStack.fastMatches(newItemStack, lastItemStack) || (this.tickCount % 20 == 0 && !ItemStack.matches(newItemStack, lastItemStack))) {
            newItemStack = (lastItemStack == null) ? null : lastItemStack.cloneItemStack();
            lastItemStacks[slotIndex] = newItemStack;
            for (ICrafting listener : this.listeners) {
                if (listener == player.player) {
                    player.player.sendPacket(new PacketPlayOutTransaction(
                            0,
                            (short) (Short.MAX_VALUE - 1),
                            false
                    ));
                }

                listener.a(this, slotIndex, newItemStack);
            }
        }
    }
}
