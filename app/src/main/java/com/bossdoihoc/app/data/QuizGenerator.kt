package com.bossdoihoc.app.data

import com.bossdoihoc.app.model.QuestionType
import com.bossdoihoc.app.model.QuizQuestion
import com.bossdoihoc.app.model.VocabWord

object QuizGenerator {
    fun generateQuiz(hskFilter: Int, totalQuestions: Int = 10): List<QuizQuestion> {
        val pool = VocabData.byLevel(hskFilter).shuffled()
        if (pool.isEmpty()) return emptyList()
        val count = totalQuestions.coerceAtMost(pool.size)
        val chosenWords = pool.take(count)
        val types = List(count) { idx ->
            when (idx % 3) {
                0 -> QuestionType.PICK_MEANING
                1 -> QuestionType.PICK_HANZI
                else -> QuestionType.ODD_ONE_OUT
            }
        }.shuffled()

        return chosenWords.mapIndexed { idx, word ->
            when (types[idx]) {
                QuestionType.PICK_MEANING -> buildPickMeaning(idx, word, pool)
                QuestionType.PICK_HANZI -> buildPickHanzi(idx, word, pool)
                QuestionType.ODD_ONE_OUT -> buildOddOneOut(idx, word, pool)
            }
        }
    }

    private fun buildPickMeaning(index: Int, target: VocabWord, pool: List<VocabWord>): QuizQuestion {
        val distractors = pool
            .filter { it.id != target.id && it.meaning != target.meaning }
            .shuffled()
            .take(3)
            .toMutableList()
        if (distractors.size < 3) {
            val extras = VocabData.allWords
                .filter { w ->
                    w.id != target.id &&
                        w.meaning != target.meaning &&
                        distractors.none { it.id == w.id }
                }
                .shuffled()
                .take(3 - distractors.size)
            distractors.addAll(extras)
        }
        val optionsWords = (distractors + target).shuffled()
        val correctIdx = optionsWords.indexOfFirst { it.id == target.id }

        return QuizQuestion(
            index = index,
            type = QuestionType.PICK_MEANING,
            prompt = target.hanzi,
            promptPinyin = target.pinyin,
            hskLevel = target.hskLevel,
            topic = target.topic,
            options = optionsWords.map { it.meaning },
            correctIndex = correctIdx,
            targetWord = target,
            explanation = "${target.hanzi} (${target.pinyin}) nghĩa là \"${target.meaning}\" — ${target.topic}."
        )
    }

    private fun buildPickHanzi(index: Int, target: VocabWord, pool: List<VocabWord>): QuizQuestion {
        val distractors = pool
            .filter { it.id != target.id && it.hanzi != target.hanzi }
            .shuffled()
            .take(3)
            .toMutableList()
        if (distractors.size < 3) {
            val extras = VocabData.allWords
                .filter { w ->
                    w.id != target.id &&
                        w.hanzi != target.hanzi &&
                        distractors.none { it.id == w.id }
                }
                .shuffled()
                .take(3 - distractors.size)
            distractors.addAll(extras)
        }
        val optionsWords = (distractors + target).shuffled()
        val correctIdx = optionsWords.indexOfFirst { it.id == target.id }

        return QuizQuestion(
            index = index,
            type = QuestionType.PICK_HANZI,
            prompt = target.meaning,
            promptPinyin = null,
            hskLevel = target.hskLevel,
            topic = target.topic,
            options = optionsWords.map { it.hanzi },
            optionSubtitles = optionsWords.map { it.pinyin },
            correctIndex = correctIdx,
            targetWord = target,
            explanation = "\"${target.meaning}\" viết là ${target.hanzi} (${target.pinyin})."
        )
    }

    private fun buildOddOneOut(index: Int, oddTarget: VocabWord, pool: List<VocabWord>): QuizQuestion {
        val candidateTopicsInPool = pool
            .map { it.topic }
            .distinct()
            .filter { topic ->
                topic != oddTarget.topic && pool.count { it.topic == topic } >= 3
            }

        val candidateTopicsAll = VocabData.allWords
            .map { it.topic }
            .distinct()
            .filter { topic ->
                topic != oddTarget.topic && VocabData.allWords.count { it.topic == topic } >= 3
            }

        val groupTopic = candidateTopicsInPool.randomOrNull()
            ?: candidateTopicsAll.randomOrNull()
            ?: return buildPickMeaning(index, oddTarget, pool)

        val sameTopicSource = pool.filter { it.topic == groupTopic }.ifEmpty {
            VocabData.allWords.filter { it.topic == groupTopic }
        }
        val groupWords = sameTopicSource.shuffled().take(3)
        val optionsWords = (groupWords + oddTarget).shuffled()
        val correctIdx = optionsWords.indexOfFirst { it.id == oddTarget.id }
        val isHskGroup = Regex("^HSK\\s*\\d$", RegexOption.IGNORE_CASE).matches(groupTopic)

        return QuizQuestion(
            index = index,
            type = QuestionType.ODD_ONE_OUT,
            prompt = if (isHskGroup) {
                "Tìm từ khác cấp độ HSK với 3 từ còn lại"
            } else {
                "Tìm từ khác chủ đề với 3 từ còn lại"
            },
            promptPinyin = null,
            hskLevel = oddTarget.hskLevel,
            topic = groupTopic,
            options = optionsWords.map { it.hanzi },
            optionSubtitles = optionsWords.map { "${it.pinyin} · ${it.meaning}" },
            correctIndex = correctIdx,
            targetWord = oddTarget,
            explanation = if (isHskGroup) {
                "3 từ kia thuộc nhóm $groupTopic. Riêng ${oddTarget.hanzi} (${oddTarget.meaning}) thuộc HSK ${oddTarget.hskLevel}."
            } else {
                "3 từ kia thuộc chủ đề \"$groupTopic\". Riêng ${oddTarget.hanzi} (${oddTarget.meaning}) thuộc chủ đề \"${oddTarget.topic}\"."
            }
        )
    }
}
