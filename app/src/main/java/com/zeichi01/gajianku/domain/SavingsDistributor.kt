package com.zeichi01.gajianku.domain

import com.zeichi01.gajianku.data.local.entity.SavingsTarget

data class DistributionResult(
    val allocations: Map<Long, Long>,
    val totalAllocated: Long,
    val remaining: Long
)

object SavingsDistributor {

    private val priorityOrder = mapOf("TINGGI" to 1, "SEDANG" to 2, "RENDAH" to 3)

    fun distribute(
        availableAmount: Long,
        targets: List<SavingsTarget>
    ): DistributionResult {
        if (availableAmount <= 0 || targets.isEmpty()) {
            return DistributionResult(emptyMap(), 0, availableAmount.coerceAtLeast(0))
        }

        val sortedTargets = targets
            .filter { it.status == "AKTIF" }
            .sortedWith(
                compareBy(
                    { priorityOrder[it.priority] ?: 99 },
                    { it.sortOrder },
                    { it.createdAt }
                )
            )

        val allocations = mutableMapOf<Long, Long>()
        var remaining = availableAmount
        val byPriority = sortedTargets.groupBy { it.priority }

        for (priority in listOf("TINGGI", "SEDANG", "RENDAH")) {
            if (remaining <= 0) break
            val levelTargets = byPriority[priority] ?: continue
            val needs = levelTargets.associate { target ->
                target.id to (target.targetAmount - target.currentAmount).coerceAtLeast(0)
            }
            val totalNeed = needs.values.sum()
            if (totalNeed <= 0) continue

            if (remaining >= totalNeed) {
                levelTargets.forEach { target ->
                    val need = needs[target.id] ?: 0L
                    allocations[target.id] = need
                    remaining -= need
                }
            } else {
                // Distribute in proportion to remaining need, capping each target at its goal.
                // sortOrder only decides who receives leftover rounding units first.
                val levelAllocations = mutableMapOf<Long, Long>()
                var pool = remaining

                while (pool > 0) {
                    val candidates = levelTargets.filter { target ->
                        (needs[target.id] ?: 0L) > (levelAllocations[target.id] ?: 0L)
                    }
                    if (candidates.isEmpty()) break

                    val totalUnfilledNeed = candidates.sumOf { target ->
                        (needs[target.id] ?: 0L) - (levelAllocations[target.id] ?: 0L)
                    }
                    if (totalUnfilledNeed <= 0) break

                    var distributedThisRound = 0L
                    candidates.forEach { target ->
                        val unfilledNeed =
                            (needs[target.id] ?: 0L) - (levelAllocations[target.id] ?: 0L)
                        val proposed = (pool.toDouble() * unfilledNeed / totalUnfilledNeed).toLong()
                        val share = proposed.coerceAtMost(unfilledNeed)
                        if (share > 0) {
                            levelAllocations[target.id] =
                                (levelAllocations[target.id] ?: 0L) + share
                            distributedThisRound += share
                        }
                    }
                    pool -= distributedThisRound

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
