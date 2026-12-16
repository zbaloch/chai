package com.chaihq.webapp.validator;


import com.chaihq.webapp.models.User;
import com.chaihq.webapp.services.UserService;
import com.chaihq.webapp.utilities.SignupRules;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.ValidationUtils;
import org.springframework.validation.Validator;

import java.util.regex.Pattern;

@Component
public class UserValidator implements Validator {
    @Autowired
    private UserService userService;

    @Override
    public boolean supports(Class<?> aClass) {
        return User.class.equals(aClass);
    }

    @Override
    public void validate(Object o, Errors errors) {
        User user = (User) o;

        validateNames(user, errors);

        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "email", "required.field");
        if (!errors.hasFieldErrors("email") && !SignupRules.isValidEmail(user.getEmail())) {
            errors.rejectValue("email", "email.invalid");
        }
        if (!errors.hasFieldErrors("email") && userService.findByEmail(user.getEmail()) != null) {
            errors.rejectValue("email", "email.taken");
        }

    }

    // Bots fill these with links and gibberish, and other people see names in projects and chat
    private void validateNames(User user, Errors errors) {
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "firstName", "required.field");
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "lastName", "required.field");
        if (!errors.hasFieldErrors("firstName") && !SignupRules.isValidName(SignupRules.tidy(user.getFirstName()))) {
            errors.rejectValue("firstName", "name.invalid");
        }
        if (!errors.hasFieldErrors("lastName") && !SignupRules.isValidName(SignupRules.tidy(user.getLastName()))) {
            errors.rejectValue("lastName", "name.invalid");
        }
    }


    public void validateUpdate(Object o, Errors errors) {
        User user = (User) o;

        validateNames(user, errors);

    }
}
