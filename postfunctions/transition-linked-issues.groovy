/**
 * Post Function: Transition all issues linked to the current issue
 * (via a specific link type) to a target workflow status.
 *
 * How to use:
 *  1. In the Jira workflow editor, add a "ScriptRunner Script Post-Function"
 *     to the desired transition.
 *  2. Paste this script into the script body.
 *  3. Adjust LINK_TYPE_NAME, LINK_DIRECTION, and TARGET_TRANSITION_NAME below.
 */

// ── Configuration ────────────────────────────────────────────────────────────
def LINK_TYPE_NAME       = "Blocks"     // Name of the issue link type to follow
def LINK_DIRECTION       = "outward"    // "outward" or "inward"
def TARGET_TRANSITION_NAME = "Done"     // Workflow transition name to execute on linked issues
// ─────────────────────────────────────────────────────────────────────────────

import com.atlassian.jira.component.ComponentAccessor
import com.atlassian.jira.issue.link.IssueLinkManager
import com.atlassian.jira.workflow.WorkflowTransitionUtil
import com.atlassian.jira.workflow.WorkflowTransitionUtilImpl
import com.opensymphony.workflow.loader.ActionDescriptor

def issueLinkManager  = ComponentAccessor.getComponent(IssueLinkManager)
def workflowManager   = ComponentAccessor.workflowManager
def currentUser       = ComponentAccessor.jiraAuthenticationContext.loggedInUser

// Collect linked issues in the requested direction
def linkedIssues = (LINK_DIRECTION == "outward")
    ? issueLinkManager.getOutwardLinks(issue.id)
          .findAll { it.issueLinkType.name == LINK_TYPE_NAME }
          .collect { it.destinationObject }
    : issueLinkManager.getInwardLinks(issue.id)
          .findAll { it.issueLinkType.name == LINK_TYPE_NAME }
          .collect { it.sourceObject }

if (!linkedIssues) {
    log.info("No '${LINK_TYPE_NAME}' ${LINK_DIRECTION} links found for ${issue.key} – nothing to do.")
    return
}

linkedIssues.each { linkedIssue ->
    def workflow = workflowManager.getWorkflow(linkedIssue)

    // Find the action (transition) by name in the linked issue's current step
    ActionDescriptor action = workflow.allActions
        .find { it.name == TARGET_TRANSITION_NAME }

    if (!action) {
        log.warn("Transition '${TARGET_TRANSITION_NAME}' not available for ${linkedIssue.key} – skipping.")
        return   // skip this linked issue; continue processing the rest
    }

    WorkflowTransitionUtil transitionUtil =
        ComponentAccessor.getComponent(WorkflowTransitionUtil) as WorkflowTransitionUtilImpl
    transitionUtil.setIssue(linkedIssue)
    transitionUtil.setAction(action.id)
    transitionUtil.setUsername(currentUser.name)

    def result = transitionUtil.validate()
    if (result.hasAnyErrors()) {
        log.warn("Transition validation failed for ${linkedIssue.key}: ${result.errorMessages}")
        return   // skip this linked issue; continue processing the rest
    }

    transitionUtil.progress()
    log.info("Transitioned linked issue ${linkedIssue.key} via '${TARGET_TRANSITION_NAME}'")
}
