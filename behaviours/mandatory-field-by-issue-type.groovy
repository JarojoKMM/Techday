/**
 * Behaviour: Make a custom field mandatory when the issue type is "Bug".
 *
 * How to use:
 *  1. In ScriptRunner → Behaviours, create a new Behaviour and attach it to
 *     the relevant project(s) and screen(s).
 *  2. Add a "Initialiser" script and paste this code.
 *  3. Adjust CUSTOM_FIELD_NAME and TARGET_ISSUE_TYPE to match your instance.
 */

// ── Configuration ────────────────────────────────────────────────────────────
def CUSTOM_FIELD_NAME = "Root Cause"   // Name of the custom field to control
def TARGET_ISSUE_TYPE = "Bug"          // Issue type that triggers the behaviour
// ─────────────────────────────────────────────────────────────────────────────

import com.onresolve.jira.groovy.user.FieldBehaviours
import com.onresolve.jira.groovy.user.FormField

// Get references to the fields on the current form
FormField issueTypeField = getFieldByName("Issue Type")
FormField customField    = getFieldByName(CUSTOM_FIELD_NAME)

// Read the currently selected issue type
def selectedIssueType = issueTypeField.getValue()

if (selectedIssueType?.toString() == TARGET_ISSUE_TYPE) {
    // Make the field mandatory and visible
    customField.setRequired(true)
    customField.setHidden(false)
} else {
    // Revert to optional and hidden for all other issue types
    customField.setRequired(false)
    customField.setHidden(true)
}
