package com.example.proscouter.models;

import java.util.List;

public class FormField {
    private String fieldId;
    private String label;
    private String type; // e.g., "counter", "checkbox", "text", "dropdown"
    private String section; // e.g., "auto", "teleop", "endgame"
    private boolean required;
    private List<String> options;

    public FormField() {}

    public FormField(String fieldId, String label, String type, String section, boolean required, List<String> options) {
        this.fieldId = fieldId;
        this.label = label;
        this.type = type;
        this.section = section;
        this.required = required;
        this.options = options;
    }

    public String getFieldId() { return fieldId; }
    public void setFieldId(String fieldId) { this.fieldId = fieldId; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }

    public boolean isRequired() { return required; }
    public void setRequired(boolean required) { this.required = required; }

    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }
}
