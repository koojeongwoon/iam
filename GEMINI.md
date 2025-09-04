# GEMINI.md

## MCP 원칙
- task 생성 및 관리는 **mcp-shrimp-task-manager MCP**를 이용한다.
- 태스크는 **복잡도에 따라 분할**한다.
- 코드는 항상 **context7 MCP**를 활용해 **최신 작성법**으로 생성·리팩터링한다.

## 우선순위
1. **보안**
    - *스프링 시큐리티 적용 여부와 무관하게*, **보안 위협과 취약점 존재 여부를 점검**한다.
2. **유지보수성(가독성)**
3. **성능**
    - **잘못 작성된 코드로 인한 병목을 방지**하는 데 초점을 둔다.

## 기술 스택
- **언어**: Java 21
- **프레임워크**: Spring Boot 3.5.5
- **빌드**: Gradle (Kotlin DSL)
- **라이브러리**: Spring Batch, Spring Data JPA
- **데이터베이스**: MariaDB (최신 버전)
- **테스트**: JUnit 5

## 작업 흐름 및 커밋/로그 규칙
1. **작업 완료 → 테스트 코드 작성**: 각 작업을 마치면 즉시 **JUnit 5 테스트**를 작성한다.
2. **테스트 통과 확인**: `./gradlew test` 실행 결과 **모든 테스트가 통과**해야 한다.
3. **커밋**: 테스트 통과 후 **GitHub 저장소에 커밋**한다.
4. **로그 아카이브**: 해당 작업에 사용된 **프롬프트, 태스크 등 기록을 `/docs/logs` 아래 각 파일로** 함께 커밋한다.
    - 예시:
        - `/docs/logs/2025-09-04T15-30-12_task-001_prompt.md`
        - `/docs/logs/2025-09-04T15-30-12_task-001_task.json`

## 승인 게이트
- **다음 작업으로 진행하기 전, 항상 사용자(요청자)의 확인/승인을 받는다.**

---

## PR 체크리스트 (복사하여 PR 본문에 붙여 사용)
**설계(UseCase/Sequence/ERD & .puml)**
- [ ] UseCase/Sequence/ERD 최신화 및 **.puml 원본 + .png 렌더** 동시 보관
- [ ] 다이어그램 파일명/디렉터리 규칙 준수(usecase/sequence/erd)

**보안**
- [ ] 입력 검증(`@Valid`) 및 오류 응답 표준화(RFC7807/Problem Details)
- [ ] 의존성 보안 스캔(High/Critical **0건**) — 결과 링크 첨부
- [ ] 민감정보 로깅 마스킹/비식별화 적용
- [ ] SQL 인젝션 가능성 없음(파라미터 바인딩/Criteria 사용)
- [ ] 배치 Job/Step 파라미터 검증, 재시도/스킵 정책 명시

**유지보수성**
- [ ] Controller–Service–Repository 경계 준수, DTO/Entity 분리
- [ ] 네이밍/주석/Javadoc/패키징(도메인 중심) 적정
- [ ] OpenAPI(Swagger) 문서 갱신
- [ ] 코드 포맷/정적분석 통과(Spotless/Checkstyle/Sonar 등)

**성능**
- [ ] N+1 없음(테스트/쿼리 로그로 확인)
- [ ] 인덱스/페이징/프로젝션 및 캐시 전략 검토
- [ ] HikariCP 풀 파라미터/타임아웃 재점검
- [ ] Batch chunk/page 사이즈 적정성 확인

**테스트 & 로그**
- [ ] JUnit 5 테스트 모두 통과 — 리포트 경로/스크린샷 첨부
- [ ] `/docs/logs`에 prompt/task/decisions 등 **각 파일** 커밋

**승인 게이트**
- [ ] 다음 작업 전 **사용자 승인 확인**

---

## /docs/logs 템플릿

### 1) 파일명 규칙(권장)
- `YYYY-MM-DDThh-mm-ss_<taskId>_prompt.md`
- `YYYY-MM-DDThh-mm-ss_<taskId>_task.json`
- `YYYY-MM-DDThh-mm-ss_<taskId>_decisions.md` (선택)

