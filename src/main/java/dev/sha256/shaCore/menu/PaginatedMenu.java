package dev.sha256.shaCore.menu;

import dev.sha256.shaCore.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public abstract class PaginatedMenu<T> extends Menu {

    private final Map<Integer, T> shown = new HashMap<>();
    private int page;
    private int pageCount = 1;

    protected PaginatedMenu(String title, int rows, Player player) {
        super(title, GuiType.CHEST, rows, player);
        if (rows < 2) {
            throw new IllegalArgumentException("Paginated menus need at least 2 rows");
        }
    }

    protected abstract List<T> getEntries();

    protected abstract ItemStack createItem(T entry);

    protected void onEntryClick(T entry, InventoryClickEvent event) {
    }

    protected void setControls() {
    }

    protected int[] getEntrySlots() {
        return IntStream.range(0, getSize() - 9).toArray();
    }

    protected int getPreviousSlot() {
        return getSize() - 9;
    }

    protected int getNextSlot() {
        return getSize() - 1;
    }

    protected ItemStack getPreviousButton() {
        return new ItemBuilder(Material.ARROW).name("&ePrevious page").lore("&7Page " + page + "/" + pageCount).build();
    }

    protected ItemStack getNextButton() {
        return new ItemBuilder(Material.ARROW).name("&eNext page").lore("&7Page " + (page + 2) + "/" + pageCount).build();
    }

    @Override
    protected final void setItems() {
        List<T> entries = getEntries();
        int[] slots = getEntrySlots();
        pageCount = Pages.count(entries.size(), slots.length);
        page = Pages.clamp(page, pageCount);

        shown.clear();
        List<T> pageEntries = Pages.slice(entries, page, slots.length);
        for (int i = 0; i < pageEntries.size(); i++) {
            T entry = pageEntries.get(i);
            shown.put(slots[i], entry);
            getInventory().setItem(slots[i], createItem(entry));
        }

        setControls();
        if (hasPrevious()) {
            getInventory().setItem(getPreviousSlot(), getPreviousButton());
        }
        if (hasNext()) {
            getInventory().setItem(getNextSlot(), getNextButton());
        }
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        int slot = event.getRawSlot();
        if (slot == getPreviousSlot() && hasPrevious()) {
            setPage(page - 1);
            return;
        }
        if (slot == getNextSlot() && hasNext()) {
            setPage(page + 1);
            return;
        }
        T entry = shown.get(slot);
        if (entry != null) {
            onEntryClick(entry, event);
        }
    }

    @Override
    public void handleDrag(InventoryDragEvent event) {
    }

    public void setPage(int page) {
        this.page = page;
        update();
    }

    public int getPage() {
        return page;
    }

    public int getPageCount() {
        return pageCount;
    }

    public boolean hasPrevious() {
        return page > 0;
    }

    public boolean hasNext() {
        return page < pageCount - 1;
    }
}
