import java.time.LocalDate

// [책임] 고객이 구매한 제품 한 개의 정보(유형, 구매일, 보증기간)를 담는다.
// [담당] 최재웅 (개인 기능: 고객·제품 관리)
// [협력] WarrantyPolicy 가 purchaseDate·warrantyMonths 로 보증 만료일을 계산한다.
//
// warrantyMonths: 보증 정보(FR-01). 일반 보증은 12개월.
//   보증 유형이 늘어나도(예: 연장 보증 24개월) 이 값만 다르게 넣으면 된다.

data class Product(
    val id: String,
    val customerId: String,
    val name: ProductName,
    val purchaseDate: LocalDate,
    val warrantyMonths: Int = 12
) {
    val type = name.type
    init {

        // 잘못된 값으로는 객체가 아예 만들어지지 않게 막는다.
        checkPurchaseDate(purchaseDate)
        checkWarrantyMonths(warrantyMonths)
    }

    // companion object = 객체 없이 Product.checkPurchaseDate(...) 로 부를 수 있는 함수 (Java 의 static).
    // 화면(Main)도 이 함수를 불러서 "구매일만 다시 입력" 을 할 수 있다. 규칙은 여기 한 곳에만 있다.
    companion object {
        // 시나리오 3b: 구매일은 미래일 수 없다.
        fun checkPurchaseDate(purchaseDate: LocalDate) {
            if (purchaseDate.isAfter(LocalDate.now())) {
                throw IllegalArgumentException("구매일(${purchaseDate})이 오늘보다 미래입니다.")
            }
        }

        fun checkWarrantyMonths(warrantyMonths: Int) {
            if (warrantyMonths <= 0) {
                throw IllegalArgumentException("보증기간은 1개월 이상이어야 합니다.")
            }
        }
    }
}
