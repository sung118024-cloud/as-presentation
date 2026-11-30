// [책임] 수리 상태 목록과 "어떤 상태에서 어떤 상태로 갈 수 있는지" 규칙(안내서 5-3)을 한 곳에 모아 둔다.
// [담당] 전성환 (개인 기능: 수리 상태 관리)
// [협력] RepairRequest.changeStatus() 가 상태를 바꾸기 전에 canChangeTo() 로 물어본다.
//
// 허용 흐름:  접수 → 판정완료 → 수리중 → 완료
// 취소:       접수, 판정완료 에서만 가능
// 완료·취소:  종료 상태라 더 이상 바꿀 수 없음

enum class RepairStatus(val label: String) {
    RECEIVED("접수"),
    JUDGED("판정완료"),
    REPAIRING("수리중"),
    COMPLETED("완료"),
    CANCELED("취소");

    fun canChangeTo(next: RepairStatus): Boolean {
        return when (this) {
            RECEIVED -> next == JUDGED || next == CANCELED
            JUDGED -> next == REPAIRING || next == CANCELED
            REPAIRING -> next == COMPLETED
            COMPLETED -> false
            CANCELED -> false
        }
    }
}
