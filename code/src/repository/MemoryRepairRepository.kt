// [책임] RepairRepository 를 Map(메모리)으로 구현한다. 프로그램을 끄면 데이터는 사라진다.
// [담당] 최재웅
// [협력] RepairRepository 를 구현한다.
//
// Map 의 key 는 각 객체의 id 이다.  예) customers["C1"] = Customer(...)

class MemoryRepairRepository : RepairRepository {
    private val customers = mutableMapOf<String, Customer>()
    private val products = mutableMapOf<String, Product>()
    private val requests = mutableMapOf<Int, RepairRequest>()

    override fun saveCustomer(customer: Customer) {
        customers[customer.id] = customer
    }

    override fun findCustomer(id: String): Customer? {
        return customers[id]
    }

    override fun findAllCustomers(): List<Customer> {
        return customers.values.toList()
    }

    override fun saveProduct(product: Product) {
        products[product.id] = product
    }

    override fun findProduct(id: String): Product? {
        return products[id]
    }

    override fun findAllProducts(): List<Product> {
        return products.values.toList()
    }

    override fun findProductsByCustomer(customerId: String): List<Product> {
        return products.values.filter { it.customerId == customerId }
    }

    // 접수번호는 1, 2, 3 ... 순서로 부여한다 (FR-02)
    // "저장된 건수 + 1" 이라서, 접수가 거부되어 저장되지 않으면 번호도 건너뛰지 않는다.
    // (수리요청은 삭제하지 않고 취소 상태로만 남기므로 번호가 겹치지 않는다.)
    override fun nextRequestId(): Int {
        return requests.size + 1
    }

    override fun saveRequest(request: RepairRequest) {
        requests[request.id] = request
    }

    override fun findRequest(id: Int): RepairRequest? {
        return requests[id]
    }

    override fun findRequestsByCustomer(customerId: String): List<RepairRequest> {
        return requests.values.filter { it.customerId == customerId }
    }

    override fun findRequestsByStatus(status: RepairStatus): List<RepairRequest> {
        return requests.values.filter { it.status == status }
    }
}
