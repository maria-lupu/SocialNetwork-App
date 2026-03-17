package org.example.config.validation;

import org.example.config.domain.Person;
import org.example.config.Exception.ValidationException;

public class PersonValidation  implements  Validator<Person> {
    private String firstName;
    private String lastName;
    private String occupation;

    @Override
    public void validate(Person obj) {
        if(obj == null){
            throw new ValidationException("Person object cannot be null");
        }
//        if(obj.getFirstName()==null || obj.getFirstName().isEmpty()){
//            throw new ValidationException("First name cannot be null or empty");
//        }
//        if(obj.getLastName()==null || obj.getLastName().isEmpty()) {
//            throw new ValidationException("Last name cannot be null or empty");
//        }
//        if(obj.getOccupation()==null || obj.getOccupation().isEmpty()) {
//            throw new ValidationException("Occupation cannot be null or empty");
//        }

    }
}
