import java.time.LocalDate
import java.time.format.DateTimeParseException

// [책임] 콘솔 화면. 메뉴를 보여주고, 입력을 받아 AsService 에 넘기고, 결과를 출력한다.
//         업무 규칙(무상 판정, 수리비, 상태 규칙)은 여기에 하나도 없다.
// [담당] 공통
// [협력] AsService 만 호출한다. "지금 가능한 작업" 표시는 RepairStatus.canChangeTo() 에 물어본다.
//
// 프로그램 조립: 어떤 저장소·정책을 쓸지 여기(main)에서 정해 AsService 에 넣어 준다.
//   14주차에 정책이 바뀌면 → 새 정책 클래스를 만들고 아래 한 줄만 바꾼다.

fun main() {
    val service = AsService(
        MemoryRepairRepository(),
        StandardWarrantyPolicy(),
        StandardCostPolicy()
    )
    loadSampleData(service)
    ConsoleUI(service).run()
}

// 시연용 가상 데이터 (실제 개인정보 아님). ID 는 자동으로 C1, C2 / P1, P2, P3 가 된다.
fun loadSampleData(service: AsService) {
    val c1 = service.registerCustomer("김한성", "010-1111-2222")
    val c2 = service.registerCustomer("이객체", "010-3333-4444")
    service.registerProduct(c1.id, "노트북", ProductType.DIGITAL, LocalDate.parse("2026-01-15"), 12)
    service.registerProduct(c1.id, "태블릿", ProductType.DIGITAL, LocalDate.parse("2025-01-15"), 12)
    service.registerProduct(c2.id, "전기포트", ProductType.SMALL_APPLIANCE, LocalDate.parse("2026-01-15"), 12)
}

class ConsoleUI(private val service: AsService) {

    fun run() {
        println("=== A/S 관리 시스템 ===  (시연용 고객 2명, 제품 3개가 미리 등록되어 있습니다)")
        while (true) {
            println()
            println("1. 고객 등록   2. 제품 등록   3. A/S 접수")
            println("4. 수리 진행 (판정·수리·완료·취소)")
            println("5. 이력 조회   6. 고객·제품 목록   0. 종료")
            val choice = readText("메뉴 선택")
            if (choice == "0") {
                println("프로그램을 종료합니다.")
                return
            }
            // 어떤 메뉴에서든 규칙 위반 예외가 나면 여기서 잡아 안내만 하고 메뉴로 돌아간다.
            try {
                when (choice) {
                    "1" -> registerCustomer()
                    "2" -> registerProduct()
                    "3" -> receive()
                    "4" -> progress()
                    "5" -> history()
                    "6" -> showCustomers()
                    else -> println("없는 메뉴입니다.")
                }
            } catch (e: IllegalArgumentException) {
                println("[입력 오류] ${e.message}")
            } catch (e: IllegalStateException) {
                println("[변경 거부] ${e.message}")
            }
        }
    }

    // ───────── 1. 고객 등록 (FR-01) ─────────
    private fun registerCustomer() {
        val c = service.registerCustomer(readText("이름"), readText("전화번호"))
        println("고객 등록 완료 → 고객 ID: ${c.id} (${c.name})")
    }

    // ───────── 2. 제품 등록 (FR-01) : 고객을 목록에서 먼저 고른다 ─────────
    private fun registerProduct() {
        val p = inputNewProduct(selectCustomer())
        println("제품 등록 완료: ${p.name} (${p.type.label}, 구매 ${p.purchaseDate}, 보증 ${p.warrantyMonths}개월)")
    }

    // ───────── 3. A/S 접수 (FR-02) ─────────
    // 유스케이스 기본 흐름:
    //   고객 선택 → 제품(등록된 제품 고르기 또는 새로 입력: 종류 → 구매일) → 고장 사유 → 접수일
    //   → 접수번호 발급, '접수' 상태 등록 → 접수 내용 출력 → 수리비 계산(보증 판정) 단계로
    // 예외 흐름: 잘못 입력한 칸만 다시 묻는다 (3a~3d)
    private fun receive() {
        println("── A/S 접수 ──  잘못 입력하면 그 항목만 다시 입력받습니다.")
        val customer = selectCustomer()
        val product = selectOrCreateProduct(customer)
        val failure = chooseFrom("고장 사유", FailureType.values().toList()) { it.label }   // 3c
        val receiptDate = readDate("접수일") { RepairRequest.checkReceiptDate(product.purchaseDate, it) }   // 3d
        val r = service.receive(product.id, failure, receiptDate)
        println("접수 완료 → 접수번호 ${r.id}")
        printRequest(r)
        if (readYesNo("수리비 계산(보증 판정) 단계로 바로 진행할까요?")) {
            printRequest(service.judge(r.id))
        } else {
            println("나중에 4. 수리 진행 에서 판정할 수 있습니다.")
        }
    }

