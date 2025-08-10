package com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.sbwallet.sbwalletlisteners;

import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.sbwallet.SBWalletBagItem;
import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.sbwallet.SBWalletGui;

public class SBWalletClickListener {

    /**
     * Handles a click event on an inventory slot.
     * If the clicked item is the wallet bag, open the wallet GUI.
     *
     * @param playerId UUID of the player who clicked
     * @param clickedItem The item clicked (your engine’s item type)
     * @param slotIndex The index of the clicked slot
     * @return true if the click was handled (wallet bag clicked), false otherwise
     */
    public static boolean handleClick(UUID playerId, Object clickedItem, int slotIndex) {
        if (clickedItem == null) return false;

        if (SBWalletBagItem.isWalletBagItem(clickedItem)) {
            // Open wallet GUI for player
            SBWalletGui.openForPlayer(playerId);
            return true;
        }

        return false;
    }
}
