// [책임] 고장 유형 목록. 무상/유상 판정과 수리비 표의 "어느 행을 볼지" 정하는 기준이다.
// [담당] 공통
// [협력] RepairRequest 가 가지고 있고, WarrantyPolicy·CostPolicy 가 읽는다.

enum class FailureType(val label: String) {
    POWER("전원 고장"),
    MALFUNCTION("작동 불량"),
    USER_DAMAGE("사용자 과실 파손")
}
