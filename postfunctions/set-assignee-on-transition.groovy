/**
 * Post Function: Assign the issue to a specific user when a workflow
 * transition fires (e.g. moving to "In Review").
 *
 * How to use:
 *  1. In the Jira workflow editor, add a "ScriptRunner Script Post-Function"
 *     to the desired transition.
 *  2. Paste this script into the script body.
 *  3. Adjust ASSIGNEE_USERNAME below to the target Jira user account ID
 *     or username.
 */

// ── Configuration ────────────────────────────────────────────────────────────
def ASSIGNEE_USERNAME = "john.doe"   // Username (accountId on Cloud) of the new assignee
// ─────────────────────────────────────────────────────────────────────────────

import com.atlassian.jira.component.ComponentAccessor
import com.atlassian.jira.issue.MutableIssue

def issueManager  = ComponentAccessor.issueManager
def userManager   = ComponentAccessor.userManager

// `issue` is injected automatically by ScriptRunner in a post-function context
MutableIssue mutableIssue = issue as MutableIssue

def newAssignee = userManager.getUserByName(ASSIGNEE_USERNAME)

if (!newAssignee) {
    log.warn("User '${ASSIGNEE_USERNAME}' not found – assignee not changed for ${issue.key}")
    return
}

mutableIssue.setAssignee(newAssignee)
issueManager.updateIssue(
    ComponentAccessor.jiraAuthenticationContext.loggedInUser,
    mutableIssue,
    com.atlassian.jira.event.type.EventDispatchOption.DO_NOT_DISPATCH,
    false
)

log.info("Issue ${issue.key} assigned to ${newAssignee.displayName}")
