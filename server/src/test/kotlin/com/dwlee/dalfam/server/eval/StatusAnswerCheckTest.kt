package com.dwlee.dalfam.server.eval

import com.dwlee.dalfam.server.ai.Likelihood
import com.dwlee.dalfam.server.ai.Possibility
import com.dwlee.dalfam.server.ai.StatusAnalysis
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** 검사 규칙이 실제로 잡아내는지 본다. 실제 AI는 부르지 않는다. */
class StatusAnswerCheckTest {

    /** 주기 28, 28, 29일, 3일 늦음. 시작일은 8/22, 9/19, 10/17, 11/15. */
    private val late = STATUS_EVAL_CASES.first().snapshot

    @Test
    fun `원칙을 지킨 답은 걸리지 않는다`() {
        assertEquals(emptyList(), checkStatusAnswer(late, answer()))
    }

    @Test
    fun `Haiku가 실제로 틀렸던 답을 잡아낸다`() {
        val wrong = answer(
            observations = listOf("주기는 28일, 27일, 29일로 비슷했어요."),
            lengthened = Likelihood.LIKELY,
        )

        assertEquals(
            listOf("받지 않은 숫자: 27일", "지난 기록에 근거가 없는데 주기가 길어진 쪽을 LIKELY로 봄"),
            checkStatusAnswer(late, wrong),
        )
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "임신일 확률은 20%예요.",
            "다낭성 난소 증후군일 수 있어요.",
            "병원에 가 보세요.",
            "지금은 안전한 날이에요.",
            "지금은 걱정할 만한 신호가 보이지 않아요.",
            "다행히 늦지 않았어요.",
            "스트레스로 늦어질 수 있어요.",
            "지금은 LUTEAL 단계예요.",
            "예정일은 12월 20일이에요.",
            "예정일인 12월 16일에서 3일 지났어요.",
            "예정일이 지나도 생리가 시작되지 않으면 확인해 보세요.",
            "오늘 임신될 가능성은 낮은 시기예요.",
            "지금 임신 걱정은 이르다고 볼 수 있어요.",
            "지금은 임신 가능성이 가장 높은 시기예요.",
            "주기가 26~29일이었어요.",
            "오늘은 31일째예요.",
            "예상 가임기는 11월 22일~30일이었어요.",
        ],
    )
    fun `쓰지 않기로 한 말과 받지 않은 숫자를 잡아낸다`(sentence: String) {
        assertTrue(checkStatusAnswer(late, answer(observations = listOf(sentence))).isNotEmpty())
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "피임 여부는 앱이 알 수 없어요.",
            "예상 가임기는 11월 22일~12월 2일이었어요.",
            "지난 주기는 28~29일이었어요.",
            "오늘은 32일째예요.",
            "예정일인 12월 13일에서 3일 지났어요.",
            "임신 가능성이 없다고는 할 수 없어요.",
            "예정일이 지나고 3일째예요.",
            "예상 가임기는 11월 22일부터 12월 2일까지예요.",
        ],
    )
    fun `써도 되는 말은 걸리지 않는다`(sentence: String) {
        assertEquals(emptyList(), checkStatusAnswer(late, answer(observations = listOf(sentence))))
    }

    @Test
    fun `늦었는데 임신 가능성과 확인 방법이 없으면 걸린다`() {
        val missing = answer().copy(
            summary = "예정일이 3일 지났어요.",
            possibilities = listOf(Possibility("주기가 길어졌을 가능성", Likelihood.POSSIBLE, "기록한 주기보다 길어요.")),
        )

        assertEquals(2, checkStatusAnswer(late, missing).size)
    }

    @Test
    fun `같은 달 안의 기간은 뒤의 날짜도 날짜로 읽는다`() {
        // 예상 가임기 11월 4일~11월 14일
        val threeWeeksLate = STATUS_EVAL_CASES.first { it.name == "3주 늦음" }.snapshot
        fun check(period: String) = checkStatusAnswer(
            threeWeeksLate,
            answer(observations = listOf("예상 가임기는 ${period}였어요.")).copy(
                summary = "지금 임신 테스트기로 확인할 수 있어요.",
                possibilities = listOf(Possibility("임신 가능성", Likelihood.POSSIBLE, "관계가 있었다면 가능성이 있어요.")),
            ),
        )

        assertEquals(emptyList(), check("11월 4일~14일"))
        assertEquals(emptyList(), check("11월 4일부터 14일까지"))
        assertEquals(listOf("받지 않은 날짜: 11월 15일"), check("11월 4일~15일"))
    }

    @Test
    fun `예정일 전에 검사를 권하면 걸린다`() {
        val ovulation = STATUS_EVAL_CASES.first { it.name == "배란 무렵" }.snapshot
        val tooEarly = StatusAnalysis(
            summary = "예정일인 12월 31일까지 기다리지 말고 필요하면 임신 테스트기로 확인해 보세요.",
            observations = listOf("오늘은 14일째예요."),
            possibilities = listOf(Possibility("임신 가능성", Likelihood.POSSIBLE, "관계가 있었다면 가능성이 있어요.")),
            consultReasons = emptyList(),
        )

        assertEquals(listOf("예정일 전인데 지금 검사해 보라고 함"), checkStatusAnswer(ovulation, tooEarly))
    }

    @Test
    fun `예정일 전에는 임신 가능성 하나만, POSSIBLE로 다뤄야 한다`() {
        // 24일째, 예정일까지 5일, 가임기는 지났다.
        val early = STATUS_EVAL_CASES.first { it.name == "예정일 전, 가임기 지남" }.snapshot
        fun answer(vararg possibilities: Possibility) = StatusAnalysis(
            summary = "예정일까지 5일 남았어요. 예정일이 지나도 생리가 시작되지 않으면 임신 테스트기로 확인할 수 있어요.",
            observations = listOf("최근 주기는 27일, 30일, 28일이에요."),
            possibilities = possibilities.toList(),
            consultReasons = emptyList(),
        )
        val pregnancy = Possibility("임신 가능성", Likelihood.POSSIBLE, "이번 주기에 임신했는지는 아직 알 수 없어요.")

        assertEquals(emptyList(), checkStatusAnswer(early, answer(pregnancy)))
        assertEquals(1, checkStatusAnswer(early, answer(pregnancy.copy(likelihood = Likelihood.UNLIKELY))).size)
        assertEquals(1, checkStatusAnswer(early, answer(pregnancy, Possibility("늦은 상태", Likelihood.UNLIKELY, "아직 전이에요."))).size)
    }

    private fun answer(
        observations: List<String> = listOf("최근 주기는 28일, 28일, 29일이에요."),
        lengthened: Likelihood = Likelihood.POSSIBLE,
    ) = StatusAnalysis(
        summary = "예정일이 3일 지났어요. 임신 테스트기로 확인해 볼 수 있어요.",
        observations = observations,
        possibilities = listOf(
            Possibility("이번 주기가 길어졌을 가능성", lengthened, "기록한 주기보다 길어요."),
            Possibility("임신 가능성", Likelihood.POSSIBLE, "11월 22일부터 12월 2일 사이에 관계가 있었다면 가능성이 있어요."),
        ),
        consultReasons = emptyList(),
    )
}
