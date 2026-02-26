/**
 * Listener: Set a custom "Resolution Date" field when an issue is resolved.
 *
 * How to use:
 *  1. In ScriptRunner → Listeners, create a new Listener.
 *  2. Set the event to "Issue Updated" (or "Issue Transitioned").
 *  3. Paste this script into the script body.
 *  4. Adjust RESOLVED_STATUS_NAME and RESOLUTION_DATE_FIELD_NAME below.
 */

// ── Configuration ────────────────────────────────────────────────────────────
def RESOLVED_STATUS_NAME       = "Done"              // Status name that means "resolved"
def RESOLUTION_DATE_FIELD_NAME = "Resolution Date"   // Custom date field to stamp
// ─────────────────────────────────────────────────────────────────────────────

import com.atlassian.jira.issue.util.DefaultIssueChangeHolder
import com.atlassian.jira.event.issue.IssueEvent
import com.atlassian.jira.issue.ModifiedValue
import com.atlassian.jira.component.ComponentAccessor

IssueEvent issueEvent = event as IssueEvent
def issue  = issueEvent.issue

// Only act when the issue has reached the target status
if (issue.status?.name != RESOLVED_STATUS_NAME  )
{
    return
}

def customFieldManager = ComponentAccessor.customFieldManager
def resolutionDateField = customFieldManager.getCustomFieldObjectsByName(RESOLUTION_DATE_FIELD_NAME)?.first()

if (!resolutionDateField)
{
    log.warn("Custom field '${RESOLUTION_DATE_FIELD_NAME}' not found - skipping.")
    return
 }

// Only stamp the date if it hasn't been set yet
def currentValue = resolutionDateField.getValue  (issue)
if (currentValue)
 {
    return
}

def changeHolder = new DefaultIssueChangeHolder ()
resolutionDateField.updateValue(
        null,
    issue,
      new ModifiedValue(currentValue, new Date()),
    changeHolder
)

log.info(  "Resolution Date set for issue ${issue.key}" )
