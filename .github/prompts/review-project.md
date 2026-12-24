Act as a senior Java engineer performing a thorough, read-only review of this repository for maintainability, correctness, security, and developer onboarding.

## Rules for this review
- Do not modify, create, delete, rename, or reformat any files.
- Do not make commits or change project or IDE settings.
- Inspect the repository before drawing conclusions. Do not assume the project’s framework, architecture, build tool, Java version, application type, or deployment target.
- Base findings on evidence in this repository. For each finding, identify the relevant file path and, where possible, line numbers or a specific setting/key.
- Clearly distinguish verified facts from assumptions and recommendations.
- Do not report a concern as a defect unless the inspected evidence supports it. If something cannot be verified, say so.
- Do not expose secret values in the report. If you find a possible secret, identify its file and location without reproducing the value.
- You may run safe, non-destructive inspection commands and existing tests/build checks only if they are available and unlikely to modify files or require external services. Do not install dependencies, access production systems, or run destructive commands. Record any checks you did not run and why.

## Review scope

### 1. Project overview and structure
- Identify the application’s purpose, entry point, major modules, and apparent runtime/deployment model from the repository.
- Summarize the top-level folder and file structure.
- Assess whether source code, tests, resources, generated files, and build output are organized clearly.
- Look for misplaced files, duplicate or obsolete directories, confusing naming, and committed build artifacts.
- Describe the architecture that is actually present. Compare it with the project’s needs; do not recommend a fashionable architecture without a concrete reason.
- Note unclear, excessive, or missing dependencies between components.

### 2. Java and build configuration
Inspect the build and project configuration that exists, such as Maven or Gradle files, wrapper files, `pom.xml`, `build.gradle`, `settings.gradle`, `gradle.properties`, `module-info.java`, and IntelliJ project files if present.

Check:
- Java language version, target/release compatibility, and toolchain configuration.
- Application name, artifact name, group ID, module name, and package declarations.
- Whether the configured names agree with one another and with the code and documentation.
- Dependency versions, plugins, repositories, and whether configuration is clear and reproducible.
- Test and packaging configuration, profiles, resource handling, and environment-specific settings.
- Whether IntelliJ-specific files are appropriate to commit, ignore, or document. Do not assume IDE files are wrong just because they exist.
- Whether the project can reasonably be built and tested from a clean checkout using documented commands.

Do not recommend changing a package name or artifact name solely for stylistic reasons. Explain any practical impact, including compatibility or migration concerns.

### 3. Code quality and design
Review representative code across the project, including key application flows and important classes. Check for:
- Readability, naming, responsibility boundaries, cohesion, and avoidable complexity.
- Error handling, validation, resource cleanup, and logging.
- Null handling and likely edge cases.
- Concurrency or lifecycle issues, if applicable to this application.
- Duplicated code, dead code, TODOs, and incomplete implementations.
- Use of Java features and APIs appropriate to the project’s configured Java version.
- Consistency between the code, tests, configuration, and documented behavior.

Prioritize concrete correctness and maintainability issues over subjective style preferences.

### 4. Tests and quality checks
- Identify the test framework, test directory layout, and the important behavior covered.
- Assess whether tests are discoverable and whether critical behavior appears untested.
- If safe and feasible, run the documented or standard test/build command.
- Report the exact command and outcome, including failures, skipped checks, environmental blockers, or checks you did not run.
- Do not claim tests pass unless you actually ran them successfully.

### 5. Security and operational readiness
Perform a defensive review for repository-visible risks, including:
- Hardcoded credentials, tokens, private keys, or sensitive local configuration.
- Unsafe handling of input, file paths, serialization, database access, subprocesses, or network requests where applicable.
- Insecure defaults, overly broad permissions, and sensitive information in logs.
- Dependency or configuration concerns that are evident from the repository.
- Missing or unclear environment-variable, secrets, deployment, or configuration guidance.

Do not attempt to exploit anything or access external or production systems. Do not print any secret values.

### 6. Documentation and onboarding
Evaluate whether a developer unfamiliar with the project can understand, build, run, test, configure, and contribute to it.

Review the existing README and other documentation for:
- A clear explanation of what the application does and its status.
- Prerequisites, supported Java version, setup, build, run, and test instructions.
- Configuration and environment-variable guidance, with safe examples and no real secrets.
- Project structure or architecture overview where useful.
- Usage examples, troubleshooting, deployment notes, and contribution guidance where applicable.
- Broken, stale, contradictory, vague, or missing instructions.
- Whether documented commands and names agree with the actual project configuration.

Assess whether standard community documentation would be useful, such as `CONTRIBUTING.md`, `SECURITY.md`, `CODE_OF_CONDUCT.md`, `LICENSE`, `CHANGELOG.md`, or `SUPPORT.md`. Recommend files only when appropriate for this project and its intended audience. Do not treat every conventional Markdown file as mandatory.

### 7. GitHub Copilot and agent guidance files
Inspect what is present and assess what would be useful for this repository, taking into account the current GitHub Copilot documentation and the project’s likely workflow.

Check for relevant files and locations, including:
- `.github/copilot-instructions.md` for repository-wide Copilot guidance.
- `.github/instructions/*.instructions.md` for path-specific guidance, including valid and useful `applyTo` patterns where applicable.
- `AGENTS.md` files where agent-specific repository guidance would help.
- `.github/prompts/*.prompt.md` for reusable, task-specific prompts if the team would benefit from them.

For each applicable file type:
- Report whether it exists, whether its contents are useful and accurate, and whether it appears stale, redundant, contradictory, or too generic.
- Recommend missing files only when there is a practical purpose for them.
- Suggest the specific topics the file should cover, based on the actual project—for example, build/test commands, Java version, architecture boundaries, style conventions, or safe change-validation steps.
- Do not generate or write any of these files during this review.
- Do not assume that every Copilot customization is supported in every IDE, Copilot feature, or workflow. Note any support or applicability uncertainty rather than presenting it as a universal requirement.

## Final deliverable: Project Review Report

End with a report using this structure:

# Project Review Report

## Executive summary
Briefly describe the project’s apparent purpose and overall condition. State the most important takeaways.

## Project map
Summarize the architecture, entry point, major folders/modules, build tool, Java version, and application/package/artifact names. Mark anything you could not verify.

## Findings
Use a numbered list. For every finding include:
- **Severity:** Critical / High / Medium / Low / Informational
- **Area:** Architecture / Structure / Code / Build / Tests / Security / Documentation / Copilot guidance
- **Evidence:** File path and line number, setting, or observed behavior
- **Finding:** What is wrong, unclear, missing, or working well
- **Impact:** Why it matters to correctness, safety, maintenance, or onboarding
- **Recommendation:** A practical next step

Prioritize findings by severity. Separate confirmed issues from optional improvements. Avoid vague findings such as “improve code quality.”

## Copilot and documentation checklist
For each relevant item, mark **Present and adequate**, **Present but needs work**, **Missing but recommended**, **Not applicable**, or **Unable to verify**. Give a brief reason.
Include README and relevant GitHub/Copilot guidance files, plus other community files only when appropriate.

## Checks performed
List commands or checks actually run and their results. Clearly list checks not run and why.

## Suggested action plan
Group recommendations into:
1. Fix first
2. Improve next
3. Optional polish

## Overall assessment
Give a concise conclusion about how easily a new developer could understand, build, test, and safely contribute to the project.

If there are no substantiated issues in a category, say so. Do not invent findings to fill out the report.
