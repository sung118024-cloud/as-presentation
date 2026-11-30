// [책임] "수리비는 얼마인가?" 라는 질문의 약속(인터페이스).
// [담당] 공통
// [협력] AsService 는 이 인터페이스만 알고 실제 금액 표는 모른다.
//
// 수리비 기준(점검비, 금액 표)이 바뀌면 새 구현 클래스를 만들어 Main 에서 바꿔 끼운다.

interface CostPolicy {
    fun calculate(type: ProductType, failure: FailureType, isFree: Boolean): Int
}