    // 등록된 제품이 있으면 고르거나 새로 입력, 없으면 바로 새로 입력
    private fun selectOrCreateProduct(customer: Customer): Product {
        val products = service.getProductsOf(customer.id)
        if (products.isNotEmpty()) {
            println("  1. 등록된 제품에서 선택   2. 새 제품 입력")
            if (readText("제품") == "1") {
                return selectProduct(customer)   // 3a: 목록 밖 번호면 다시 입력
            }
        }
        return inputNewProduct(customer)
    }

    // 새 제품 입력: 제품 종류 → 제품명 → 구매일 → 보증기간
    private fun inputNewProduct(customer: Customer): Product {
        val type = chooseFrom("제품 종류", ProductType.values().toList()) { it.label }   // 3a
        val name = readText("제품명")
        val purchaseDate = readDate("구매일") { Product.checkPurchaseDate(it) }   // 3b
        val months = readWarrantyMonths()
        val p = service.registerProduct(customer.id, name, type, purchaseDate, months)
        println("제품 등록 → 제품 ID: ${p.id}")
        return p
    }

    // ───────── 4. 수리 진행 (FR-03~05) : 접수번호를 한 번만 입력하고 단계를 이어서 진행 ─────────
    // 모든 작업을 보여주되, 지금 가능한 작업에 표시한다.
    // 불가능한 작업을 골라도 막히는 것(예: 수리중 취소 → 변경 거부)을 시연할 수 있게 일부러 숨기지 않는다.
    private fun progress() {
        val id = readInt("접수번호")
        var r = service.getRequest(id)
        while (true) {
            println()
            printRequest(r)
            println("  1. 보증 판정${mark(r, RepairStatus.JUDGED)}")
            println("  2. 수리 시작${mark(r, RepairStatus.REPAIRING)}")
            println("  3. 수리 완료${mark(r, RepairStatus.COMPLETED)}")
            println("  4. 수리 취소${mark(r, RepairStatus.CANCELED)}")
            println("  0. 메뉴로 돌아가기")
            val action = readText("작업 선택")
            try {
                when (action) {
                    "1" -> r = service.judge(id)
                    "2" -> r = service.startRepair(id)
                    "3" -> r = service.complete(id)
                    "4" -> r = service.cancel(id)
                    "0" -> return
                    else -> println("없는 작업입니다.")
                }
            } catch (e: IllegalStateException) {
                println("[변경 거부] ${e.message}")
            }
        }
    }

    // 규칙은 RepairStatus 에 있으므로 화면은 물어보기만 한다.
    private fun mark(r: RepairRequest, target: RepairStatus): String {
        return if (r.status.canChangeTo(target)) "   ← 지금 가능" else ""
    }

    // ───────── 5. 이력 조회 (FR-06) ─────────
    private fun history() {
        println("  1. 고객별   2. 상태별   3. 접수번호로")
        when (readText("조회 방법")) {
            "1" -> printList(service.historyByCustomer(selectCustomer().id))
            "2" -> printList(service.historyByStatus(chooseFrom("수리 상태", RepairStatus.values().toList()) { it.label }))
            "3" -> printRequest(service.getRequest(readInt("접수번호")))
            else -> println("없는 조회 방법입니다.")
        }
    }

    // ───────── 6. 고객·제품 목록 (FR-01) ─────────
    private fun showCustomers() {
        for (c in service.getAllCustomers()) {
            println("- ${c.id} ${c.name} ${maskPhone(c.phone)}")
            for (p in service.getProductsOf(c.id)) {
                println("    · ${p.id} ${p.name} / ${p.type.label} / 구매 ${p.purchaseDate} / 보증 ${p.warrantyMonths}개월")
            }
        }
    }

    // ───────── 목록에서 고르기 ─────────

    private fun selectCustomer(): Customer {
        val customers = service.getAllCustomers()
        require(customers.isNotEmpty()) { "등록된 고객이 없습니다. 먼저 1. 고객 등록 을 하세요." }
        return chooseFrom("고객", customers) { "${it.id} ${it.name} (${maskPhone(it.phone)})" }
    }

