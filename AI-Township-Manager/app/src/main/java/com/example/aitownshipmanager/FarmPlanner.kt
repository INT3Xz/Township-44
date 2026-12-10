package com.example.aitownshipmanager

/**
 * Platform-independent planning data model.
 * The vision module must populate detected buildings and grid bounds before execution.
 */
data class GridPoint(val column: Int, val row: Int)
data class DetectedBuilding(
    val id: String,
    val kind: BuildingKind,
    val currentCell: GridPoint,
    val widthCells: Int = 1,
    val heightCells: Int = 1,
    val confidence: Float
)
enum class BuildingKind { HOUSE, FACTORY, BARN, FIELD, DECORATION, ROAD, UNKNOWN }

data class Placement(val buildingId: String, val targetCell: GridPoint)
data class FarmPlan(val placements: List<Placement>, val notes: List<String>)

object FarmPlanner {
    /**
     * Safe starter planner: creates district targets only for known building classes.
     * It does not execute moves. Unknown/low-confidence detections are left untouched.
     */
    fun createSymmetricPlan(buildings: List<DetectedBuilding>, confidenceThreshold: Float = 0.90f): FarmPlan {
        val accepted = buildings.filter {
            it.confidence >= confidenceThreshold && it.kind != BuildingKind.UNKNOWN
        }
        val notes = mutableListOf<String>()
        if (accepted.size != buildings.size) {
            notes += "تم استبعاد عناصر غير مؤكدة؛ لا تحركها تلقائيًا."
        }

        val placements = mutableListOf<Placement>()
        val groups = listOf(
            BuildingKind.FACTORY to GridPoint(2, 2),
            BuildingKind.BARN to GridPoint(14, 2),
            BuildingKind.HOUSE to GridPoint(7, 7),
            BuildingKind.FIELD to GridPoint(2, 14),
            BuildingKind.DECORATION to GridPoint(14, 14)
        )
        for ((kind, origin) in groups) {
            accepted.filter { it.kind == kind }.forEachIndexed { index, building ->
                val colOffset = (index % 4) * 2
                val rowOffset = (index / 4) * 2
                placements += Placement(
                    building.id,
                    GridPoint(origin.column + colOffset, origin.row + rowOffset)
                )
            }
        }
        notes += "هذه إحداثيات شبكة منطقية وليست إحداثيات لمس؛ يلزم معايرة منظور اللعبة وحجم الخلايا."
        notes += "قبل التنفيذ يجب التحقق من المساحة، الطرق، حدود الأرض، وحالة وضع التحرير."
        return FarmPlan(placements, notes)
    }
}
