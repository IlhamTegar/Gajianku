package com.zeichi01.gajianku.domain

import com.zeichi01.gajianku.data.local.entity.SavingsTarget
import org.junit.Assert.assertEquals
import org.junit.Test

class SavingsDistributorTest {

    @Test
    fun distributesToHighPriorityBeforeLowerPriority() {
        val targets = listOf(
            SavingsTarget(id = 1, name = "Laptop", targetAmount = 1_000_000, currentAmount = 0, priority = "TINGGI", status = "AKTIF"),
            SavingsTarget(id = 2, name = "Motor", targetAmount = 2_000_000, currentAmount = 0, priority = "TINGGI", status = "AKTIF"),
            SavingsTarget(id = 3, name = "Liburan", targetAmount = 3_000_000, currentAmount = 0, priority = "SEDANG", status = "AKTIF")
        )

        val result = SavingsDistributor.distribute(availableAmount = 2_500_000, targets = targets)

        assertEquals(833_334L, result.allocations[1L])
        assertEquals(1_666_666L, result.allocations[2L])
        assertEquals(0L, result.allocations[3L] ?: 0L)
        assertEquals(2_500_000L, result.totalAllocated)
        assertEquals(0L, result.remaining)
    }

    @Test
    fun fillsAllPriorityLevelsWhenFundsAreSufficient() {
        val targets = listOf(
            SavingsTarget(id = 1, name = "Laptop", targetAmount = 1_000_000, currentAmount = 0, priority = "TINGGI", status = "AKTIF"),
            SavingsTarget(id = 2, name = "Liburan", targetAmount = 1_000_000, currentAmount = 0, priority = "SEDANG", status = "AKTIF")
        )

        val result = SavingsDistributor.distribute(availableAmount = 5_000_000, targets = targets)

        assertEquals(1_000_000L, result.allocations[1L])
        assertEquals(1_000_000L, result.allocations[2L])
        assertEquals(3_000_000L, result.remaining)
    }

    @Test
    fun doesNotAllocateMoreThanASmallTargetNeeds() {
        val targets = listOf(
            SavingsTarget(id = 1, name = "Biaya kecil", targetAmount = 1, currentAmount = 0, priority = "TINGGI", status = "AKTIF"),
            SavingsTarget(id = 2, name = "Target besar", targetAmount = 100, currentAmount = 0, priority = "TINGGI", status = "AKTIF")
        )

        val result = SavingsDistributor.distribute(availableAmount = 50, targets = targets)

        assertEquals(1L, result.allocations[1L])
        assertEquals(49L, result.allocations[2L])
        assertEquals(0L, result.remaining)
    }
}
