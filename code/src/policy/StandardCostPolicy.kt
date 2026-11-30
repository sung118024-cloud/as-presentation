// [책임] 안내서 5-2 의 기본 수리비 표를 구현한다. 수리비 숫자는 프로그램 전체에서 여기에만 있다.
// [담당] 공통
// [협력] CostPolicy 를 구현한다.
//
// 무상이면 0원
// 유상이면 기본 수리비 + 점검비(10,000원)

class StandardCostPolicy : CostPolicy {
    private val inspectionFee = 10_000

    override fun calculate(type: ProductType, failure: FailureType, isFree: Boolean): Int {
        if (isFree) {
            return 0
        }
        return baseCost(type, failure) + inspectionFee
    }

    // 기본 수리비 표 (행: 고장 유형, 열: 제품 유형)
    private fun baseCost(type: ProductType, failure: FailureType): Int {
        return when (type) {
            ProductType.DIGITAL -> when (failure) {
                FailureType.POWER -> 60_000
                FailureType.MALFUNCTION -> 40_000
                FailureType.USER_DAMAGE -> 90_000
            }
            ProductType.SMALL_APPLIANCE -> when (failure) {
                FailureType.POWER -> 40_000
                FailureType.MALFUNCTION -> 30_000
                FailureType.USER_DAMAGE -> 70_000
            }
        }
    }
}
