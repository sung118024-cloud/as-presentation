# A/S 관리 시스템 (Kotlin 콘솔)

팀: 전성환(2191310), 최재웅(2493096)

## 실행 방법 (셋 중 편한 것 하나)


```

Windows 명령 프롬프트에서 한글이 깨지면, 먼저 아래 명령을 실행한 뒤 다시 실행합니다.
```
chcp 65001
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstdin.encoding=UTF-8 -jar as.jar
```

## 테스트 실행
```
java -cp as.jar TestRunner
```
공통 테스트 TC-01~06과 팀 추가 테스트 AT-01~05, 총 11개가 실행됩니다.

## 사용법
시작하면 시연용 고객 2명(김한성, 이객체)과 제품 3개가 미리 등록되어 있습니다.

기본 흐름: `3. A/S 접수` → (바로 판정 y) → `4. 수리 진행` → 수리 시작 → 수리 완료

## 폴더 구조
| 폴더 | 내용 |
|---|---|
| `src/model` | 고객, 제품, 수리 요청, 상태·유형 enum |
| `src/policy` | 보증 판정·수리비 정책 (인터페이스 + 구현) |
| `src/repository` | 저장소 인터페이스 + Map 구현 |
| `src/service` | 업무 흐름 조정 (`AsService`) |
| `src/Main.kt` | 콘솔 메뉴 |
| `src/Tests.kt` | 자동 테스트 |
| `src/WebLauncher.kt` | 발표 사이트의 브라우저 시연용 실행기 (일반 실행에는 필요 없습니다) |
