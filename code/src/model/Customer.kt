// [책임] 고객 한 명의 정보를 담는다.
// [담당] 최재웅 (개인 기능: 고객·제품 관리)
// [협력] RepairRepository 에 저장되고, Product·RepairRequest 가 customerId 로 가리킨다.

data class Customer(
    val id: String,
    val name: String,
    val phone: String
)
