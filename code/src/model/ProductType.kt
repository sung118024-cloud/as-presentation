// [책임] 제품 유형 목록. 수리비 표에서 "어느 열을 볼지" 정하는 기준이다.
// [담당] 공통
// [협력] Product 가 가지고 있고, StandardCostPolicy 가 읽는다.

enum class ProductType(val label: String) {
    DIGITAL("디지털 기기"),
    SMALL_APPLIANCE("소형 가전")
}
