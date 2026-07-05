# 🤖 AI-Augmented Test Automation Suite
### Target: AutomationExercise.com | Stack: Java + Selenium + RestAssured + Claude AI

> Built to demonstrate SDET skills combined with practical AI engineering —
> self-healing locators, AI-generated test data, and intelligent failure triage.

---

## 📁 Project Structure

```
ai-test-suite/
├── src/
│   ├── main/java/com/aetest/
│   │   ├── ai/
│   │   │   ├── ClaudeClient.java         ← Claude API wrapper
│   │   │   ├── SmartElement.java         ← Self-healing locator engine
│   │   │   ├── TestDataGenerator.java    ← AI edge case generator
│   │   │   └── FailureTriager.java       ← AI failure classifier (TestNG listener)
│   │   ├── pages/
│   │   │   ├── BasePage.java             ← Common page actions
│   │   │   ├── LoginPage.java
│   │   │   ├── ProductListPage.java
│   │   │   ├── CartPage.java
│   │   │   └── CheckoutPage.java
│   │   ├── api/
│   │   │   ├── ApiClient.java            ← RestAssured base config
│   │   │   ├── ProductsAPI.java          ← /productsList, /searchProduct, /brandsList
│   │   │   └── UserAPI.java              ← /createAccount, /verifyLogin, /deleteAccount
│   │   └── utils/
│   │       ├── DriverManager.java        ← Thread-safe WebDriver manager
│   │       ├── ConfigReader.java         ← Config + env variable resolver
│   │       └── ScreenshotUtil.java
│   └── test/java/com/aetest/
│       ├── BaseTest.java                 ← @BeforeMethod/@AfterMethod lifecycle
│       ├── ui/
│       │   ├── LoginTest.java
│       │   ├── CartTest.java
│       │   └── AIGeneratedSearchTest.java ← AI-generated edge cases
│       ├── api/
│       │   ├── ProductsAPITest.java
│       │   └── UserAPITest.java
│       └── hybrid/
│           └── OrderFlowTest.java        ← API create user → UI checkout → API cleanup
├── locators/
│   └── locators.json                     ← All locators externalized here
├── healed/
│   └── healed_locators.json              ← AI-healed locators (auto-generated, review these)
├── reports/
│   ├── screenshots/                      ← Failure screenshots
│   └── triage_report.json               ← AI failure triage log
├── .github/workflows/
│   └── test-pipeline.yml                 ← CI: API tests on push, UI nightly
└── testng.xml
```

---

## 🚀 How to Run

### Prerequisites
- Java 17+
- Maven 3.8+
- Chrome browser
- Claude API key → get one at https://console.anthropic.com

### 1. Clone and configure
```bash
git clone https://github.com/YOUR_USERNAME/ai-test-suite.git
cd ai-test-suite
```

Set your Claude API key (choose one):
```bash
# Option A: Environment variable (recommended)
export CLAUDE_API_KEY=sk-ant-...

# Option B: Edit src/main/resources/config.properties
claude.api.key=sk-ant-...
```

### 2. Run all tests
```bash
mvn test
```

### 3. Run only API tests (no browser needed)
```bash
mvn test -Dgroups=api
```

### 4. Run only UI tests
```bash
mvn test -Dgroups=ui
```

### 5. Run in headless mode (for CI)
```bash
mvn test -Dheadless=true
```

### 6. Generate Allure report
```bash
mvn allure:report
mvn allure:serve   # opens in browser
```

---

## 🧠 AI Features

### Feature 1 — Self-Healing Locators
When a Selenium test can't find an element (locator changed), instead of failing:
1. Captures the current page DOM
2. Sends it to Claude with the element's key name
3. Claude finds the new correct locator
4. Test continues — no failure
5. Healed locator logged to `healed/healed_locators.json` for human review

**To demo:** Open Chrome DevTools → change a CSS class name on AutomationExercise → run the test and watch it heal.

### Feature 2 — AI-Generated Edge Cases
Instead of manually writing test inputs:
1. Fetches real product data from the AutomationExercise API
2. Sends to Claude asking for boundary/negative/edge case inputs
3. Claude returns 6 categorized test cases (empty, special chars, SQL injection, unicode, etc.)
4. TestNG runs these as a parameterized data-driven test

### Feature 3 — Intelligent Failure Triage
Every test failure is automatically analyzed:
1. Stack trace + error message sent to Claude
2. Claude classifies: `locator_issue | real_bug | test_data_issue | environment_flake`
3. Generates a Jira-style bug report with severity + repro steps
4. Logged to `reports/triage_report.json`
5. In CI: auto-comments the triage table on the failing PR

---

## ⚙️ Configuration

Edit `src/main/resources/config.properties`:

| Key | Default | Description |
|-----|---------|-------------|
| `base.url` | `https://automationexercise.com` | Target site |
| `browser` | `chrome` | `chrome` or `firefox` |
| `headless` | `false` | Set `true` for CI |
| `implicit.wait` | `10` | Seconds |
| `explicit.wait` | `15` | Seconds |
| `claude.api.key` | — | Your Anthropic API key |
| `claude.model` | `claude-sonnet-4-6` | Claude model |

---

## 🔑 CI/CD Setup (GitHub Actions)

1. Go to your repo → Settings → Secrets → Actions
2. Add secret: `CLAUDE_API_KEY` = your Anthropic key
3. Push to `main` → API tests run automatically
4. Every night at 10 PM IST → full UI suite runs

---

## 📊 Test Coverage

| Layer | Tests | What's covered |
|-------|-------|----------------|
| API | 7 | Products list, brand list, search, user CRUD, login |
| UI | 5 | Login (valid/invalid/empty), cart, search |
| Hybrid | 1 | Full E2E: API user create → UI login → UI checkout → API cleanup |
| AI Edge Cases | 6 (AI-generated) | Dynamic edge cases for search |

---

## 🏆 Skills Demonstrated

| Skill | Where |
|-------|-------|
| Selenium WebDriver | All UI tests + SmartElement |
| Page Object Model | `pages/` package |
| RestAssured API Testing | `api/` package |
| Hybrid API+UI Testing | `OrderFlowTest.java` |
| LLM Integration | `ClaudeClient.java` |
| Self-Healing Automation | `SmartElement.java` |
| AI Test Data Generation | `TestDataGenerator.java` |
| TestNG Listeners | `FailureTriager.java` |
| Allure Reporting | Throughout via annotations |
| CI/CD (GitHub Actions) | `.github/workflows/` |
| Externalized Locators | `locators/locators.json` |

---

*Built as a portfolio project showcasing SDET + AI engineering skills.*
# triggered
# triggered
# triggered
# triggered
# triggered
