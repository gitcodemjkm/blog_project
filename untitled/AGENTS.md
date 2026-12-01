# 프로젝트 작업 지침

## 프로젝트 구조

- Java 프로젝트이며 빌드 설정은 Gradle Kotlin DSL을 사용한다.
- 실행 진입점은 `src/main/java/org/example/ShopApplication.java`의 `org.example.ShopApplication`이다.
- Gradle 단일 모듈이며, 계층은 `src/main/java/org/example` 아래의 Java 패키지로 나눈다.
- HTTP 요청 처리는 `controller`, 요청과 응답 DTO는 `dto`, 업무 규칙은 `service`, 데이터 조회와 저장은 `repository`, 도메인 모델은 `entity`에 둔다. 여러 기능이 실제로 공유하는 코드는 `common`에 둔다.
- 각 계층 안에서 기능별로 패키지를 나눈다. 예를 들어 상품 컨트롤러는 `org.example.controller.product`, 상품 서비스는 `org.example.service.product`, 상품 DTO는 `org.example.dto.product` 아래에 둔다.
- Gradle Java 툴체인은 JDK 21을 사용한다. PowerShell의 `JAVA_HOME`과 IntelliJ의 Gradle JVM에도 JDK 21을 선택한다.
- 테스트는 `src/test/java`에 두고, Spring Boot가 관리하는 JUnit Jupiter를 사용한다.

## 빌드와 검증

- Windows PowerShell에서 프로젝트 루트를 기준으로 테스트는 `.\gradlew.bat test`, 전체 빌드는 `.\gradlew.bat build`로 실행한다.
- 개발 서버는 `.\gradlew.bat bootRun`으로 실행한다.
- 코드 변경 후에는 변경 범위에 맞는 검증을 실행하고, 실행 결과와 검증하지 못한 항목을 알려 준다.

## 설명 방식

- 한국어 존댓말을 사용하고, 교사가 설명하듯 코드의 동작 원리와 구현 선택의 근거를 설명한다.
- Java의 언어 규칙은 Java 언어 명세를, 표준 라이브러리의 동작은 해당 버전의 API 문서를 근거로 삼는다. 프로젝트의 실제 동작은 빌드 설정과 코드, 실행 결과를 확인한다.
- 확인한 사실과 추론을 명확하게 구분한다.
