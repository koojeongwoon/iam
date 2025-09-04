# 통합 계정 관리 시스템 - 초기 태스크 계획

## 개요
외부 그룹웨어 시스템과 내부 솔루션들의 계정을 동기화하는 통합 계정 관리 시스템 구축을 위한 초기 태스크 목록입니다.

---

### Task 1: 프로젝트 멀티 모듈 구조 설정
- **목표:** 기존의 단일 프로젝트를 `iam-domain`, `iam-batch`, `iam-api` 세 개의 독립적인 모듈로 분리하여 체계적인 개발 기반을 마련합니다.
- **상세 단계:**
    1.  `iam-domain`, `iam-batch`, `iam-api` 모듈 디렉터리 생성.
    2.  `settings.gradle.kts`에 신규 모듈 `include` 구문 추가.
    3.  루트 `build.gradle.kts`에 모든 모듈에 적용될 공통 설정 추가.
    4.  각 모듈별 `build.gradle.kts` 파일을 생성하고 모듈 간 의존성 설정.
    5.  기존 `IamApplication.java` 등 소스 코드를 `iam-api` 모듈로 이동.
    6.  프로젝트 루트의 기존 `src` 디렉터리 삭제.

### Task 2: 핵심 도메인 엔티티 및 Enum 정의
- **목표:** 데이터베이스 테이블과 매핑될 핵심 데이터 객체(Entity)와 상태 값(Enum)을 `iam-domain` 모듈에 생성합니다.
- **상세 단계:**
    1.  `com.tinyquest.iam.domain` 패키지 내에 `EmployeeStatus.java`, `AccountStatus.java` Enum 생성.
    2.  같은 패키지 내에 `Employee.java`, `Solution.java`, `Account.java` JPA 엔티티 생성.

### Task 3: JPA Repository 인터페이스 생성
- **목표:** `iam-domain` 모듈에서 정의한 엔티티들의 데이터베이스 작업을 위한 Spring Data JPA 인터페이스를 생성합니다.
- **상세 단계:**
    1.  `com.tinyquest.iam.domain.repository` 패키지 생성.
    2.  `EmployeeRepository.java`, `SolutionRepository.java`, `AccountRepository.java` 인터페이스 생성.

### Task 4: Spring Batch 기본 설정 및 Job 정의
- **목표:** `iam-batch` 모듈에 직원 동기화 배치 작업(`employeeSyncJob`)의 뼈대를 만들고 관련 설정을 구성합니다.
- **상세 단계:**
    1.  `iam-batch` 모듈에 `spring-boot-starter-batch` 의존성 추가.
    2.  `EmployeeSyncJobConfig.java` 설정 파일을 생성하여 Job과 Step의 기본 형태 작성.
    3.  `iam-batch/src/main/resources/application.yml` 파일을 생성하고 배치 자동 실행 방지 설정 추가.

### Task 5: 계정 비활성화 준비 Tasklet 구현
- **목표:** 동기화 시작 전, 모든 활성 계정을 '비활성화 예정' 상태로 미리 변경하는 배치 단계를 구현합니다.
- **상세 단계:**
    1.  `MarkAccountsForDeactivationTasklet.java` 클래스 생성.
    2.  `AccountRepository`를 사용하여 `ACTIVE` 상태의 모든 계정을 `PENDING_DEACTIVATION`으로 변경하는 로직 작성.
    3.  해당 Tasklet을 `EmployeeSyncJobConfig`에 새로운 Step으로 등록.

### Task 6: 그룹웨어 직원 정보 ItemReader 구현
- **목표:** 외부 그룹웨어 API에서 직원 정보를 읽어오는 `ItemReader`를 구현합니다.
- **상세 단계:**
    1.  `GroupwareEmployeeReader.java` 클래스 생성.
    2.  초기에는 테스트를 위해 Mock 데이터를 반환하도록 구현.

### Task 7: 직원/계정 동기화 ItemProcessor 구현
- **목표:** `ItemReader`가 읽어온 직원 정보와 DB 데이터를 비교하여, 계정 상태를 결정하는 핵심 로직을 구현합니다.
- **상세 단계:**
    1.  `EmployeeSyncProcessor.java` 클래스 생성.
    2.  `@BeforeStep` 리스너를 사용하여 DB의 기존 직원 정보를 `Map`에 미리 로드하여 성능 최적화.
    3.  `process` 메서드에서 신규/기존 직원을 판별하고 상태를 설정한 객체를 반환.

### Task 8: 처리된 데이터 저장을 위한 JpaItemWriter 설정
- **목표:** `ItemProcessor`가 처리한 데이터를 데이터베이스에 일괄 저장하는 `ItemWriter`를 구성합니다.
- **상세 단계:**
    1.  `EmployeeSyncJobConfig.java`에 `JpaItemWriter`를 생성하는 `@Bean` 메서드 추가.

### Task 9: API DTO(Data Transfer Object) 정의
- **목표:** `iam-api` 모듈에서 API의 요청/응답 데이터 구조를 정의하는 DTO 클래스들을 생성합니다.
- **상세 단계:**
    1.  `com.tinyquest.iam.api.dto` 패키지 생성.
    2.  `NewHireAccountDto`, `LeaverAccountDto`, `AccountMappingDto` DTO를 Java `record` 타입으로 정의.

### Task 10: 계정 분석 결과 조회 API 구현
- **목표:** 신규 입사자 및 퇴사자 계정 목록을 조회하는 REST API를 구현합니다.
- **상세 단계:**
    1.  `AccountAnalysisController`와 `AccountAnalysisService` 생성.
    2.  Service에서 `PENDING_CREATION` 또는 `PENDING_DEACTIVATION` 상태의 계정을 조회하는 로직 구현.
    3.  Controller에서 `/api/v1/analysis/new-hires`, `/api/v1/analysis/leavers` 엔드포인트 생성.

### Task 11: Docker Compose 기반 MariaDB 환경 설정
- **목표:** 로컬 개발 환경에서 사용할 MariaDB 데이터베이스를 Docker로 실행하도록 설정합니다.
- **상세 단계:**
    1.  `compose.yaml` 파일에 `mariadb` 서비스 정의.
    2.  각 모듈의 `application.yml`에 Docker DB 연결 정보 추가.

### Task 12: Testcontainers를 이용한 통합 테스트 작성
- **목표:** 개발된 배치 작업과 API가 올바르게 동작하는지 검증하는 통합 테스트를 작성합니다.
- **상세 단계:**
    1.  `testcontainers` 의존성 추가.
    2.  **배치 테스트:** Testcontainers로 MariaDB를 실행하여 배치 Job을 실행하고 DB 상태 검증.
    3.  **API 테스트:** Testcontainers로 MariaDB를 실행하고 테스트 데이터를 입력한 후, API를 호출하여 응답 검증.
