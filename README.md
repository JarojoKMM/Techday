# Jira Cloud ScriptRunner Dummy Scripts

A collection of Jira Cloud ScriptRunner dummy/example scripts for common automation tasks.

## Contents

### Behaviours (`behaviours/`)
Scripts that control how fields behave on Jira issue screens (visibility, mandatory state, default values, etc.).

- `mandatory-field-by-issue-type.groovy` – Makes a custom field mandatory when the issue type is "Bug".
- `hide-field-by-priority.groovy` – Hides a custom field when the priority is "Low".
- `set-default-value.groovy` – Pre-populates a custom field with a default value when the screen is opened.

### Listeners (`listeners/`)
Scripts triggered automatically by Jira events (issue created, updated, transitioned, etc.).

- `send-email-on-issue-created.groovy` – Sends a notification e-mail when a new issue is created.
- `update-field-on-status-change.groovy` – Sets a custom "Resolution Date" field when an issue is resolved.
- `add-comment-on-priority-change.groovy` – Adds an automatic comment when issue priority is raised to "High" or "Highest".

### Post Functions (`postfunctions/`)
Scripts executed as part of a Jira workflow transition.

- `set-assignee-on-transition.groovy` – Assigns the issue to a specific user when a workflow transition fires.
- `create-subtask-on-transition.groovy` – Creates a sub-task automatically when an issue is moved to "In Progress".
- `transition-linked-issues.groovy` – Transitions all linked issues to a target status when the parent transitions.

## Usage

These scripts are intended to be pasted into the ScriptRunner for Jira Cloud script editor. Each file contains inline comments that explain the relevant APIs and any configuration variables you need to change before use.

> **Note:** These are *dummy* / *example* scripts. Always review and test them in a non-production environment before deploying to production.

## Prerequisites

- Jira Cloud
- [ScriptRunner for Jira Cloud](https://marketplace.atlassian.com/apps/6/scriptrunner-for-jira) by Adaptavist
