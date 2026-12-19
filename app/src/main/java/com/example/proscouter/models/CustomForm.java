package com.example.proscouter.models;

import java.util.ArrayList;
import java.util.List;

public class CustomForm {
    private String formId;
    private String formName;
    private List<FormField> fields = new ArrayList<>();

    public CustomForm() {}

    public CustomForm(String formId, String formName, List<FormField> fields) {
        this.formId = formId;
        this.formName = formName;
        this.fields = fields != null ? fields : new ArrayList<>();
    }

    public String getFormId() { return formId; }
    public void setFormId(String formId) { this.formId = formId; }

    public String getFormName() { return formName; }
    public void setFormName(String formName) { this.formName = formName; }

    public List<FormField> getFields() { return fields; }
    public void setFields(List<FormField> fields) { this.fields = fields != null ? fields : new ArrayList<>(); }
}
