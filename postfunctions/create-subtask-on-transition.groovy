/**
 * Post Function: Create a sub-task automatically when an issue is moved
 * to "In Progress".
 *
 * How to use:
 *  1. In the Jira workflow editor, add a "ScriptRunner Script Post-Function"
 *     to the "Start Progress" transition (or whichever moves the issue to
 *     "In Progress").
 *  2. Paste this script into the script body.
 *  3. Adjust SUBTASK_SUMMARY, SUBTASK_ISSUE_TYPE_NAME, and
 *     SUBTASK_ASSIGNEE_USERNAME below.
 */

// ── Configuration ────────────────────────────────────────────────────────────
def SUBTASK_SUMMARY           = "Code review"   // Summary of the sub-task to create
def SUBTASK_ISSUE_TYPE_NAME   = "Sub-task"      // Issue type name for sub-tasks in your project
def SUBTASK_ASSIGNEE_USERNAME = null            // Set to a username, or null to leave unassigned
// ─────────────────────────────────────────────────────────────────────────────

import com.atlassian.jira.component.ComponentAccessor
import com.atlassian.jira.issue.IssueFactory
import com.atlassian.jira.issue.MutableIssue

def issueManager   = ComponentAccessor.issueManager
def issueFactory   = ComponentAccessor.getComponent(IssueFactory)
def constantsManager = ComponentAccessor.constantsManager
def currentUser    = ComponentAccessor.jiraAuthenticationContext.loggedInUser

// Find the sub-task issue type
def subtaskIssueType = constantsManager.allIssueTypeObjects
    .find { it.name == SUBTASK_ISSUE_TYPE_NAME }

if (!subtaskIssueType) {
    log.warn("Issue type '${SUBTASK_ISSUE_TYPE_NAME}' not found – sub-task not created.")
    return
}

// Build the sub-task
MutableIssue subtask = issueFactory.issue
subtask.projectObject  = issue.projectObject
subtask.issueType      = subtaskIssueType
subtask.summary        = SUBTASK_SUMMARY
subtask.parentId       = issue.id

if (SUBTASK_ASSIGNEE_USERNAME) {
    def userManager = ComponentAccessor.userManager
    subtask.assignee = userManager.getUserByName(SUBTASK_ASSIGNEE_USERNAME)
}

def createdSubtask = issueManager.createIssueObject(currentUser, subtask)
log.info("Sub-task ${createdSubtask.key} created under ${issue.key}")
