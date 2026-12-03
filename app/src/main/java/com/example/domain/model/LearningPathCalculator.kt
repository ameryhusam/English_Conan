package com.example.domain.model

import com.example.data.curriculum.YemeniCurriculumCatalog

enum class LearningNodeStatus {
    COMPLETED,
    ACTIVE,
    LOCKED
}

data class LearningPathNode(
    val unit: YemeniUnit,
    val section: YemeniLessonSection,
    val orderInSemester: Int,
    val status: LearningNodeStatus,
    val record: LessonSkillRecord?
) {
    val isLocked: Boolean get() = status == LearningNodeStatus.LOCKED
    val isCompleted: Boolean get() = status == LearningNodeStatus.COMPLETED
}

data class SemesterPathSummary(
    val semester: YemeniSemester,
    val nodes: List<LearningPathNode>,
    val completedCount: Int,
    val totalCount: Int,
    val totalXp: Int,
    val avgComprehension: Int,
    val avgGrammar: Int,
    val avgSpelling: Int,
    val avgPronunciation: Int,
    val nextActiveNode: LearningPathNode?
)

object LearningPathCalculator {

    fun isLessonCompleted(
        lessonId: String,
        skillMap: Map<String, LessonSkillRecord>,
        roomProgressBestScores: Map<String, Int> = emptyMap()
    ): Boolean {
        val skillDone = skillMap[lessonId]?.completed == true
        val roomDone = (roomProgressBestScores[lessonId] ?: 0) >= 60
        return skillDone || roomDone
    }

    fun buildSemesterPath(
        semester: YemeniSemester,
        skillMap: Map<String, LessonSkillRecord>,
        roomProgressBestScores: Map<String, Int> = emptyMap()
    ): SemesterPathSummary {
        val semesterUnits = YemeniCurriculumCatalog.unitsForSemester(semester)
        val flatPairs = semesterUnits.flatMap { unit -> unit.sections.map { sec -> unit to sec } }

        val nodes = mutableListOf<LearningPathNode>()
        var previousCompleted = true // First lesson of each semester is unlocked by default
        var activeAssigned = false

        flatPairs.forEachIndexed { index, (unit, section) ->
            val rec = skillMap[section.id]
            val completed = isLessonCompleted(section.id, skillMap, roomProgressBestScores)
            val status = when {
                completed -> LearningNodeStatus.COMPLETED
                previousCompleted && !activeAssigned -> {
                    activeAssigned = true
                    LearningNodeStatus.ACTIVE
                }
                else -> LearningNodeStatus.LOCKED
            }
            nodes.add(
                LearningPathNode(
                    unit = unit,
                    section = section,
                    orderInSemester = index + 1,
                    status = status,
                    record = rec
                )
            )
            previousCompleted = completed
        }

        val completedRecords = nodes.mapNotNull { node ->
            if (node.isCompleted) node.record else null
        }

        fun avgSkill(selector: (LessonSkillRecord) -> Int): Int {
            val nonZero = completedRecords.map(selector).filter { it > 0 }
            return if (nonZero.isEmpty()) 0 else (nonZero.sum() / nonZero.size).coerceIn(0, 100)
        }

        val completedCount = nodes.count { it.isCompleted }
        val totalXp = nodes.sumOf { it.record?.earnedXp ?: 0 }

        return SemesterPathSummary(
            semester = semester,
            nodes = nodes,
            completedCount = completedCount,
            totalCount = nodes.size,
            totalXp = totalXp,
            avgComprehension = avgSkill { it.comprehensionScore },
            avgGrammar = avgSkill { it.grammarScore },
            avgSpelling = avgSkill { it.spellingScore },
            avgPronunciation = avgSkill { it.pronunciationScore },
            nextActiveNode = nodes.firstOrNull { it.status == LearningNodeStatus.ACTIVE }
                ?: nodes.lastOrNull()
        )
    }

    fun nodeStatusForSection(
        sectionId: String,
        unitNumber: Int,
        skillMap: Map<String, LessonSkillRecord>,
        roomProgressBestScores: Map<String, Int> = emptyMap()
    ): LearningPathNode? {
        val semester = if (unitNumber <= 4) YemeniSemester.FIRST else YemeniSemester.SECOND
        return buildSemesterPath(semester, skillMap, roomProgressBestScores)
            .nodes
            .firstOrNull { it.section.id == sectionId }
    }
}
