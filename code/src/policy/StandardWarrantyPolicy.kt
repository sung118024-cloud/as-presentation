import java.time.LocalDate

// [책임] 안내서 5-1 의 일반 보증 규칙을 구현한다.
// [담당] 공통
// [협력] WarrantyPolicy 를 구현한다. Product 의 구매일·보증기간을 읽는다.
//
// 규칙:
//   1) 사용자 과실 파손은 보증기간 안이어도 유상
//   2) 보증 만료일 = 구매일 + 보증기간(개월). 만료일 "당일까지" 무상 (TC-04)
//   3) 만료일이 지나면 유상

class StandardWarrantyPolicy : WarrantyPolicy {
    override fun isFree(product: Product, receiptDate: LocalDate, failure: FailureType): Boolean {
        if (failure == FailureType.USER_DAMAGE) {
            return false
        }
        val expiryDate = product.purchaseDate.plusMonths(product.warrantyMonths.toLong())
        // "만료일 이후가 아니면" = 만료일 당일 포함
        return !receiptDate.isAfter(expiryDate)
    }
}
