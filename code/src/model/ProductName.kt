// [책임] 등록할 수 있는 제품명 목록. 제품명마다 제품 유형이 정해져 있어, 이름과 유형이 어긋나게 저장될 수 없다.
// [담당] 최재웅 (개인 기능: 고객·제품 관리)
// [협력] Product 가 name.type 으로 자기 유형을 정한다. 콘솔은 이 목록에서 제품명을 고르게 한다.

enum class ProductName(val label: String, val type: ProductType) {
    SMARTPHONE("스마트폰", ProductType.DIGITAL),
    TABLET("태블릿", ProductType.DIGITAL),
    ELECTRIC_KETTLE("전기포트", ProductType.SMALL_APPLIANCE)
}
