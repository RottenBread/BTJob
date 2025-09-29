package org.rottenbread.bTJob.listeners

import org.bukkit.Sound
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot
import org.rottenbread.bTJob.BTJob.Companion.bookEnable
import org.rottenbread.bTJob.BTJob.Companion.bookLevels
import org.rottenbread.bTJob.data.DataSave

class ItemListener : Listener {

    private val jobBooks = mapOf(
        "§a농부§f의 지식의 책" to "FARMER",
        "§b어부§f의 지식의 책" to "FISHER",
        "§7광부§f의 지식의 책" to "MINER",
        "§c전투§f의 지식의 책" to "HUNTER"
    )

    @EventHandler
    fun onBookUse(event: PlayerInteractEvent) {
        if (event.hand != EquipmentSlot.HAND) return
        if (!event.action.isRightClick) return

        val player = event.player
        val item = player.inventory.itemInMainHand
        val itemName = item.itemMeta?.displayName ?: return

        val jobKey = jobBooks[itemName] ?: return

        val dataSave = DataSave(jobKey)
        val currentLV = dataSave.loadLV(player)

        if (bookEnable && currentLV in bookLevels) {
            if (currentLV >= 100) {
                player.sendMessage("§a[직업] §f이미 최고 레벨입니다.")
                return
            }

            dataSave.saveLV(player, currentLV + 1)
            dataSave.saveEXP(player, 0)

            player.sendMessage("§a[직업] §f지식의 책의 힘으로 한계를 돌파했습니다!")
            player.sendMessage("§a[직업] §f${jobKey}의 레벨이 §e${currentLV + 1}§a가 되었습니다!")
            player.playSound(player.location, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 2.0f)
            item.amount -= 1
            return
        } else {
            player.sendMessage("§c[알림] §f이 책은 ${bookLevels} 레벨에만 사용할 수 있습니다.")
            player.playSound(player.location, Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO, 1.0f, 0.5f)
        }
    }
}