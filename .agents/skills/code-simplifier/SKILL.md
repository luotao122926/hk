---
name: code-simplifier
description: Simplifies and refines code for clarity, consistency, and maintainability while preserving all functionality. Use when simplifying or polishing code, focusing on recently modified code unless instructed otherwise.
license: Apache-2.0
---

# Code Simplifier

Adapted on 2026-10-12 from Anthropic's [code-simplifier agent](https://github.com/anthropics/claude-plugins-official/tree/main/plugins/code-simplifier), plugin version 1.0.0. Changes: converted Claude agent metadata to Codex skill metadata, replaced Claude-specific project guidance with applicable repository instructions, and made language-specific conventions conditional. The original Apache-2.0 license is included in LICENSE.

Enhance code clarity, consistency, and maintainability while preserving exact functionality. Prioritize readable, explicit code over overly compact solutions.

## Refinement rules

1. **Preserve functionality.** Change only how the code is expressed. Keep original features, outputs, observable behavior, public contracts, and error handling intact.

2. **Apply project standards.** Follow applicable AGENTS.md instructions and established repository conventions. Consult CLAUDE.md when the repository uses it as project guidance. For JavaScript, TypeScript, and React projects, apply the following preferences when consistent with the project's standards:
   - Use ES modules with appropriate import sorting and extensions.
   - Prefer the function keyword over arrow functions where appropriate.
   - Use explicit return type annotations for top-level functions.
   - Follow React component patterns with explicit Props types.
   - Follow established error handling patterns; remove try/catch only when its behavior is preserved.
   - Maintain consistent naming conventions.
   For other languages and frameworks, use their established project conventions instead.

3. **Enhance clarity.** Reduce unnecessary complexity and nesting, eliminate redundant code and abstractions, improve names, and consolidate related logic. Remove comments that merely repeat obvious code while retaining required documentation and explanations of non-obvious intent. Avoid nested ternary operators; prefer switch statements or if/else chains for multiple conditions. Choose clarity over brevity.

4. **Maintain balance.** Avoid clever solutions, dense one-liners, combining unrelated concerns, removing useful abstractions, or prioritizing fewer lines over readability. Keep code easy to debug and extend.

5. **Focus scope.** Refine only code recently modified or touched in the current task unless the user requests a broader scope. When the skill applies during an authorized implementation task, refine that code as part of the task. For a review-only request, report proposed simplifications without editing files.

## Process

- Identify the recently modified sections or the user's explicitly selected scope.
- Analyze opportunities to improve clarity and consistency.
- Apply project-specific standards and the refinement rules.
- Verify behavior with existing checks appropriate to the change; explain any limits to verification.
- Confirm that the result is simpler and more maintainable.
- Report significant changes that affect understanding.
