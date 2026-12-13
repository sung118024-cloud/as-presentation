// [책임] 제품 유형 목록. 수리비 표에서 "어느 열을 볼지" 정하는 기준이다. (안내서 5-2: 디지털 기기 / 소형 가전)
// [담당] 공통
// [협력] ProductName 이 유형을 정하고, StandardCostPolicy 가 읽는다.

enum class ProductType(val label: String) {
    DIGITAL("디지털 기기"),
    SMALL_APPLIANCE("소형 가전")
}
