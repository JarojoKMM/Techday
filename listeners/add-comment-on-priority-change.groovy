/**
 * Listener: Add an automatic comment when issue priority is raised to
 * "High" or "Highest".
 *
 * How to use:
 *  1. In ScriptRunner → Listeners, create a new Listener.
 *  2. Set the event to "Issue Updated".
 *  3. Paste this script into the script body.
 *  4. Adjust HIGH_PRIORITIES and COMMENT_AUTHOR below.
 */

// ── Configuration ────────────────────────────────────────────────────────────
def HIGH_PRIORITIES  = ["High", "Highest"]      // Priority values that trigger the comment
def COMMENT_AUTHOR   = "automation-bot"         // Jira username used to post the comment
def COMMENT_TEMPLATE = "⚠️ Priority has been raised to *%s*. " +
                       "Please ensure this issue receives immediate attention."
// ─────────────────────────────────────────────────────────────────────────────

import com.atlassian.jira.component.ComponentAccessor
import com.atlassian.jira.event.issue.IssueEvent
import com.atlassian.jira.issue.comments.CommentManager

IssueEvent issueEvent = event as IssueEvent
def issue     = issueEvent.issue
def changeLog = issueEvent.changeLog

// Find the priority change item in the changelog
def priorityChange = changeLog?.getRelated("ChildChangeItem")
    ?.find { it.getString("field") == "priority" }

if (!priorityChange) {
    return   // No priority change in this update
}

def newPriority = priorityChange.getString("newstring")
def oldPriority = priorityChange.getString("oldstring")

if (newPriority in HIGH_PRIORITIES && !(oldPriority in HIGH_PRIORITIES)) {
    def userManager    = ComponentAccessor.userManager
    def commentManager = ComponentAccessor.getComponent(CommentManager)
    def botUser        = userManager.getUserByName(COMMENT_AUTHOR)

    def commentBody = String.format(COMMENT_TEMPLATE, newPriority)

    commentManager.create(issue, botUser, commentBody, true)
    log.info("Priority-change comment added to ${issue.key} (${oldPriority} → ${newPriority})")
}
