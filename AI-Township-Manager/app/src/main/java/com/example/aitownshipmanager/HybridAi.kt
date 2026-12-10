package com.example.aitownshipmanager

/**
 * Hybrid AI boundary:
 * - Local: deterministic grid/planning and confidence safety checks.
 * - Cloud: optional future vision/optimization endpoint.
 *
 * No API key or remote endpoint is bundled. Do not put private API keys in an APK.
 */
interface FarmVisionEngine {
    suspend fun detectBuildings(imagePath: String): List<DetectedBuilding>
}

interface CloudPlanProvider {
    suspend fun improvePlan(localPlan: FarmPlan): FarmPlan
}

class HybridPlanner(
    private val vision: FarmVisionEngine,
    private val cloud: CloudPlanProvider?
) {
    suspend fun plan(latestFramePath: String): FarmPlan {
        val detections = vision.detectBuildings(latestFramePath)
        val local = FarmPlanner.createSymmetricPlan(detections)
        return cloud?.improvePlan(local) ?: local
    }
}
