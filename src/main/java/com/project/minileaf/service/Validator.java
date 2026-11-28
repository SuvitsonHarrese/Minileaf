package com.project.minileaf.service;

import java.util.Set;

import org.springframework.stereotype.Service;

@Service
public class Validator {
    public Boolean isTemplateNameValid(String TemplateName) {
        // Niggah write some validation logic such that it checks in db for templateName
        // which user has selected to work upon
        return true;
    }

    public Boolean areTemplateVariablesValid(Set<String> fieldnames) {
        return true;
    }

    public Boolean userExists(String userID) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'userExists'");
    }

    public Boolean templateExists(String userID) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'templateExists'");
    }
}