### 2) `*_prompt.md` 템플릿
```md
# Prompt (Context7 MCP)
- 목적: <기능 요약>
- 입력/출력: <DTO/스키마>
- 보안: 검증 포인트 / 취약점 가능성 / 민감정보 처리
- 유지보수성: 계층 분리 / 예외 규약 / 문서화 포인트
- 성능: 목표(p95, TPS 등) / N+1, 캐시, 페이징 전략
- 가드레일 위반 시: 코드 수정 + 사유 기록

(첨부) 생성 코드/테스트/로그 링크
```

### 3) `*_task.json` 스키마/예시
```json
{
  "taskId": "T-20250904-001",
  "title": "사용자 등록 API 스캐폴딩",
  "priority": "HIGH",
  "owner": "dev1",
  "status": "DONE",
  "startedAt": "2025-09-04T15:30:12+09:00",
  "finishedAt": "2025-09-04T16:05:10+09:00",
  "promptRef": "docs/logs/2025-09-04T15-30-12_T-20250904-001_prompt.md",
  "artifacts": [
    "modules/user-api/src/main/java/...",
    "modules/user-api/src/test/java/..."
  ],
  "decisions": [
    "입력 검증을 record DTO로 통일",
    "JPA Projection으로 목록 응답 축소"
  ],
  "tests": {
    "passed": true,
    "reportPath": "build/test-results/test"
  },
  "links": {
    "issue": "https://example.com/issues/123",
    "pr": "https://example.com/pull/456"
  }
}
```

### 4) `*_decisions.md` 템플릿(선택)
```md
# Decisions
- 결정 A: <배경/대안/선택 사유/리스크>
- 결정 B: <...>

# Follow-ups
- 후속 작업 1: <설명>
- 후속 작업 2: <설명>
```

---

## Gradle 베이스라인 (Kotlin DSL)

### settings.gradle.kts
```kotlin
rootProject.name = "app"
```

### build.gradle.kts (단일 모듈 예시)
```kotlin
plugins {
  id("org.springframework.boot") version "3.5.5"
  id("io.spring.dependency-management") version "1.1.6"
  id("com.diffplug.spotless") version "7.0.0"
  java
}

group = "com.example"
version = "0.1.0"

java {
  toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
}

repositories { mavenCentral() }

dependencies {
  implementation("org.springframework.boot:spring-boot-starter-web")
  implementation("org.springframework.boot:spring-boot-starter-validation")
  implementation("org.springframework.boot:spring-boot-starter-data-jpa")
  implementation("org.springframework.boot:spring-boot-starter-batch")

  runtimeOnly("org.mariadb.jdbc:mariadb-java-client")

  testImplementation("org.springframework.boot:spring-boot-starter-test") // JUnit 5
  testImplementation("org.testcontainers:junit-jupiter")
  testImplementation("org.testcontainers:mysql")
}

tasks.test { useJUnitPlatform() }

spotless {
  java {
    googleJavaFormat()
    target("src/**/*.java")
  }
}
```

### (선택) 멀티 모듈 스켈레톤
**settings.gradle.kts**
```kotlin
rootProject.name = "app"
include("modules:api", "modules:batch", "modules:domain")
```

**build.gradle.kts (루트)**
```kotlin
plugins {
  id("org.springframework.boot") version "3.5.5" apply false
  id("io.spring.dependency-management") version "1.1.6" apply false
  id("com.diffplug.spotless") version "7.0.0"
  java
}

allprojects {
  group = "com.example"
  version = "0.1.0"

  repositories { mavenCentral() }
}

subprojects {
  apply(plugin = "java")
  apply(plugin = "io.spring.dependency-management")

  java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
  }

  tasks.test { useJUnitPlatform() }
}

spotless {
  java {
    googleJavaFormat()
    target("**/src/**/*.java")
  }
}
```

**modules/api/build.gradle.kts (예시)**
```kotlin
plugins {
  id("org.springframework.boot")
  id("io.spring.dependency-management")
  java
}

dependencies {
  implementation(project(":modules:domain"))
  implementation("org.springframework.boot:spring-boot-starter-web")
  implementation("org.springframework.boot:spring-boot-starter-validation")
  implementation("org.springframework.boot:spring-boot-starter-data-jpa")

  runtimeOnly("org.mariadb.jdbc:mariadb-java-client")

  testImplementation("org.springframework.boot:spring-boot-starter-test")
}
```

