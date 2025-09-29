package org.rottenbread.bTJob.listeners

import org.bukkit.event.Listener
import org.rottenbread.bTJob.manager.ItemList
import org.bukkit.block.data.Ageable
import org.bukkit.event.EventHandler
import org.bukkit.event.block.BlockBreakEvent
import org.rottenbread.bTJob.data.BlockStorage
import org.rottenbread.bTJob.enum.JobType
import org.rottenbread.bTJob.manager.JobManager.jobLevelup

class BlockBreakListener: Listener {

    @EventHandler
    fun onBlockBreak(event: BlockBreakEvent) {
        val block = event.block
        val location = block.location
        val player = event.player

        val expToAdd = ItemList.expList[block.type] ?: return

        when (block.type) {
            in ItemList.oreList -> {
                if (!BlockStorage.contains(location)) {
                    jobLevelup(player, JobType.MINER, expToAdd)
                } else {
                    BlockStorage.removeBlock(location)
                }
            }
            in ItemList.cropList -> {
                val data = block.blockData
                if ((data is Ageable && data.age == data.maximumAge) || !BlockStorage.contains(location)) {
                    jobLevelup(player, JobType.FARMER, expToAdd)
                } else {
                    BlockStorage.removeBlock(location)
                }
            }
            else -> return
        }
    }
}