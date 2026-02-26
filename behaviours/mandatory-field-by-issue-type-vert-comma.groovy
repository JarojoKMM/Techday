/**
 * Behaviour: Make a custom field mandatory when the issue type matches any
 * entry in a configurable list (e.g. "Bug", "Incident").
 *
 * How to use:
 *  1. In ScriptRunner → Behaviours, create a new Behaviour and attach it to
 *     the relevant project(s) and screen(s).
 *  2. Add an "Initialiser" script and paste this code.
 *  3. Adjust CUSTOM_FIELD_NAME and TARGET_ISSUE_TYPES to match your instance.
 */

// ── Configuration ────────────────────────────────────────────────────────────
def CUSTOM_FIELD_NAME  = "Root Cause"            // Name of the custom field to control
def TARGET_ISSUE_TYPES = [                       // Issue types that trigger the behaviour
    "Bounty",
    "Bug",
    "Incident",
]
// ─────────────────────────────────────────────────────────────────────────────

import com.onresolve.jira.groovy.user.FieldBehaviours
import com.onresolve.jira.groovy.user.FormField

// Get references to the fields on the current form
FormField issueTypeField = getFieldByName("Issue Type")
FormField customField    = getFieldByName(CUSTOM_FIELD_NAME)

// Read the currently selected issue type
def selectedIssueType = issueTypeField.getValue()?.toString()

if (selectedIssueType in TARGET_ISSUE_TYPES) {
    // Make the field mandatory and visible
    customField.setRequired(true)
    customField.setHidden(false)
} else {
    // Revert to optional and hidden for all other issue types
    customField.setRequired(false)
    customField.setHidden(true)
}