**modules/batch/build.gradle.kts (예시)**
```kotlin
plugins {
  id("org.springframework.boot")
  id("io.spring.dependency-management")
  java
}

dependencies {
  implementation(project(":modules:domain"))
  implementation("org.springframework.boot:spring-boot-starter-batch")
  implementation("org.springframework.boot:spring-boot-starter-data-jpa")

  runtimeOnly("org.mariadb.jdbc:mariadb-java-client")

  testImplementation("org.springframework.boot:spring-boot-starter-test")
}
```

**modules/domain/build.gradle.kts (예시)**
```kotlin
plugins {
  id("io.spring.dependency-management")
  java
}

dependencies {
  api("org.springframework.boot:spring-boot-starter-data-jpa")
}
```

---

## 커밋 메시지 규칙 (권장)
- 형식: `type(scope): summary (#taskId)`
    - 예) `feat(user): add signup API scaffolding (#T-20250904-001)`
- type 예시: `feat`, `fix`, `refactor`, `perf`, `test`, `docs`, `build`, `chore`


---

## application.yml 최소 예시 (MariaDB, JPA, Actuator 최소 노출)
```yaml
server:
  shutdown: graceful

spring:
  application:
    name: app
  datasource:
    url: jdbc:mariadb://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:app}?useUnicode=true&characterEncoding=utf8mb4&serverTimezone=UTC
    username: ${DB_USER}
    password: ${DB_PASS}
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: validate
    properties:
      hibernate.jdbc.time_zone: UTC
      hibernate.default_batch_fetch_size: 500
      hibernate.jdbc.batch_size: 1000

management:
  endpoints:
    web:
      exposure:
        include: "health,info"
  endpoint:
    health:
      show-details: "never"

logging:
  level:
    org.hibernate.SQL: warn
    org.hibernate.orm.jdbc.bind: warn
```

> 🔐 비밀 값(DB_USER/DB_PASS 등)은 환경변수/시크릿 매니저를 통해 주입하세요.

---

## Testcontainers 기반 통합 테스트 샘플 (MariaDB + JUnit 5)

**Gradle (추가 의존성 예시)**
```kotlin
dependencies {
  testImplementation("org.testcontainers:junit-jupiter")
  testImplementation("org.testcontainers:mariadb")
  // (기존에 mysql 모듈을 쓰셨다면 mariadb 모듈로 대체 권장)
}
```

**예시 엔티티/리포지토리 전제**
- `User` 엔티티, `UserRepository extends JpaRepository<User, Long>` 가 존재한다고 가정합니다.

**통합 테스트 예시**
```java
package com.example.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.containers.MariaDBContainer;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserRepositoryIT {

  @Container
  static MariaDBContainer<?> mariadb = new MariaDBContainer<>("mariadb:11.4")
      .withDatabaseName("app")
      .withUsername("test")
      .withPassword("test");

  @DynamicPropertySource
  static void registerProps(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", mariadb::getJdbcUrl);
    registry.add("spring.datasource.username", mariadb::getUsername);
    registry.add("spring.datasource.password", mariadb::getPassword);
  }

  @Autowired
  private UserRepository repo;

  @Test
  void save_and_find_by_email() {
    User u = new User();
    u.setUsername("alice");
    u.setEmail("alice@example.com");
    u.setPasswordHash("hashed"); // 샘플 값
    User saved = repo.save(u);

    Optional<User> found = repo.findByEmail("alice@example.com");
    assertThat(found).isPresent();
    assertThat(found.get().getId()).isEqualTo(saved.getId());
    assertThat(found.get().getUsername()).isEqualTo("alice");
  }
}
```

> 🧪 `@DynamicPropertySource`를 사용해 컨테이너 JDBC 정보를 테스트 컨텍스트에 주입합니다.  
> 💡 빠른 단위 테스트는 `@DataJpaTest`도 고려하되, Testcontainers를 함께 쓰는 경우 `@Testcontainers` + `@DynamicPropertySource` 패턴을 유지하세요.

---

## Atlassian MCP 연계 (Jira / Confluence)

