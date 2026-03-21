## Project context
Apache Fineract — Java 21 + Spring Boot 3.2 core banking platform.
Build tool: Gradle. Test framework: JUnit 5 + Mockito.
Coverage tool: JaCoCo (already configured in build.gradle).

## Test conventions
- Unit tests live in: src/test/java/org/apache/fineract/
- Test class naming: [ClassName]Test.java
- Always use @ExtendWith(MockitoExtension.class)
- Use @Mock for dependencies, @InjectMocks for class under test
- Use AssertJ (assertThat) not JUnit assertions
- Follow existing test patterns in fineract-loan/src/test/

## What NOT to do
- Do not modify any production source files
- Do not run integration tests (they require a live DB)
- Do not add new Gradle dependencies without asking

## How to run unit tests only
gradlew :fineract-client:test

## How to generate the coverage report
gradlew :fineract-client:jacocoTestReport

## How to open the coverage report
# Windows:
start fineract-client\build\reports\jacoco\test\html\index.html

## Important notes for Devin
- This project is on Windows — use gradlew not ./gradlew
- The -x integrationTest flag does NOT work in this project
  (the task is not named integrationTest — omit the flag entirely)
- Scoping to :fineract-client: already excludes DB-dependent tests
- Run gradlew :fineract-client:test after writing tests to verify they pass
- All tests must be green and Spotless must be clean before opening a PR
