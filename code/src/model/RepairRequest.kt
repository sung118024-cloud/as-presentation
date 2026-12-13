import java.time.LocalDate

// [책임] 수리 요청 한 건. 자기 상태(status)와 판정 결과(isFree, cost)를 스스로 지킨다.
// [담당] 공통(접수) + 전성환(상태 변경)
// [협력] 상태를 바꿀 수 있는지는 RepairStatus.canChangeTo() 에 물어본다.
//        고객 ID 는 따로 들고 있지 않고 product.customerId 로 읽는다. (같은 값을 두 곳에 두지 않는다)
//
// 캡슐화(OOD-02):
//   status, isFree, cost 는 "private set" 이라 밖에서 직접 바꿀 수 없다.
//   바꾸려면 반드시 changeStatus() / recordJudgement() 를 거쳐야 하고,
//   이 메서드들이 규칙을 먼저 검사한다.

class RepairRequest(
    val id: Int,
    val product: Product,
    val failure: FailureType,
    val receiptDate: LocalDate
) {
    var status: RepairStatus = RepairStatus.RECEIVED
        private set

    var isFree: Boolean? = null   // 판정 전에는 null
        private set

    var cost: Int? = null         // 판정 전에는 null
        private set

    init {
        checkReceiptDate(product.purchaseDate, receiptDate)
    }

    // 화면(Main)도 이 함수를 불러서 "접수일만 다시 입력" 을 할 수 있다. 규칙은 여기 한 곳에만 있다.
    companion object {
        // 안내서 5-1 / 시나리오 3d: 접수일은 구매일보다 빠를 수 없다 (TC-06)
        fun checkReceiptDate(purchaseDate: LocalDate, receiptDate: LocalDate) {
            if (receiptDate.isBefore(purchaseDate)) {
                throw IllegalArgumentException("접수일(${receiptDate})이 구매일(${purchaseDate})보다 빠릅니다.")
            }
        }
    }

    // 상태를 바꾸는 유일한 통로. 규칙에 어긋나면 예외를 던지고 상태는 그대로 둔다.
    fun changeStatus(next: RepairStatus) {
        if (!status.canChangeTo(next)) {
            throw IllegalStateException("'${status.label}' 상태에서 '${next.label}'(으)로 바꿀 수 없습니다.")
        }
        status = next
    }

    // 보증 판정 결과를 기록하면서 상태를 "판정완료"로 바꾼다.
    // changeStatus 가 먼저 검사하므로, 이미 판정된 요청은 다시 판정되지 않는다.
    fun recordJudgement(free: Boolean, cost: Int) {
        changeStatus(RepairStatus.JUDGED)
        this.isFree = free
        this.cost = cost
    }
}