### 1) 태스크 생성·분할 후 Jira 등록
- **원칙**: mcp-shrimp-task-manager로 태스크 **생성/분할이 완료되면 즉시** Atlassian MCP를 통해 **Jira 이슈를 발행**한다.
- **매핑 가이드**
    - 복잡한 기능(상위 작업) → **Epic**
    - 분할된 하위 작업(개발/검증/문서화) → **Story/Task**
    - 구현/테스트/문서화의 실행 단위 → **Sub-task**
- **필수 필드**: `projectKey`, `issueType`, `summary`, `description`, `assignee`, `priority`, `labels`, `links(PR/commit/docs)`
- **설명(Description) 템플릿 예시 — Markdown**
  ```md
  ## Context
  - taskId: <T-...>
  - Prompt: /docs/logs/<...>_prompt.md
  - Decisions: /docs/logs/<...>_decisions.md
  - Artifacts: <경로 목록>

  ## Acceptance Criteria
  - [ ] 모든 테스트 통과(`./gradlew test`)
  - [ ] /docs/logs 내 prompt/task/decisions 커밋
  - [ ] 사용자 승인 완료
  ```

### 2) 설계 산출물 Confluence 업로드
- **설계 정의**: 본 문서에서 “설계”는 **UseCase/Sequence/ERD 다이어그램을 의미한다. 모든 설계 문서는 **.puml(PlantUML)** 원본으로 생성하며, 필요 시 **.png**로 렌더하여 함께 보관/업로드한다.
- **파일 규칙(권장)**
    - UseCase: `/docs/diagrams/usecase/<YYYY-MM-DD>_<name>.puml|.png`
    - Sequence: `/docs/diagrams/sequence/<YYYY-MM-DD>_<name>.puml|.png`
- **Confluence 페이지 메타데이터**: `spaceKey`, `parentPageTitle(또는 id)`, `title`, `labels`
- **본문 템플릿 예시 — Markdown**
  ```md
# <기능명> 설계
## Use Case
- 파일: /docs/diagrams/usecase/<...>.png
- 원본: /docs/diagrams/usecase/<...>.puml

## Sequence
- 파일: /docs/diagrams/sequence/<...>.png
- 원본: /docs/diagrams/sequence/<...>.puml

## ERD
- 파일: /docs/diagrams/erd/<...>.png
- 원본: /docs/diagrams/erd/<...>.puml

## 참고
- Prompt: /docs/logs/<...>_prompt.md
- Decisions: /docs/logs/<...>_decisions.md
- PR: <링크>
```

### 3) Atlassian MCP 프롬프트 예시 (복사해서 사용)
```md
[Atlassian MCP / Jira.create]
- projectKey: <KEY>
- issueType: Epic|Story|Task|Sub-task
- summary: <요약>
- description: (위 템플릿 적용)
- assignee: <id or name>
- priority: HIGH|MEDIUM|LOW
- labels: [ "mcp", "auto", "<module>" ]
- links: { "pr": "<url>", "commit": "<sha>", "docs": "/docs/logs/<...>" }

[Atlassian MCP / Confluence.create]
- spaceKey: <SPACE>
- parentPageTitle: "<Parent>"
- title: "[설계] <기능명> - <taskId>"
- labels: [ "design", "usecase", "sequence", "mcp" ]
- body: (위 템플릿 적용)
- attachments: [
    "/docs/diagrams/usecase/<...>.png",
    "/docs/diagrams/sequence/<...>.png",
    "/docs/diagrams/erd/<...>.png"
  ]
```

### 4) 워크플로 주의사항
- **분할 먼저 → Jira 발행**: Epic/Story/Task 구조가 먼저 정리되어야 추적성이 확보된다.
- **PR 본문에 링크**: 생성된 Jira/Confluence 링크를 **PR 본문**에 반드시 첨부한다.
- **승인 게이트와 연동**: 사용자 승인 코멘트가 달린 Jira 상태 전환(예: `In Review → Done`) 후 다음 작업으로 이동.

---

## PR 체크리스트 — Atlassian 연계 추가 항목
- [ ] Atlassian MCP로 **Jira 이슈 발행**(Epic/Story/Task/Sub-task 구조) 및 링크 첨부
- [ ] **Confluence에 설계(UseCase/Sequence) 업로드** 및 링크 첨부
- [ ] PR 본문에 Jira/Confluence 링크 포함

---

