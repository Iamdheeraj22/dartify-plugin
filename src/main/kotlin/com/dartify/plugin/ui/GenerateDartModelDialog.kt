package com.dartify.plugin.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.components.JBTextField
import com.intellij.ui.dsl.builder.Align
import com.intellij.ui.dsl.builder.panel
import javax.swing.Action
import javax.swing.JComponent

/**
 * Modal dialog for generating Dart model from JSON.
 * Uses IntelliJ UI DSL for layout and validation.
 */
class GenerateDartModelDialog(project: Project) : DialogWrapper(project) {

    // Store references to UI components for direct access during validation
    private lateinit var jsonInputArea: JBTextArea
    private lateinit var modelNameField: JBTextField
    private lateinit var nullSafetyCheckBox: JBCheckBox

    // Dialog state properties - will be populated after validation
    var jsonInput: String = ""
    var modelName: String = ""
    var nullSafety: Boolean = true

    init {
        title = "Generate Dart Model"
        init()
    }

    /**
     * Creates the center panel using IntelliJ UI DSL.
     * Follows IntelliJ UX conventions for layout and spacing.
     */
    override fun createCenterPanel(): JComponent {
        return panel {
            row {
                label("JSON input:")
            }
            row {
                textArea()
                    .align(Align.FILL)
                    .focused()
                    .comment("Paste your JSON data here")
                    .applyToComponent {
                        rows = 15
                        columns = 50
                        jsonInputArea = this
                    }
            }.resizableRow()

            row("Model name:") {
                textField()
                    .align(Align.FILL)
                    .comment("Name of the Dart model class (e.g., User, Product)")
                    .applyToComponent {
                        modelNameField = this
                    }
            }

            row {
                checkBox("Enable null-safety")
                    .comment("Generate Dart code with null-safety support")
                    .applyToComponent {
                        isSelected = true
                        nullSafetyCheckBox = this
                    }
            }
        }
    }

    /**
     * Validates input when Generate button is clicked.
     * Called only on OK action, not during typing.
     */
    override fun doOKAction() {
        // Get values directly from UI components
        val jsonInputText = jsonInputArea.text.trim()
        val modelNameText = modelNameField.text.trim()
        val nullSafetySelected = nullSafetyCheckBox.isSelected

        // Validate JSON input is not empty
        if (jsonInputText.isEmpty()) {
            setErrorText("JSON input cannot be empty")
            return
        }

        // Simple JSON format validation (could be improved with a proper JSON parser)
        if (!(jsonInputText.startsWith("{") && jsonInputText.endsWith("}")) &&
            !(jsonInputText.startsWith("[") && jsonInputText.endsWith("]"))) {
            setErrorText("Invalid JSON format")
            return
        }

        //Check json are empty or not
        if (jsonInputText == "{}" || jsonInputText == "[]") {
            setErrorText("JSON input cannot be empty object or array")
            return
        }

        // Validate model name is not empty
        if (modelNameText.isEmpty()) {
            setErrorText("Model name cannot be empty")
            return
        }

        // Validate model name follows Dart naming conventions (PascalCase identifier)
        if (!modelNameText.matches(Regex("^[A-Z][a-zA-Z0-9]*$"))) {
            setErrorText("Model name must be in PascalCase (e.g., UserProfile, MyModel)")
            return
        }

        // All validations passed, store values in properties
        jsonInput = jsonInputText
        modelName = modelNameText
        nullSafety = nullSafetySelected

        // Proceed with OK action
        super.doOKAction()
    }

    /**
     * Returns the OK action with custom text.
     */
    override fun getOKAction(): Action = super.getOKAction().apply {
        putValue(Action.NAME, "Generate")
    }
}
