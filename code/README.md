# A/S 관리 시스템 (Kotlin 콘솔)

팀: 전성환(2191310), 최재웅(2493096)

## 실행 방법 (셋 중 편한 것 하나)

### 1. IntelliJ IDEA (가장 간단합니다)
1. IntelliJ에서 **File → Open** 으로 이 폴더(`as-code`)를 엽니다.
2. `src/Main.kt` 파일을 엽니다.
3. `fun main()` 왼쪽의 ▶ 버튼을 누르고 **Run 'MainKt'** 를 선택합니다.
4. 아래 Run 창에 메뉴가 나오면 번호를 입력하고 Enter를 누릅니다.

처음 열 때 Kotlin SDK/JDK를 고르라고 하면, 설치된 JDK를 선택하면 됩니다.

### 2. 명령어로 직접 빌드 (kotlinc가 있는 경우)
```
kotlinc src -include-runtime -d as.jar
java -cp as.jar MainKt
```

### 3. Java만 있는 경우 (미리 빌드한 jar 사용)
```
java -jar as.jar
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