## 다이어그램 파일 네이밍 규칙

### 문서 형식 규칙(.puml)
- 모든 설계 문서는 **.puml(PlantUML)** 원본으로 관리한다.
- 리뷰/업로드 시에는 동일 파일명으로 **.png** 렌더를 함께 저장한다.
- .puml 내 주석에 **버전/작성자/관련 Jira/PR 링크**를 기록한다.


### 디렉터리 구조
- Use Case: `/docs/diagrams/usecase/`
- Sequence: `/docs/diagrams/sequence/`
- ERD: `/docs/diagrams/erd/`

### 파일명 패턴
```
<YYYY-MM-DD>_<domain-or-module>_<feature>__v<semver>[__<variant>].<ext>
# ext: puml | png
# 예: 2025-09-04_user_signup__v1.0.puml
# 예: 2025-09-04_billing_payment-authorize__v1.2__alt-flow.png
```
- **케이스**: 소문자 + 숫자 + `-`/`_`만 사용 (공백, 한글/특수문자 지양).
- **버전**: `v<major.minor[.patch]>` (문서/다이어그램 변경 시 증가).
- **variant**: 대안 흐름/실험안 등 구분이 필요할 때 선택적으로 부여.
- **원본/렌더**: 동일 파일명으로 `*.puml`(원본)과 `*.png`(렌더링)를 함께 보관.

### 권장 메타
- 동일 경로에 `<파일명>.meta.json`(선택)으로 Confluence/Jira 링크, 작성자, 관련 PR을 기록.

### Confluence 업로드 시
- 본문에 **원본(.puml) 경로**와 **렌더(.png) 경로**를 모두 기재하고, 페이지 제목은 `[설계] <기능명> - <taskId>` 규칙을 사용.

---

## Jira 필드 규칙 (Atlassian MCP)

### 필수 필드 매핑
- `projectKey`: 프로젝트 키
- `issueType`: Epic | Story | Task | Sub-task (분할 구조에 맞게 선택)
- `summary`: 한 줄 요약(명령형, 60자 이내 권장)
- `description`: 템플릿 사용(컨텍스트/AC/로그 링크 포함)
- `assignee`: 담당자
- `priority`: HIGH | MEDIUM | LOW
- `labels`: `["mcp","auto","<domain-or-module>","<feature>"]` 규칙 권장
- `components`: **모듈 기준**으로 최소 1개 설정
    - 예) `api`, `batch`, `domain`, `gateway`, `infra` 등의 표준 목록에서 선택
- `links`: PR/commit/docs/Confluence/Jira 관계 링크 지정

### 스프린트(Sprint)
- **원칙**: 활성 스프린트에만 배정. Atlassian MCP로 프로젝트 보드의 **active sprint**를 조회 후 설정.
- **명명 규칙(권장)**: `YYYY-ww` (연-주차) 또는 팀 표준(`Sprint-XX`).

### 스토리포인트(Story Points)
- **척도**: 피보나치(1, 2, 3, 5, 8, 13)
    - 1–2: 단위(반나절~1일), 3–5: 소형(1–3일), 8–13: 중대형(>3일, 분할 검토)
- **에픽**: 일반적으로 포인트 미부여(하위 이슈 합산으로 추적).
- **결정 근거**: `/docs/logs/*_decisions.md`에 산정 근거 1~2줄 기록.

### 버전(Fix Version) — 선택
- 릴리스 트레인이 있다면 `YYYY.MM` 또는 `<product>-<major.minor>` 형식으로 지정.

### 링크(Links) 규칙
- 관계: `blocks`/`is blocked by`/`relates to`를 활용해 **의존성 명확화**.
- PR/Confluence/Jira 간 **양방향 링크**를 유지.

### PR 체크리스트 추가 항목
- [ ] 다이어그램 파일명이 네이밍 규칙을 준수한다.
- [ ] Jira `components`가 지정되었다.
- [ ] Jira `sprint`는 활성 스프린트로 설정되었다.
- [ ] `story points`는 피보나치 척도로 산정되었고 근거가 `/docs/logs`에 기록되었다.

