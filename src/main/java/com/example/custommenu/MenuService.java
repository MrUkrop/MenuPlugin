package com.example.custommenu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class MenuService {

    private final CustomMenuPlugin plugin;
    private final WarpManager warps;
    private final LegacyComponentSerializer legacy = LegacyComponentSerializer.legacySection();

    public MenuService(CustomMenuPlugin plugin, WarpManager warps) {
        this.plugin = plugin;
        this.warps = warps;
    }

    public void openMainMenu(Player player) {
        MenuHolder holder = new MenuHolder(MenuType.MAIN);
        Component title = legacy.deserialize(
                plugin.getConfig().getString("menu.main-title-glyphs", "\uE000\uE001\uE002\uE003")
        );
        Inventory inv = Bukkit.createInventory(holder, 27, title);
        holder.setInventory(inv);
        player.openInventory(inv);
    }

    public void openAuction(Player player, int page) {
        MenuHolder holder = new MenuHolder(MenuType.AUCTION);
        Component title = legacy.deserialize(
                plugin.getConfig().getString("menu.ah-title-glyph", "\uE100")
        );
        Inventory inv = Bukkit.createInventory(holder, 54, title);

        holder.setInventory(inv);
        holder.setPage(Math.max(1, page));
        holder.setTotalPages(1);

        inv.setItem(45, marker(Material.PAPER, 1001, "\uE101"));
        inv.setItem(46, marker(Material.PAPER, 1002, "\uE102"));
        inv.setItem(47, marker(Material.PAPER, 1003, "\uE103"));
        inv.setItem(49, marker(Material.PAPER, 1005, "\uE105"));
        inv.setItem(51, marker(Material.PAPER, 1004, "\uE104"));

        player.openInventory(inv);
    }

    public void openWarps(Player player, int page) {
        MenuHolder holder = new MenuHolder(MenuType.WARPS);
        Component title = legacy.deserialize(
                plugin.getConfig().getString("menu.warps-title-glyph", "\uE110")
        );
        Inventory inv = Bukkit.createInventory(holder, 54, title);
        holder.setInventory(inv);

        List<String> names = warps.getNames();
        int perPage = plugin.getConfig().getInt("warps.items-per-page", 45);
        int totalPages = Math.max(1, (int) Math.ceil(names.size() / (double) perPage));
        int safePage = Math.max(1, Math.min(page, totalPages));

        holder.setPage(safePage);
        holder.setTotalPages(totalPages);

        int start = (safePage - 1) * perPage;
        int end = Math.min(start + perPage, names.size());

        for (int i = start; i < end; i++) {
            String name = names.get(i);
            ItemStack item = new ItemStack(Material.ENDER_PEARL);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.displayName(Component.text("§b" + name));
                meta.setCustomModelData(2000);
                item.setItemMeta(meta);
            }
            inv.setItem(i - start, item);
        }

        inv.setItem(45, marker(Material.PAPER, 1001, "\uE101"));
        inv.setItem(46, marker(Material.PAPER, 1002, "\uE102"));
        inv.setItem(47, marker(Material.PAPER, 1003, "\uE103"));
        inv.setItem(49, marker(Material.PAPER, 1005, "\uE105"));
        inv.setItem(51, marker(Material.PAPER, 1004, "\uE104"));

        player.openInventory(inv);
    }

    private ItemStack marker(Material material, int customModelData, String display) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(customModelData);
            meta.displayName(Component.text(display));
            item.setItemMeta(meta);
        }
        return item;
    }
}
