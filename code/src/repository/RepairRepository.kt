// [책임] 고객·제품·수리요청을 "어디에 어떻게 저장하는지" 감추는 약속(인터페이스).
// [담당] 최재웅 (개인 기능: 고객·제품 관리 + 이력 조회)
// [협력] AsService 는 이 인터페이스만 사용한다.
//
// DIP: 지금은 메모리(Map)에 저장하지만, 나중에 CSV 파일 저장으로 바꿔도
//      이 인터페이스를 구현한 새 클래스만 만들면 AsService 는 그대로다.

interface RepairRepository {
    fun nextCustomerId(): String
    fun saveCustomer(customer: Customer)
    fun findCustomer(id: String): Customer?
    fun findAllCustomers(): List<Customer>

    fun nextProductId(): String
    fun saveProduct(product: Product)
    fun findProduct(id: String): Product?
    fun findProductsByCustomer(customerId: String): List<Product>

    fun nextRequestId(): Int
    fun saveRequest(request: RepairRequest)
    fun findRequest(id: Int): RepairRequest?
    fun findRequestsByCustomer(customerId: String): List<RepairRequest>
    fun findRequestsByStatus(status: RepairStatus): List<RepairRequest>
}
