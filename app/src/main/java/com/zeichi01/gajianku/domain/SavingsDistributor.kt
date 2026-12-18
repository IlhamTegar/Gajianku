package com.zeichi01.gajianku.domain

import android.util.Log
import com.zeichi01.gajianku.data.local.entity.SavingsTarget

data class DistributionResult(
    val allocations: Map<Long, Long>,
    val totalAllocated: Long,
    val remaining: Long
)

object SavingsDistributor {

    private val PRIORITY_ORDER = mapOf("TINGGI" to 1, "SEDANG" to 2, "RENDAH" to 3)

    fun distribute(
        availableAmount: Long,
        targets: List<SavingsTarget>
    ): DistributionResult {
        if (availableAmount <= 0 || targets.isEmpty()) {
            return DistributionResult(emptyMap(), 0, availableAmount.coerceAtLeast(0))
        }

        // 1. Filter target AKTIF dan urutkan: prioritas dulu, lalu sortOrder
        val sortedTargets = targets
            .filter { it.status == "AKTIF" }
            .sortedWith(
                compareBy(
                    { PRIORITY_ORDER[it.priority] ?: 99 },
                    { it.sortOrder },
                    { it.createdAt }
                )
            )

        Log.d("SavingsDistributor", "Sorted targets: ${sortedTargets.map { "${it.name} (${it.priority}, sortOrder=${it.sortOrder}, need=${it.targetAmount - it.currentAmount})" }}")
        Log.d("SavingsDistributor", "Available: $availableAmount")

        val allocations = mutableMapOf<Long, Long>()
        var remaining = availableAmount

        // 2. Proses per level prioritas
        val byPriority = sortedTargets.groupBy { it.priority }
        for (priority in listOf("TINGGI", "SEDANG", "RENDAH")) {
            if (remaining <= 0) break
            val levelTargets = byPriority[priority] ?: continue
            if (levelTargets.isEmpty()) continue

            // 3. Hitung kebutuhan dan bobot per target
            val needs = levelTargets.associate { it.id to (it.targetAmount - it.currentAmount).coerceAtLeast(0) }
            val totalNeed = needs.values.sum()
            if (totalNeed <= 0) continue

            // 4. Jika uang cukup untuk semua di level ini, isi penuh
            if (remaining >= totalNeed) {
                for (target in levelTargets) {
                    val need = needs[target.id] ?: 0
                    allocations[target.id] = need
                    remaining -= need
                }
            } else {
                // 5. Jika uang belum cukup, bagi proporsional dengan bobot urutan.
                // Batasi setiap bagian pada kebutuhan target lalu salurkan ulang sisa
                // agar pembulatan atau bobot tidak membuat target melewati nominal.
                val weights = levelTargets.mapIndexed { index, target ->
                    target.id to when (index) {
                        0 -> 3L
                        1 -> 2L
                        else -> 1L
                    }
                }.toMap()
                val levelAllocations = mutableMapOf<Long, Long>()
                var pool = remaining

                while (pool > 0) {
                    val candidates = levelTargets.filter { target ->
                        (needs[target.id] ?: 0L) > (levelAllocations[target.id] ?: 0L)
                    }
                    if (candidates.isEmpty()) break

                    val totalWeightedNeed = candidates.sumOf { target ->
                        val unfilledNeed = (needs[target.id] ?: 0L) - (levelAllocations[target.id] ?: 0L)
                        unfilledNeed * (weights[target.id] ?: 1L)
                    }
                    if (totalWeightedNeed <= 0) break

                    var distributedThisRound = 0L
                    candidates.forEach { target ->
                        val unfilledNeed = (needs[target.id] ?: 0L) - (levelAllocations[target.id] ?: 0L)
                        val weightedNeed = unfilledNeed * (weights[target.id] ?: 1L)
                        val proposed = (pool.toDouble() * weightedNeed / totalWeightedNeed).toLong()
                        val share = proposed.coerceAtMost(unfilledNeed)
                        if (share > 0) {
                            levelAllocations[target.id] = (levelAllocations[target.id] ?: 0L) + share
                            distributedThisRound += share
                        }
                    }
                    pool -= distributedThisRound

                    // Berikan sisa pembulatan satu rupiah per target yang masih perlu dana.
                    if (pool > 0) {
                        for (target in candidates) {
                            if (pool == 0L) break
                            val allocated = levelAllocations[target.id] ?: 0L
                            if (allocated < (needs[target.id] ?: 0L)) {
                                levelAllocations[target.id] = allocated + 1
                                pool -= 1
                                distributedThisRound += 1
                            }
                        }
                    }

                    if (distributedThisRound == 0L) break
                }

                levelAllocations.forEach { (targetId, amount) ->
                    allocations[targetId] = amount
                }
                remaining = pool
                break
            }
        }

        return DistributionResult(
            allocations = allocations,
            totalAllocated = allocations.values.sum(),
            remaining = remaining
        )
    }
}