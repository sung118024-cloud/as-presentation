// [책임] RepairRepository 를 Map(메모리)으로 구현한다. 프로그램을 끄면 데이터는 사라진다.
// [담당] 최재웅
// [협력] RepairRepository 를 구현한다.
//
// Map 의 key 는 각 객체의 id 이다.  예) customers["C1"] = Customer(...)

class MemoryRepairRepository : RepairRepository {
    private val customers = mutableMapOf<String, Customer>()
    private val products = mutableMapOf<String, Product>()
    private val requests = mutableMapOf<Int, RepairRequest>()

    override fun nextCustomerId(): String {
        return "C${customers.size + 1}"
    }

    override fun saveCustomer(customer: Customer) {
        customers[customer.id] = customer
    }

    override fun findCustomer(id: String): Customer? {
        return customers[id]
    }

    override fun findAllCustomers(): List<Customer> {
        return customers.values.toList()
    }


    override fun nextProductId(): String {
        return "P${products.size + 1}"
    }

    override fun saveProduct(product: Product) {
        products[product.id] = product
    }

    override fun findProduct(id: String): Product? {
        return products[id]
    }

    override fun findProductsByCustomer(customerId: String): List<Product> {
        return products.values.filter { it.customerId == customerId }
    }


    override fun nextRequestId(): Int {
        return requests.size + 1
    }

    override fun saveRequest(request: RepairRequest) {
        requests[request.id] = request
    }

    override fun findRequest(id: Int): RepairRequest? {
        return requests[id]
    }

    override fun findRequestsByStatus(status: RepairStatus): List<RepairRequest> {
        return requests.values.filter { it.status == status }
    }

    override fun findRequestsByCustomer(customerId: String): List<RepairRequest> {
        return requests.values.filter { it.product.customerId == customerId }
    }

}
