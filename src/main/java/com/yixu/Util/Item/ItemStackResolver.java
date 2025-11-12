package com.yixu.Util.Item;

import dev.lone.itemsadder.api.CustomBlock;
import dev.lone.itemsadder.api.CustomStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class ItemStackResolver {

    public static String getItemDisplayName(String itemID) {

        itemID = itemID.toLowerCase();

        String[] itemNameSplit = itemID.split(":", 2);
        String itemType = itemNameSplit[0];
        String itemName = itemNameSplit.length > 1 ? itemNameSplit[1] : "";

        String itemDisplayName = "";

        switch (itemType) {
            case "itemsadder":
                CustomStack customStack = CustomStack.getInstance(itemName);
                if (customStack == null) {
                    Bukkit.getLogger().severe("材质 " + itemID + " 发生解析错误，请查看配置文件！");
                    return itemDisplayName;
                }
                itemDisplayName = customStack.getDisplayName();
                break;

            default:
                return itemDisplayName;
        }

        return itemDisplayName;
    }

    public static String splitItemNamespaceID(String itemID) {
        String[] itemNameSplit = itemID.split(":", 2);
        return itemNameSplit.length > 1 ? itemNameSplit[1] : "";
    }

}