    private fun selectProduct(customer: Customer): Product {
        val products = service.getProductsOf(customer.id)
        require(products.isNotEmpty()) { "${customer.name} 고객의 제품이 없습니다. 먼저 2. 제품 등록 을 하세요." }
        return chooseFrom("제품", products) { "${it.id} ${it.name} (${it.type.label}, 구매 ${it.purchaseDate})" }
    }

    // ───────── 출력 ─────────

    private fun printRequest(r: RepairRequest) {
        val judgement = if (r.isFree == null) {
            "미판정"
        } else if (r.isFree == true) {
            "무상 / ${won(r.cost)}"
        } else {
            "유상 / ${won(r.cost)}"
        }
        println("[${r.id}] ${r.product.name}(${r.product.type.label}) / ${r.failure.label} / 접수 ${r.receiptDate} / 상태: ${r.status.label} / $judgement")
    }

    private fun printList(list: List<RepairRequest>) {
        if (list.isEmpty()) {
            println("조회 결과가 없습니다.")
            return
        }
        for (r in list) {
            printRequest(r)
        }
    }

    // 화면에는 전화번호 뒷자리 4개만 보여준다.  010-1111-2222 → ***-2222
    private fun maskPhone(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        if (digits.length < 4) return "***"
        return "***-" + digits.takeLast(4)
    }

    // 70000 → "70,000원"
    private fun won(amount: Int?): String {
        return String.format("%,d원", amount)
    }

    // ───────── 입력 도우미 (잘못 입력하면 다시 묻는다) ─────────

    private fun readLineOrQuit(label: String): String {
        print("$label: ")
        val line = readlnOrNull() ?: throw IllegalArgumentException("입력이 없습니다.")
        return line.trim()
    }

    private fun readText(label: String): String {
        while (true) {
            val text = readLineOrQuit(label)
            if (text.isNotEmpty()) return text
            println("비워 둘 수 없습니다.")
        }
    }

    private fun readInt(label: String): Int {
        while (true) {
            val number = readText(label).toIntOrNull()
            if (number != null) return number
            println("숫자로 입력하세요.")
        }
    }

    private fun readIntOrDefault(label: String, default: Int): Int {
        while (true) {
            val text = readLineOrQuit(label)
            if (text.isEmpty()) return default
            val number = text.toIntOrNull()
            if (number != null) return number
            println("숫자로 입력하세요.")
        }
    }

    // 보증기간: 엔터면 12, 0 이하면 Product 의 규칙 함수가 거부 → 이 항목만 다시 묻는다.
    private fun readWarrantyMonths(): Int {
        while (true) {
            val months = readIntOrDefault("보증기간(개월) [엔터 = 일반 보증 12]", 12)
            try {
                Product.checkWarrantyMonths(months)
                return months
            } catch (e: IllegalArgumentException) {
                println("[입력 오류] ${e.message} 다시 입력하세요.")
            }
        }
    }

    private fun readYesNo(label: String): Boolean {
        while (true) {
            val text = readText("$label (y/n)").lowercase()
            if (text == "y") return true
            if (text == "n") return false
            println("y 또는 n 으로 입력하세요.")
        }
    }

    // 날짜를 읽고, 형식이 틀리거나 check(모델의 규칙 함수)가 거부하면 이 항목만 다시 묻는다.
    private fun readDate(label: String, check: (LocalDate) -> Unit = {}): LocalDate {
        while (true) {
            try {
                val date = LocalDate.parse(readText("$label(YYYY-MM-DD)"))
                check(date)
                return date
            } catch (e: DateTimeParseException) {
                println("날짜 형식이 잘못되었습니다. 예) 2026-11-08")
            } catch (e: IllegalArgumentException) {
                println("[입력 오류] ${e.message} 다시 입력하세요.")
            }
        }
    }

    // 목록을 번호로 보여주고 하나를 고르게 한다.
    private fun <T> chooseFrom(title: String, items: List<T>, labelOf: (T) -> String): T {
        for (i in items.indices) {
            println("  ${i + 1}. ${labelOf(items[i])}")
        }
        while (true) {
            val n = readInt("$title 번호")
            if (n in 1..items.size) return items[n - 1]
            println("1~${items.size} 사이로 고르세요.")
        }
    }
}
