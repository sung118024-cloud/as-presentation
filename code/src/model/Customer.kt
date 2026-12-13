// [책임] 고객 한 명의 정보를 담는다.
// [담당] 최재웅 (개인 기능: 고객·제품 관리)
// [협력] RepairRepository에 저장되며,
// Product가 customerId를 통해 고객을 참조한다.
// RepairRequest는 Product를 통해 고객을 간접 참조한다.

data class Customer(
    val id: String,
    val name: String,
    val phone: String
) {
    init {
        checkName(name)
        checkPhone(phone)
    }

    companion object {
        fun checkName(name: String) {
            if (name.isBlank()) { throw IllegalArgumentException("고객 이름은 비어 있을 수 없습니다.") }
        }

        fun checkPhone(phone: String) {
            if (phone.isBlank()) { throw IllegalArgumentException("전화번호는 비어 있을 수 없습니다.") }
        }
    }
}