### Atlassian MCP 예시(확장)
```md
[Jira.create]
projectKey: <KEY>
issueType: Story
summary: "회원가입 API 스캐폴딩"
assignee: dev1
priority: HIGH
components: ["api","user"]
labels: ["mcp","auto","user","signup"]
description: (템플릿 적용)
links: { pr: "<url>", docs: "/docs/logs/2025-09-04T15-30-12_T-0001_prompt.md" }
sprint: "<active-sprint-name>"
storyPoints: 3

[Confluence.create]
spaceKey: <SPACE>
parentPageTitle: "설계 산출물"
title: "[설계] 회원가입 - T-0001"
labels: ["design","usecase","sequence","mcp"]
body: (템플릿 적용)
attachments:
- "/docs/diagrams/usecase/2025-09-04_user_signup__v1.0.png"
- "/docs/diagrams/sequence/2025-09-04_user_signup-flow__v1.0.png"
```

---

## docker-compose 개발 연동 (외부 의존성)

**목적**: 데이터베이스(등 외부 서비스)를 로컬 개발에서 쉽게 띄우고 일관성 있게 사용합니다.

### 1) 파일 위치(권장)
- `infra/docker/docker-compose.yml`
- `infra/docker/.env` (비밀 제외, 예시는 `.env.example`로 배포)

### 2) 실행/중지 명령
```bash
# up (백그라운드)
docker compose -f infra/docker/docker-compose.yml --env-file infra/docker/.env up -d

# healthcheck 확인
docker ps
docker inspect --format='{{json .State.Health}}' mariadb-local | jq

# down
docker compose -f infra/docker/docker-compose.yml --env-file infra/docker/.env down -v
```

### 3) Spring Boot 연결
`application.yml`에서 아래 환경변수 기반 URL을 사용합니다(이미 본 문서의 예시에 반영됨).
```yaml
spring:
  datasource:
    url: jdbc:mariadb://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:app}?useUnicode=true&characterEncoding=utf8mb4&serverTimezone=UTC
    username: ${DB_USER}
    password: ${DB_PASS}
```

### 4) docker-compose.yml 템플릿 (MariaDB + 옵션: Redis)
```yaml
version: "3.9"

services:
  mariadb:
    image: mariadb:11.4
    container_name: mariadb-local
    restart: unless-stopped
    environment:
      MARIADB_ROOT_PASSWORD: ${DB_ROOT_PASS:-rootpass}
      MARIADB_DATABASE: ${DB_NAME:-app}
      MARIADB_USER: ${DB_USER:-app}
      MARIADB_PASSWORD: ${DB_PASS:-pass}
    ports:
      - "${DB_PORT:-3306}:3306"
    volumes:
      - db_data:/var/lib/mysql
      - ./mariadb/init:/docker-entrypoint-initdb.d:ro
    healthcheck:
      test: ["CMD-SHELL", "mariadb-admin ping -h 127.0.0.1 -uroot -p$$MARIADB_ROOT_PASSWORD || exit 1"]
      interval: 10s
      timeout: 5s
      retries: 10
    networks:
      - backend

  # 필요 시 사용: Redis (주석 해제해서 사용)
  # redis:
  #   image: redis:7-alpine
  #   container_name: redis-local
  #   restart: unless-stopped
  #   ports:
  #     - "${REDIS_PORT:-6379}:6379"
  #   command: ["redis-server", "--appendonly", "yes"]
  #   volumes:
  #     - redis_data:/data
  #   healthcheck:
  #     test: ["CMD", "redis-cli", "ping"]
  #     interval: 10s
  #     timeout: 5s
  #     retries: 10
  #   networks:
  #     - backend

networks:
  backend:
    driver: bridge

volumes:
  db_data:
  redis_data:
```

### 5) .env.example (레포지토리에 포함)
```bash
# MariaDB
DB_HOST=localhost
DB_PORT=3306
DB_NAME=app
DB_USER=app
DB_PASS=pass
DB_ROOT_PASS=rootpass

# Redis (옵션)
REDIS_PORT=6379
```

### 6) PR 체크리스트 추가 항목
- [ ] 외부 의존성 사용 시 **docker-compose.yml**와 **.env.example**가 최신 상태인지 확인
- [ ] `application.yml`의 연결 정보가 compose 환경변수와 일치하는지 확인
- [ ] 초기 스키마/데이터가 필요하면 `infra/docker/mariadb/init`에 SQL을 배치
