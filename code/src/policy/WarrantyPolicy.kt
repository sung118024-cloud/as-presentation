import java.time.LocalDate

// [책임] "이 고장은 무상인가?" 라는 질문의 약속(인터페이스).
// [담당] 공통
// [협력] AsService 는 이 인터페이스만 알고, 실제 규칙이 어떤 클래스인지는 모른다.
//
// 다형성(OOD-03) / OCP / DIP:
//   보증 정책이 바뀌면 이 인터페이스를 구현한 새 클래스를 만들고
//   Main 에서 갈아 끼우면 된다. AsService 코드는 고치지 않는다.

interface WarrantyPolicy {
    fun isFree(product: Product, receiptDate: LocalDate, failure: FailureType): Boolean
}
