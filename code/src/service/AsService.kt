import java.time.LocalDate

// [책임] 업무 흐름을 순서대로 진행시키는 "조정자". 규칙을 직접 계산하지 않고 담당 객체에게 맡긴다.
//         - 보증 판정  → warrantyPolicy
//         - 수리비     → costPolicy
//         - 상태 규칙  → RepairRequest / RepairStatus
//         - 저장·검색  → repository
// [담당] 섹션별로 표시 (공통 / 전성환 / 최재웅)
// [협력] 생성자에서 인터페이스 3개를 받는다(의존성 주입). 어떤 구현체를 넣을지는 Main 이 정한다.
//
// 화면 출력(println)은 하나도 없다. 출력은 Main(ConsoleUI) 만 한다. (안내서 5절 "UI와 규칙 분리")
// 잘못된 요청은 예외로 알린다:
//   IllegalArgumentException = 입력이 잘못됨 (없는 번호, 날짜 오류)
//   IllegalStateException    = 지금 상태에서 할 수 없는 일

class AsService(
    private val repository: RepairRepository,
    private val warrantyPolicy: WarrantyPolicy,
    private val costPolicy: CostPolicy
) {

    // ───────── 최재웅: 고객·제품 관리 (FR-01) ─────────
    // 고객 ID 는 시스템이 C1, C2, ... 순서로 부여한다.
    fun registerCustomer(name: String, phone: String): Customer {
        val customer = Customer(repository.nextCustomerId(), name, phone)
        repository.saveCustomer(customer)
        return customer
    }

    // 제품 ID 는 시스템이 P1, P2, ... 순서로 부여한다.
    fun registerProduct(
        customerId: String, name: ProductName,
        purchaseDate: LocalDate, warrantyMonths: Int
    ): Product {
        getCustomer(customerId)
        val product = Product(repository.nextProductId(), customerId, name, purchaseDate, warrantyMonths)
        repository.saveProduct(product)
        return product
    }

    fun getCustomer(id: String): Customer {
        val customer = repository.findCustomer(id)
        if (customer == null) { throw IllegalArgumentException("존재하지 않는 고객ID 입니다.") }
        return customer
    }

    fun getAllCustomers(): List<Customer> {
        return repository.findAllCustomers()
    }

    fun getProductsOf(customerId: String): List<Product> {
        getCustomer(customerId)
        return repository.findProductsByCustomer(customerId)
    }

    // ───────── 공통: A/S 접수 → 보증 판정 → 수리비 (FR-02, 03, 04) ─────────

    // 접수: "접수" 상태로 등록만 한다. 판정은 judge() 에서 따로 한다.
    fun receive(productId: String, failure: FailureType,
                receiptDate: LocalDate): RepairRequest {
        val product = repository.findProduct(productId)
        if (product == null) { throw IllegalArgumentException("존재하지 않는 제품ID 입니다.") }
        val request = RepairRequest(repository.nextRequestId(), product, failure, receiptDate)
        repository.saveRequest(request)
        return request

    }

    // 판정: 정책 객체 두 개에게 물어보고, 결과를 요청 객체에 기록한다.
    fun judge(requestId: Int): RepairRequest {
        val request = getRequest(requestId)
        val free = warrantyPolicy.isFree(request.product, request.receiptDate, request.failure)
        val cost = costPolicy.calculate(request.product.type, request.failure, free)
        request.recordJudgement(free, cost)   // 상태: 접수 → 판정완료
        return request
    }

    // ───────── 전성환: 수리 상태 관리 (FR-05) ─────────
    // 세 메서드 모두 "규칙 검사"는 RepairRequest.changeStatus() 가 한다.

    fun startRepair(requestId: Int): RepairRequest {
        val request = getRequest(requestId)
        request.changeStatus(RepairStatus.REPAIRING)
        return request
    }

    fun complete(requestId: Int): RepairRequest {
        val request = getRequest(requestId)
        request.changeStatus(RepairStatus.COMPLETED)
        return request
    }

    fun cancel(requestId: Int): RepairRequest {
        val request = getRequest(requestId)
        request.changeStatus(RepairStatus.CANCELED)
        return request
    }

    // ───────── 최재웅: 수리 이력 조회 (FR-06) ─────────

    fun getRequest(requestId: Int): RepairRequest {
        val request = repository.findRequest(requestId)
        if (request == null) { throw IllegalArgumentException("존재하지 않는 접수번호입니다.") }
        return request
    }

    fun historyByCustomer(customerId: String): List<RepairRequest> {
        getCustomer(customerId)
        return repository.findRequestsByCustomer(customerId)
    }

    fun historyByStatus(status: RepairStatus): List<RepairRequest> {
        return repository.findRequestsByStatus(status)
    }
}
