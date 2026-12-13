import java.time.LocalDate

// [책임] 안내서 9절 공통 테스트(TC-01~06)와 팀 추가 테스트(AT-01~07)를 자동으로 실행한다.
// 실행: java -cp build/as.jar TestRunner

object TestRunner {
    private var passed = 0
    private var failed = 0

    @JvmStatic
    fun main(args: Array<String>) {
        println("=== 공통 테스트 ===")
        judgeCase("TC-01", ProductName.SMARTPHONE, "2026-01-15", "2026-11-08", FailureType.POWER, true, 0)
        judgeCase("TC-02", ProductName.SMARTPHONE, "2025-01-15", "2026-11-08", FailureType.POWER, false, 70_000)
        judgeCase("TC-03", ProductName.ELECTRIC_KETTLE, "2026-01-15", "2026-11-08", FailureType.USER_DAMAGE, false, 80_000)
        judgeCase("TC-04", ProductName.SMARTPHONE, "2026-01-15", "2027-01-15", FailureType.MALFUNCTION, true, 0)

        // TC-05: 수리중 상태에서 취소 → 변경 거부
        run {
            val s = newService()
            val id = s.receive("P1", FailureType.POWER, LocalDate.parse("2026-11-08")).id
            s.judge(id)
            s.startRepair(id)
            val rejected = throwsError { s.cancel(id) }
            check("TC-05 수리중에서 취소 거부", rejected && s.getRequest(id).status == RepairStatus.REPAIRING)
        }

        // TC-06: 구매일보다 이른 접수일 → 입력 거부
        run {
            val s = newService()
            val rejected = throwsError { s.receive("P1", FailureType.POWER, LocalDate.parse("2025-12-31")) }
            check("TC-06 구매일 이전 접수 거부", rejected)
        }

        println("=== 팀 추가 테스트 ===")
        // AT-01 (정상): 판정완료 상태에서 취소 성공
        run {
            val s = newService()
            val id = s.receive("P1", FailureType.POWER, LocalDate.parse("2026-11-08")).id
            s.judge(id)
            s.cancel(id)
            check("AT-01 판정완료에서 취소 성공", s.getRequest(id).status == RepairStatus.CANCELED)
        }

        // AT-02 (정상): 접수 → 판정완료 → 수리중 → 완료 전체 흐름
        run {
            val s = newService()
            val id = s.receive("P1", FailureType.MALFUNCTION, LocalDate.parse("2026-11-08")).id
            s.judge(id)
            s.startRepair(id)
            s.complete(id)
            check("AT-02 완료까지 정상 전이", s.getRequest(id).status == RepairStatus.COMPLETED)
        }

        // AT-03 (예외): 없는 접수번호 조회·변경
        run {
            val s = newService()
            check("AT-03 없는 접수번호 거부", throwsError { s.getRequest(999) } && throwsError { s.cancel(999) })
        }

        // AT-04 (예외): 완료 상태에서 다른 상태로 변경 거부
        run {
            val s = newService()
            val id = s.receive("P1", FailureType.POWER, LocalDate.parse("2026-11-08")).id
            s.judge(id)
            s.startRepair(id)
            s.complete(id)
            check("AT-04 완료 후 변경 거부", throwsError { s.cancel(id) } && throwsError { s.startRepair(id) })
        }

        // AT-05 (예외): 구매일이 오늘보다 미래인 제품 등록 거부 (시나리오 3b)
        run {
            val s = newService()
            val future = LocalDate.now().plusDays(1)
            check("AT-05 미래 구매일 거부", throwsError { s.registerProduct("C1", ProductName.SMARTPHONE, future, 12) })
        }

        // AT-06 (예외): 이름이나 전화번호가 비어 있는 고객 등록 거부
        run {
            val s = newService()
            check("AT-06 빈 이름·전화번호 거부", throwsError { s.registerCustomer(" ", "010-1") } && throwsError { s.registerCustomer("홍길동", "") })
        }

        // AT-07 (정상): 고객별 이력은 제품의 고객 ID 로 찾는다 (다른 고객의 요청은 섞이지 않음)
        run {
            val s = newService()
            val other = s.registerCustomer("다른고객", "010-9999-9999")
            val p2 = s.registerProduct(other.id, ProductName.ELECTRIC_KETTLE, LocalDate.parse("2026-01-15"), 12)
            s.receive("P1", FailureType.POWER, LocalDate.parse("2026-11-08"))
            s.receive(p2.id, FailureType.POWER, LocalDate.parse("2026-11-08"))
            val mine = s.historyByCustomer("C1")
            check("AT-07 고객별 이력 분리", mine.size == 1 && mine[0].product.id == "P1")
        }

        println("결과: 통과 $passed / 실패 $failed")
        if (failed > 0) System.exit(1)
    }

    // 제품 하나("P1", 구매일 2026-01-15)가 등록된 새 서비스
    private fun newService(name: ProductName = ProductName.SMARTPHONE, purchase: String = "2026-01-15"): AsService {
        val s = AsService(MemoryRepairRepository(), StandardWarrantyPolicy(), StandardCostPolicy())
        // 자동 부여 ID: 고객 C1, 제품 P1
        val c = s.registerCustomer("테스트", "010-0000-0000")
        s.registerProduct(c.id, name, LocalDate.parse(purchase), 12)
        return s
    }

    private fun judgeCase(
        caseName: String, product: ProductName, purchase: String, receipt: String,
        failure: FailureType, expectFree: Boolean, expectCost: Int
    ) {
        val s = newService(product, purchase)
        val id = s.receive("P1", failure, LocalDate.parse(receipt)).id
        val r = s.judge(id)
        val freeText = if (r.isFree == true) "무상" else "유상"
        check("$caseName ${product.label}(${product.type.label})/$purchase/$receipt/${failure.label} → $freeText ${r.cost}원",
            r.isFree == expectFree && r.cost == expectCost)
    }

    private fun throwsError(action: () -> Unit): Boolean {
        return try {
            action()
            false
        } catch (e: IllegalArgumentException) {
            true
        } catch (e: IllegalStateException) {
            true
        }
    }

    private fun check(name: String, ok: Boolean) {
        if (ok) passed++ else failed++
        println((if (ok) "[통과] " else "[실패] ") + name)
    }
}
